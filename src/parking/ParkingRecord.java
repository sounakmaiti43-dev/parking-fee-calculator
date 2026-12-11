package parking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An immutable record of one parking calculation.
 *
 * <p>It holds both the values entered by the user (vehicle type, hours and
 * minutes) and the values worked out by {@link ParkingCalculator} (billable
 * hours, total fee, the text breakdown, and so on). Objects of this class are
 * created only by the calculator, which keeps the object valid at all
 * times.</p>
 */
public final class ParkingRecord {

    private final VehicleType vehicleType;
    private final int hours;
    private final int minutes;
    private final int totalMinutes;
    private final int billedHours;
    private final double hourlyRate;
    private final double totalFee;
    private final boolean minimumChargeApplied;
    private final boolean dailyCapApplied;
    private final List<String> breakdown;

    ParkingRecord(VehicleType vehicleType,
                  int hours,
                  int minutes,
                  int totalMinutes,
                  int billedHours,
                  double hourlyRate,
                  double totalFee,
                  boolean minimumChargeApplied,
                  boolean dailyCapApplied,
                  List<String> breakdown) {
        this.vehicleType = vehicleType;
        this.hours = hours;
        this.minutes = minutes;
        this.totalMinutes = totalMinutes;
        this.billedHours = billedHours;
        this.hourlyRate = hourlyRate;
        this.totalFee = totalFee;
        this.minimumChargeApplied = minimumChargeApplied;
        this.dailyCapApplied = dailyCapApplied;
        // Copy and wrap the list so callers cannot accidentally change it.
        this.breakdown = Collections.unmodifiableList(new ArrayList<>(breakdown));
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    /** Whole hours entered by the user. */
    public int getHours() {
        return hours;
    }

    /** Extra minutes entered by the user, always 0 to 59. */
    public int getMinutes() {
        return minutes;
    }

    /** Total parking time in minutes. */
    public int getTotalMinutes() {
        return totalMinutes;
    }

    /** Number of chargeable hours after rounding up and applying the minimum. */
    public int getBilledHours() {
        return billedHours;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public double getTotalFee() {
        return totalFee;
    }

    public boolean isMinimumChargeApplied() {
        return minimumChargeApplied;
    }

    public boolean isDailyCapApplied() {
        return dailyCapApplied;
    }

    /** Ready-to-display explanation lines describing how the fee was built. */
    public List<String> getBreakdown() {
        return breakdown;
    }

    /** Duration as a short human-readable string, for example "1 h 10 min". */
    public String getDurationText() {
        return hours + " h " + minutes + " min";
    }
}
