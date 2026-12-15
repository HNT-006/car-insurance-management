# Car Insurance Management

A console application in Java for managing cars and their insurance contracts. Built as a LAB211 course project, with the main goal of practising clean layered architecture, OOP design, and defensive handling of user input and file persistence.

## Features

| # | Function | Description |
|---|----------|-------------|
| 1 | Add car information | Create one or more cars, validated field by field |
| 2 | Find a car | Look up a car by license plate (case-insensitive) |
| 3 | Update a car | Press Enter to keep the current value of any field; license plate cannot be changed |
| 4 | Delete a car | Asks for confirmation; blocked if the car has an insurance contract |
| 5 | Add an insurance statement | Fee is calculated automatically from vehicle value and period |
| 6 | List insurance statements | Filter by year, sort by a chosen field in ASC or DESC order |
| 7 | Report on uninsured cars | Cars that appear in no insurance contract, sorted by a chosen field |
| 8 | Save data | Writes cars and insurances to binary files |
| 9 | Load data | Reads the files back; warns before discarding unsaved changes |
| 10 | Quit | Offers to save if there are unsaved changes |

## Business Rules

**Car**
- License plate: Vietnamese format such as `50H3-123.45`, unique, compared case-insensitively
- Owner name: 2 to 35 letters or spaces (Unicode letters, so Vietnamese names with diacritics are accepted)
- Vehicle value: greater than 999
- Vehicle type: 5, 7, or 9 seats
- Registration date: format `dd/MM/yyyy`, strictly parsed (for example `31/02/2024` is rejected)

**Insurance**
- Insurance ID: 4 to 10 alphanumeric characters, unique
- The insured license plate must already exist in the car list
- Established date must be after the car's registration date
- Period: 12, 24, or 36 months
- Fee is calculated automatically:

| Period | Formula | Effective rate |
|--------|---------|----------------|
| 12 months | value x 25% | 25% |
| 24 months | value x 20% x 2 | 40% |
| 36 months | value x 15% x 3 | 45% |

## Architecture

The project follows a layered design. Each layer depends only on the layer below it, and the Service and Repository layers depend on interfaces rather than concrete classes.

```mermaid
flowchart TD
    Main --> Controller
    Controller --> InputPrompter
    Controller --> OutputFormatter
    Controller --> Service[CarInsuranceService]
    InputPrompter --> Validators
    Service --> Validators
    Service --> Repos[CarRepoInt / InsuranceRepoInt]
    Service --> FileHandler
    Service --> RecordSorter
    Service --> FeeCalculator
    Repos --> Models[Car / Insurance]
```

```
src
├── Main.java                  Composition root: creates and wires all objects
├── controller
│   └── Controller.java        Menu loop and one flow method per function
├── service
│   └── CarInsuranceService.java   Business logic and the dirty flag
├── repository
│   ├── RepoInt.java           Generic contract: RepoInt<K, T>
│   ├── CarRepoInt.java / CarRepoImp.java
│   └── InsuranceRepoInt.java / InsuranceRepoImp.java
├── models
│   ├── Car.java
│   └── Insurance.java         Both Serializable
├── validator
│   ├── Validator.java         Shared regex constants and validate() contract
│   ├── CarValidator.java
│   ├── InsuranceValidator.java
│   └── ValidationException.java
└── tools
    ├── FileHandler.java       Binary persistence with temp-file-then-rename saving
    ├── FeeCalculator.java
    ├── InputHelper.java       Safe console input (int, double, date, confirmation)
    ├── InputPrompter.java     Field-by-field prompting with re-entry on error
    ├── OutputFormatter.java   Console tables; formatting only, no data access
    └── sorter
        ├── SorterField.java   Interface exposing a Comparator<T>
        ├── CarSorterField.java / InsuranceSorterField.java   Enums of sortable fields
        ├── SorterType.java    ASC / DESC
        └── RecordSorter.java  One generic sort method for both entities
```

## Design Decisions

**Repository per entity, behind interfaces.** `CarRepoInt` and `InsuranceRepoInt` extend a generic `RepoInt<K, T>`. Records are stored in a `HashMap` keyed by the upper-cased unique ID, so lookup by license plate or insurance ID is O(1) and case-insensitive. The Service depends on the interfaces (Dependency Inversion), so the storage could be swapped without touching business logic.

**One generic sorter instead of many methods.** Each sortable field is an enum constant holding a `Comparator`, implementing `SorterField<T>`. `RecordSorter.sort(list, field, type)` works for both `Car` and `Insurance` and reverses the comparator for DESC. This replaces what would otherwise be roughly one sort method per field per entity. Primitive fields use `comparingInt` / `comparingDouble` to avoid boxing, and String fields use `String.CASE_INSENSITIVE_ORDER`.

**Validation in two layers.** `InputPrompter` validates each field as it is typed, so a wrong value only re-asks that one field instead of discarding everything entered so far. `CarInsuranceService` calls `validate()` again before writing to the repository, so the business rules still hold if the Service is ever called from somewhere other than the console UI.

**The fee is computed before validation.** `addInsurance` sets the fee with `FeeCalculator` first and then validates, because the validator requires `fee > 0`.

**Presentation is separated from data.** `OutputFormatter` only formats lists it is given. Filtering and sorting happen in the Service.

## Data Persistence

- Cars are saved to `carsInfo.dat` and insurances to `insurancesInfor.dat` using Java serialization (`Car` and `Insurance` declare a fixed `serialVersionUID`).
- **Safe save:** both lists are first written to `.tmp` files. Only if both writes succeed are they moved over the real files (atomic move when the file system supports it). A failed write therefore never damages the existing data files.
- **Safe load:** loading returns an `Optional`. A missing file is treated as "no data yet", but a corrupted or incompatible file is reported as a failure. On failure the in-memory data is left unchanged, and the Service only replaces data when both files load successfully.
- **Startup:** the program loads data on launch. If loading fails, it warns that saving later will overwrite the existing files and asks whether to continue with empty data.
- **Dirty flag:** the Service tracks unsaved changes. Quit and Load warn the user before unsaved work would be lost.
- **EOF handling:** if the input stream closes (for example Ctrl+D), the program exits with a message instead of looping or crashing.

## Getting Started

**Requirements:** JDK 8 or newer.

The project was developed in NetBeans. To run it from NetBeans, open the project and run `Main`.

To compile and run from the command line, open a terminal in the project root (the folder that contains `src`). Use the commands for your shell. They are **not interchangeable**: in PowerShell, `find` is a different Windows program, so the bash command fails there.

**Windows PowerShell:**

```powershell
mkdir out
javac -encoding UTF-8 -d out (Get-ChildItem src -Recurse -Filter *.java).FullName
java -cp out Main
```

**macOS, Linux, or Git Bash:**

```bash
mkdir out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out Main
```

The `-encoding UTF-8` flag is needed because some source files contain Vietnamese comments and special characters. If Vietnamese names show up garbled in a Windows console, run `chcp 65001` first, or run the program from NetBeans.

Data files are created in the working directory when you first choose Save.

### Example session

```
============================================
        CAR INSURANCE MANAGEMENT
============================================
 1. Add car information
 ...
SELECT AN OPTION (1-10): 1
ENTER LICENSE PLATE (E.G., 50H3-123.45): 50H3-123.45
```

## Known Limitations

- Saving writes two files, so the pair is not fully atomic. If the first rename succeeds and the second fails, the two files can be out of sync. A single combined file would remove this gap.
- Updating a car's registration date is not re-checked against insurance contracts that already exist for that car.
- `getUninsuredCarsReport` checks each car against every insurance record, which is O(n x m). Building a `Set` of insured plates once would make it O(n + m).
- There are no automated tests yet. Good first candidates are `FeeCalculator`, `RecordSorter`, and the validators.
- Console only, with no concurrent access to the data files.

## Possible Improvements

- Unit tests with JUnit for the fee calculation, sorting, and validation rules
- Store cars and insurances in a single file, or move to a lightweight database
- Make the sort menu generated from the enum values so menu and enums cannot drift apart

## Author

Ngoc Thong, Software Engineering student, FPT University.