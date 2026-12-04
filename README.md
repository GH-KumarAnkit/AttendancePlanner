# AttendancePlanner

A console application, written in Java, that tells you how many of your remaining classes you must attend to reach a target attendance percentage by a chosen date.

## Features

* Predicts, per subject, how many remaining classes you must attend and how many you can miss
* Counts remaining classes automatically from your weekly timetable, skipping holidays and other no-class days
* Shows the best-case attendance % when your target is no longer reachable
* Uses a default target of 85% if you don't enter one
* Rejects invalid input (for example, attended > held, or a date outside the semester) with clear error messages instead of crashing

## How it works

You give the app a snapshot of your attendance for a subject: the date it is valid up to, the total classes held, and the classes you attended. The app then uses the timetable to count how many classes of that subject remain between the day after your snapshot and the event date you care about. From that, it works out the minimum number of those classes you must attend to reach your target. If even attending every remaining class is not enough, it reports that the target is unachievable and shows the best percentage you can still reach.

## Requirements

* \- Java: JDK 25`
* IDE: Eclipse (any IDE or the command line also works)

## How to run

1. Clone or copy the project and open it in Eclipse (`File > Import > Existing Projects into Workspace`).
2. Make sure `schedule.csv` and `no\_class\_dates.csv` are in `TODO: folder they must be in, e.g. the project root`.
3. Run the `Main` class in the `attendanceplanner` package.
4. Enter the event date and (optionally) your goal attendance, then use the menu.

## Input files

### `schedule.csv`

One row per subject per weekday. `periods` is how many classes happen that day.

```
subject,day,periods
DSA,MONDAY,1


```

### `no\_class\_dates.csv`

Holidays, exams and events with no classes. The first row is a header.

```
date

2026-09-14

2026-10-02

2026-10-20
```

The semester start and end dates are set in the code:

class: ClassSchedule

&#x09;SEM\_START = 2026-9-7

&#x09;SEM\_END = 2026-12-30

## Example run

```
Enter the event date: 2026-12-22

Do you want to provide a custom goal attendance? Y/N: y

Enter the goal attendance (in percentage): 75

Available Subjects:

OOP

DDCO

DSA

OS

PDS

Choices: 

&#x20;  1. Predict a subject.

&#x20;  2. Exit

Enter your choice: 1

Enter subject name: pds

Enter the date up to which the attendance is known: 2026-11-20

Enter the total classes held as of 2026-11-20 : 34

Enter the total classes attended as of 2026-11-20 : 30

Subject: PDS

&#x09;As of date: 2026-11-20 :

&#x09;	Total classes held: 34

&#x09;	Total classes attended: 30

&#x09;	Current attendance: 88.24%

&#x09;Event Date: 2026-12-22,	Goal attendance: 75.00%

&#x09;	Classes Remaining: 19

&#x09;	Best case attendance scenario: 92.45%

&#x09;	The goal of 75.00% is achievable

&#x09;	Number of classes you need to attend: 10

&#x09;	Number of classes that can be missed without changing the outcome: 9



\-------------------------------------------------------------------------------------------------------
```

## Project structure

|Class|Purpose|
|-|-|
|`Main`|Console menu and input flow|
|`Helper`|Reads and validates numbers and dates from the console|
|`Subject`|Holds one subject's name, classes held, classes attended and snapshot date|
|`Prediction`|Holds the result of one prediction|
|`AttendancePredictor`|The prediction algorithm (static methods)|
|`AttendanceTracker`|Counts remaining classes and produces a `Prediction` for a subject|
|`ClassSchedule`|Holds the timetable and counts classes between two dates|
|`ScheduleAndDatesFileReader`|Loads the two CSV files|
|`PrintPrediction`|Formats and prints a prediction|
|`exceptions` package|Custom exceptions, all extending `AttendancePlannerException`|

## Concepts used

* **Encapsulation:** private fields with getters in `Subject` and `Prediction`
* **Custom exceptions and inheritance:** an abstract base exception with specific subclasses for attendance, prediction, schedule, tracker, file reading and input errors
* **Separating data from logic:** `Prediction` holds results, `AttendancePredictor` computes them
* **Collections:** `Map` and `Set` for the timetable and no-class dates
* **`java.time`:** `LocalDate` and `DayOfWeek` for date handling
* **Composition:** `AttendanceTracker` is built from a schedule and uses subjects and predictions
* **Method overloading:** `predict()` and `analyze()` with and without a goal
* **File I/O:** reading CSV files

## Author

Ankit Kumar

