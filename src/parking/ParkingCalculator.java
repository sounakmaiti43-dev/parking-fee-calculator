package parking;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The billing engine of the application.
 *
 * <p>This class contains no Swing code, so the same rules could be reused by
 * a console program or a web service. All business values (rates, minimum,
 * daily cap) are constants so they are easy to find and change.</p>
 *
 * <p><b>Billing rules implemented here</b></p>
 * <ol>
 *   <li>Every started hour is charged: 1 h 10 min counts as 2 hours.</li>
 *   <li>A stay costs at least one hour.</li>
 *   <li>A 24-hour day is capped at {@value #DAILY_CAP_HOURS} billable hours,
 *       so long stays never cost more than the daily maximum.</li>
 * </ol>
 */
public final class ParkingCalculator {

    /** Rupee symbol written as an escape, so the source file stays ASCII-safe. */
    public static final String CURRENCY = "\u20B9";

    /** Number of hours in a billing day. */
    public static final int HOURS_PER_DAY = 24;

    /** Maximum number of chargeable hours in one billing day. */
    public static final int DAILY_CAP_HOURS = 8;

    /** Every stay is charged for at least this many hours. */
    public static final int MINIMUM_BILLABLE_HOURS = 1;

    /** Upper limit for the hours field; keeps the arithmetic sensible. */
    public static final int MAX_INPUT_HOURS = 10_000;

    private static final String DIVIDER = "------------------------------------------------";

    private ParkingCalculator() {
        // Utility class: use the static method below.
    }

    /**
     * Calculates the fee for one parking stay.
     *
     * @param vehicleType vehicle being parked; must not be {@code null}
     * @param hours       whole hours parked; must be 0 or more
     * @param minutes     extra minutes parked; must be 0 to 59
     * @return a complete, immutable record containing the inputs, fee and breakdown
     * @throws IllegalArgumentException if the input is missing or out of range
     */
    public static ParkingRecord calculate(VehicleType vehicleType, int hours, int minutes) {
        validate(vehicleType, hours, minutes);

        int totalMinutes = hours * 60 + minutes;

        // Round up to the next started hour, then apply the one-hour minimum.
        int billedHours = Math.max(MINIMUM_BILLABLE_HOURS, (totalMinutes + 59) / 60);

        // Split the stay into complete 24-hour days and a leftover part.
        int fullDays = billedHours / HOURS_PER_DAY;
        int leftoverHours = billedHours % HOURS_PER_DAY;

        // Each complete day is charged at the cap, and the leftover can never
        // be charged for more than the cap either.
        int chargedLeftoverHours = Math.min(leftoverHours, DAILY_CAP_HOURS);
        int chargedHours = fullDays * DAILY_CAP_HOURS + chargedLeftoverHours;

        double hourlyRate = vehicleType.getHourlyRate();
        double totalFee = roundToPaise(chargedHours * hourlyRate);

        boolean minimumChargeApplied = totalMinutes < MINIMUM_BILLABLE_HOURS * 60;
        boolean dailyCapApplied = billedHours > DAILY_CAP_HOURS;

        List<String> breakdown = buildBreakdown(
                vehicleType, hours, minutes, totalMinutes, billedHours,
                chargedHours, fullDays, leftoverHours, totalFee,
                minimumChargeApplied, dailyCapApplied);

        return new ParkingRecord(
                vehicleType, hours, minutes, totalMinutes, billedHours,
                hourlyRate, totalFee, minimumChargeApplied, dailyCapApplied,
                breakdown);
    }

    /** Checks every business rule and reports the first problem found. */
    private static void validate(VehicleType vehicleType, int hours, int minutes) {
        if (vehicleType == null) {
            throw new IllegalArgumentException("Please select a vehicle type.");
        }
        if (hours < 0 || minutes < 0) {
            throw new IllegalArgumentException("Parking duration cannot be negative.");
        }
        if (hours > MAX_INPUT_HOURS) {
            throw new IllegalArgumentException(
                    "Parking hours cannot be more than " + MAX_INPUT_HOURS + ".");
        }
        if (minutes > 59) {
            throw new IllegalArgumentException("Minutes must be between 0 and 59.");
        }
        if (hours == 0 && minutes == 0) {
            throw new IllegalArgumentException("Parking duration must be greater than zero.");
        }
    }

    /** Builds the lines shown in the receipt area of the window. */
    private static List<String> buildBreakdown(VehicleType vehicleType,
                                               int hours,
                                               int minutes,
                                               int totalMinutes,
                                               int billedHours,
                                               int chargedHours,
                                               int fullDays,
                                               int leftoverHours,
                                               double totalFee,
                                               boolean minimumChargeApplied,
                                               boolean dailyCapApplied) {
        double rate = vehicleType.getHourlyRate();
        List<String> lines = new ArrayList<>();

        lines.add(row("Vehicle", vehicleType.getDisplayName()));
        lines.add(row("Rate applied", formatMoney(rate) + " per hour"));
        lines.add(row("Duration", hours + " h " + minutes + " min (" + totalMinutes + " min)"));
        lines.add(row("Billable hours", billedHours + " h"));
        lines.add(row("Cap rule", DAILY_CAP_HOURS + " h per " + HOURS_PER_DAY + " h"));

        if (minimumChargeApplied) {
            lines.add(row("Minimum charge", MINIMUM_BILLABLE_HOURS + " h applied"));
        }
        if (dailyCapApplied) {
            lines.add(row("Cap applied", billedHours + " h -> " + chargedHours + " h charged"));
        }

        lines.add(DIVIDER);
        if (fullDays > 0) {
            lines.add(row("Full day charge",
                    fullDays + " x " + DAILY_CAP_HOURS + " h = "
                            + formatMoney(fullDays * DAILY_CAP_HOURS * rate)));
        }
        if (leftoverHours > 0) {
            String label = fullDays > 0 ? "Partial day" : "Hourly charge";
            if (leftoverHours > DAILY_CAP_HOURS) {
                lines.add(row(label,
                        leftoverHours + " h capped at " + DAILY_CAP_HOURS + " h = "
                                + formatMoney(DAILY_CAP_HOURS * rate)));
            } else {
                lines.add(row(label,
                        leftoverHours + " h x " + formatMoney(rate) + " = "
                                + formatMoney(leftoverHours * rate)));
            }
        }
        lines.add(DIVIDER);
        lines.add(row("TOTAL", formatMoney(totalFee)));
        return lines;
    }

    /** Formats an amount with the currency symbol and two decimal places. */
    public static String formatMoney(double amount) {
        return String.format(Locale.US, "%s%.2f", CURRENCY, amount);
    }

    /** Pads a label so the monospaced receipt lines line up neatly. */
    private static String row(String label, String value) {
        return String.format(Locale.US, "%-18s %s", label, value);
    }

    /** Rounds to two decimal places (paise). */
    private static double roundToPaise(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
