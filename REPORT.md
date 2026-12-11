# Parking Fee Calculator — Project Report Outline

**Project title:** Parking Fee Calculator  
**Student:** ______________________________  
**Technology:** Java 11+, Java Swing (frontend), plain Java (backend), JDK only

## 1. Problem Statement

Small parking areas often calculate charges manually. Manual calculation is slow, can produce inconsistent amounts, and gives the customer no clear explanation of the final fee. A simple desktop tool is needed that accepts a vehicle type and parking duration, applies a fixed set of billing rules, and produces a transparent breakdown. The tool must also reject incomplete or invalid input with a helpful message instead of crashing.

## 2. Objectives

- Provide an easy-to-use Swing form for selecting a vehicle and entering hours and minutes.
- Keep every hourly rate in one place so prices can be updated without touching the GUI.
- Apply three rules consistently: charge per started hour, enforce a one-hour minimum, and apply a daily cap for long stays.
- Show the total fee and a step-by-step breakdown, including the rate, billable hours and any cap that was applied.
- Validate empty fields, non-numeric text, zero/negative durations, minutes outside 0–59, and a missing vehicle type.
- Separate billing logic from the user interface so the logic can be tested and explained independently.
- Use only the JDK, with no external libraries, and remain compatible with JDK 11 or later.

## 3. Scope

**In scope:** single-window desktop application; vehicle selection; duration entry; fee calculation; receipt breakdown; input validation; reset.

**Out of scope:** database storage, user accounts, payment processing, printed tickets, multiple parking lots, and persistent history. These are listed as future enhancements.

## 4. Billing Rules

### 4.1 Rates

| Vehicle | Hourly rate |
|---|---|
| Bike | ₹20.00 |
| Car | ₹40.00 |
| Truck | ₹60.00 |

### 4.2 Rules

| Rule | Description |
|---|---|
| Started-hour billing | Any part of an hour counts as a full hour. 1 h 10 min is billed as 2 h. |
| Minimum charge | A stay is charged for at least 1 hour, even if the duration is shorter. |
| Daily cap | Each 24-hour day is capped at 8 billable hours. |
| Money rounding | The final amount is rounded to two decimal places. |

### 4.3 Calculation algorithm

1. Convert the duration to minutes: `totalMinutes = hours × 60 + minutes`.
2. Round up to started hours: `billedHours = max(1, ceil(totalMinutes / 60))`.
3. Split the stay: `fullDays = billedHours / 24` and `leftover = billedHours % 24`.
4. Cap each part: `chargedHours = fullDays × 8 + min(leftover, 8)`.
5. Calculate the fee: `fee = chargedHours × hourlyRate`.

### 4.4 Example

A car parked for 25 hours:

- `billedHours = 25`
- `fullDays = 1`, `leftover = 1`
- `chargedHours = 1 × 8 + 1 = 9`
- `fee = 9 × ₹40.00 = ₹360.00`

A car parked for 8 h 1 min:

- `billedHours = 9`
- `chargedHours = 8` (daily cap)
- `fee = 8 × ₹40.00 = ₹320.00`

## 5. Class Design

| Class | Kind | Responsibility |
|---|---|---|
| `VehicleType` | `enum` | Stores each vehicle's display name and hourly rate. `values()` supplies the radio buttons and rate summary. |
| `ParkingRecord` | Immutable model class | Holds the original inputs, billable hours, hourly rate, total fee, cap/minimum flags, and the receipt lines. |
| `ParkingCalculator` | Utility class (static methods) | Validates business rules, rounds hours, applies the minimum and daily cap, computes the fee, and builds the breakdown. Contains no Swing code. |
| `ParkingFrame` | `JFrame` subclass | Builds the form and result area, reads user input, performs field-level checks, calls the calculator, and displays the receipt or an error. |
| `Main` | Entry point | Sets the look and feel and starts the GUI on the Swing event-dispatch thread. |

### 5.1 Dependency outline

```text
Main
 └── ParkingFrame (Swing UI)
      ├── VehicleType (rates shown in the form)
      └── ParkingCalculator (billing rules)
            └── ParkingRecord (inputs + computed fee + breakdown)
```

`ParkingFrame` never calculates money itself. It passes `VehicleType`, hours and minutes to `ParkingCalculator`, which returns a `ParkingRecord`. This separation allows the billing logic to be tested without opening a window.

## 6. Testing

The program was compiled for JDK 11 using `javac --release 11` and exercised through both the GUI and a direct test harness for the calculator.

| ID | Test case | Input | Expected result | Actual | Status |
|---|---|---|---|---|---|
| T01 | Normal car stay | Car, 1 h 0 min | ₹40.00; 1 billable hour | Same | Pass |
| T02 | Round up started hour | Car, 1 h 10 min | ₹80.00; 2 billable hours | Same | Pass |
| T03 | Minimum charge | Bike, 0 h 30 min | ₹20.00; 1 hour; minimum applied | Same | Pass |
| T04 | Exactly at cap | Truck, 8 h 0 min | ₹480.00; no cap reduction | Same | Pass |
| T05 | Just over cap | Car, 8 h 1 min | ₹320.00; 9 billed → 8 charged | Same | Pass |
| T06 | Full day | Truck, 24 h 0 min | ₹480.00; one capped day | Same | Pass |
| T07 | One day plus one hour | Car, 25 h 0 min | ₹360.00; 9 charged hours | Same | Pass |
| T08 | Two capped days | Car, 40 h 0 min | ₹640.00; 16 charged hours | Same | Pass |
| T09 | Minutes almost an hour | Truck, 7 h 59 min | ₹480.00; 8 billable hours | Same | Pass |
| T10 | Empty duration | Car, blank hours | Message: "Please fill in both duration fields…"; red outline; no crash | Same | Pass |
| T11 | Non-numeric input | Car, hours = `abc` | Message: "Hours must be a whole number from 0 to 10000." | Same | Pass |
| T12 | Zero duration | Car, 0 h 0 min | Message: "Parking duration must be greater than zero." | Same | Pass |
| T13 | Negative hours | Car, −1 h 0 min | Message: "Hours cannot be negative." | Same | Pass |
| T14 | Minutes out of range | Car, 1 h 60 min | Message: "Minutes must be between 0 and 59." | Same | Pass |
| T15 | No vehicle selected | 1 h 0 min, no radio selected | Message: "Please select a vehicle type (Bike, Car or Truck)." | Same | Pass |
| T16 | Reset | Any calculated result | Fields cleared, selection cleared, total shows `--` | Same | Pass |
| T17 | Recalculation | Change car to bike after a result | New fee uses ₹20.00 rate | Same | Pass |

**Result:** 19 automated calculator checks passed, and the GUI validation, receipt display and reset behaviour were verified manually.

## 7. Conclusion

The project meets its objectives: it provides a clean Swing interface, keeps rates in a single enum, applies the three billing rules consistently, explains every charge in a receipt, and handles invalid input without crashing. Separating `ParkingCalculator` from `ParkingFrame` keeps the code readable and makes the billing rules easy to test.

The main learning outcomes were designing an immutable result object, applying rounding and capping logic, organising a Swing form with layout managers, and validating input at both the interface and business-logic levels.

### Future enhancements

- Store parking history in a file or database.
- Add a parking ticket number and entry/exit timestamps.
- Support configurable rates per parking lot.
- Add a printable receipt and export to PDF.
- Add unit tests with JUnit for a larger test suite.
