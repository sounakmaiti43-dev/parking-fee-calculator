package parking;

/**
 * The vehicle categories supported by the parking lot.
 *
 * <p>This enum is the single place where rates are stored. To change a price,
 * edit the number next to the vehicle below. To add a vehicle, add one more
 * constant in the same format; the rest of the program picks it up
 * automatically.</p>
 */
public enum VehicleType {

    BIKE("Bike", 20.00),
    CAR("Car", 40.00),
    TRUCK("Truck", 60.00);

    private final String displayName;
    private final double hourlyRate;

    VehicleType(String displayName, double hourlyRate) {
        this.displayName = displayName;
        this.hourlyRate = hourlyRate;
    }

    /** Name shown in the user interface, for example "Car". */
    public String getDisplayName() {
        return displayName;
    }

    /** Amount charged for one billable hour of parking. */
    public double getHourlyRate() {
        return hourlyRate;
    }

    /** Used when a plain vehicle name is needed in a message or list. */
    @Override
    public String toString() {
        return displayName;
    }
}
