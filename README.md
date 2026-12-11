# Parking Fee Calculator

A small desktop application built with **Java Swing** for the frontend and **plain Java** for the billing backend. It calculates parking charges for bikes, cars and trucks, shows a complete fee breakdown, and handles invalid input with clear messages.

Only the JDK is used. There are no external libraries, so the project compiles on **JDK 11 or newer**.

## 1. Requirements

- JDK 11 or later installed.
- Check the installation with:

```bash
javac -version
java -version
```

## 2. Project structure

```text
.
├── README.md
├── REPORT.md
└── src/
    └── parking/
        ├── Main.java              Entry point
        ├── VehicleType.java       Vehicle names and hourly rates
        ├── ParkingRecord.java     Inputs + computed fee + breakdown
        ├── ParkingCalculator.java Billing rules (no GUI code)
        └── ParkingFrame.java      Swing window and form
```

## 3. Compile and run

Open a terminal in the project folder (the folder that contains `src`).

**macOS / Linux**

```bash
javac -encoding UTF-8 -d out src/parking/*.java
java -cp out parking.Main
```

**Windows (PowerShell or Command Prompt)**

```bat
javac -encoding UTF-8 -d out src\parking\*.java
java -cp out parking.Main
```

The `javac` command creates an `out` folder containing the compiled classes. The `java` command opens the application window. No build tool such as Maven or Gradle is required.

## 4. How to use

1. Select a vehicle type with the radio buttons.
2. Enter the parking time as whole **hours** and **minutes** (minutes must be 0–59).
3. Click **Calculate fee**, or press **Enter**.
4. Read the total and the step-by-step breakdown on the right.
5. Click **Reset** to clear the form and start again.

If something is wrong, the problem is described in red under the inputs, and the offending field is outlined in red. The application never crashes on bad input.

## 5. Billing rules

| Rule | Detail |
|---|---|
| Charging unit | Every **started** hour is billed. 1 h 10 min is charged as 2 hours. |
| Minimum charge | A stay is always billed for at least **1 hour**. |
| Daily cap | A 24-hour day is capped at **8 billable hours**. Long stays are charged as full days plus a capped remainder. |
| Money | Rounded to two decimal places. |

| Vehicle | Hourly rate |
|---|---|
| Bike | ₹20.00 |
| Car | ₹40.00 |
| Truck | ₹60.00 |

### Worked examples

| Vehicle | Duration | Billable hours | Calculation | Total |
|---|---|---|---|---|
| Car | 1 h 10 min | 2 | 2 × ₹40.00 | ₹80.00 |
| Bike | 30 min | 1 (minimum) | 1 × ₹20.00 | ₹20.00 |
| Car | 8 h 1 min | 9 → capped at 8 | 8 × ₹40.00 | ₹320.00 |
| Truck | 24 h | 24 → 8 charged | 8 × ₹60.00 | ₹480.00 |
| Car | 25 h | 25 → 8 + 1 charged | 9 × ₹40.00 | ₹360.00 |
| Car | 40 h | 40 → 8 + 8 charged | 16 × ₹40.00 | ₹640.00 |

The daily cap is applied to each 24-hour day of a continuous stay.

## 6. Changing rates or adding a vehicle

All rates are in one file: `src/parking/VehicleType.java`.

```java
BIKE("Bike", 20.00),
CAR("Car", 40.00),
TRUCK("Truck", 60.00);
```

- **To change a rate**, edit the number in the corresponding line.
- **To add a vehicle type**, add a new constant in the same format before the semicolon, for example:

```java
VAN("Van", 50.00),
```

The radio buttons and the rate summary in the window are generated from `VehicleType.values()`, so they update automatically. If a fourth button does not fit on one line, the layout wraps it to the next line.

The minimum charge and daily cap are constants in `src/parking/ParkingCalculator.java`:

```java
public static final int DAILY_CAP_HOURS = 8;
public static final int MINIMUM_BILLABLE_HOURS = 1;
```

Changing these values updates both the calculation and the rule text shown in the window.

## 7. Design notes

- `ParkingCalculator` contains no Swing code, so the billing logic can be tested or reused independently.
- `ParkingRecord` is immutable: it holds the original inputs, the computed values and the receipt lines.
- `ParkingFrame` performs field-level checks for friendly messages, while `ParkingCalculator` validates the same rules again as a final guard.
- The interface uses `BorderLayout`, `GridLayout`, `GridBagLayout` and `FlowLayout`, so it resizes sensibly.
