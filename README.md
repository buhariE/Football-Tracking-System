# FOOTBALL TRAINING SYSTEM v1.1

## Table of Contents

1. [Introduction](#introduction)
2. [Requirements](#requirements)
3. [How to Run the Program](#how-to-run-the-program)
4. [Interacting with the Application](#interacting-with-the-application)
5. [JavaFX Configuration](#javafx-configuration)
6. [Notes](#notes)
7. [Authors](#authors)

---

## Introduction

**FOOTBALL TRAINING SYSTEM v1.1** is a JavaFX-based application designed to provide a graphical user interface (GUI) for tracking workout routines and report generation for users.

---

## Requirements

Before running the program, ensure you meet the following requirements:

1. **Java Development Kit (JDK)**
    - Minimum version: **JDK 17** (or later).
    - JavaFX requires JDK 11+.

2. **JavaFX SDK**
    - Download from the official [JavaFX website](https://openjfx.io/).
    - Example setup: JavaFX SDK version `23.0.2` installed at:
      ```
      C:\Program Files\Java\javafx-sdk-23.0.2
      ```

3. **Command Prompt/Terminal**
    - A terminal application to execute the required commands.

---

## How to Run the Program

### 1. Run the `.jar` File (Recommended)

After building the project, run the JAR file using the following script:

#### Windows
```bash
java --module-path "C:\Program Files\Java\javafx-sdk-24\lib" --add-modules javafx.controls,javafx.fxml -jar CPSC233W25PROJECT.jar
```

#### macOS/Linux
```bash
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -jar CPSC233W25PROJECT.jar
```

**Explanation of Command Flags:**
- `--module-path`: Specifies the path to the JavaFX SDK `lib` folder.
- `--add-modules`: Loads necessary JavaFX modules:
   - `javafx.controls`: Adds JavaFX UI components.
   - `javafx.fxml`: Adds FXML support.
- `-jar`: Runs the compiled project JAR file.

---
### 2. (Optional) Run from `.class` Files

If you prefer running from compiled `.class` files instead of a JAR:
#### Windows
```bash
cd path\to\your\project\target\classes

java --module-path "C:\Program Files\Java\javafx-sdk-24\lib" --add-modules javafx.controls,javafx.fxml controller.Application
```

#### macOS/Linux
```bash
cd /path/to/your/project/target/classes

java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml controller.Application
```

> Ensure your `Application` class with the `main()` method is located in the `controller` package.

---

## Interacting with the Application


1. **Login Window**:
    - The application launches with a Log In window.
    - Fill in Username & Password text fields to log in, if account exist.
    - On successful log in, it takes you directly to Dashboard window.
    - For new users there is a link below the login button that takes you to sign up window
      for registration.

2. **Sign Up Window**:
    - Step 1 : Create **username** and **password**, information on valid username and password can be found by clicking the '?' beside respective text fields. Once you are done there is a next button to take you to the next step.
    - Step 2 : Enter Level details. Choose **Current level** and **Goal level** from the choice boxes. 
    - Step 3 : Enter Workout details. Select Position,Frequency and Duration and click next button. This is the last step for registration.

3. **Dashboard**:
    - Main hub after login.
    - Contains a sidebar with 4 menu options:
      - Workout Plan
      - Log Workout
      - Report
      - About

4. **Workout plan**:
    - Displays a grid of skill cards based on your football position. Each card shows:
      - Skill name.
      - List of exercises
      - Related Skill Effect

5. **Log Workout**:
   - Choose a skill from the dropdown.
   - Enter time spent on each of 5 exercises.
   - Validates input based on your allowed session duration.
   - Prevents logging the same skill twice in one day.
   - Calculates session completion percentage and updates your progress.

6. **Report**:
   - Displays progress in a table and bar chart.
   - Summarizes percentage completion for each skill.
   - Shows date ranges.
   - Allows exporting a detailed report as a PDF.

7. **About**:
   - Opens a modal showing application name and contributors using a styled layout (FXML-based).

8. **Log out**:
   - Ends the session and returns you to the login screen.

---

## JavaFX Configuration
### Changing JavaFX Installation Path

If the JavaFX SDK is installed in an alternate location, adjust the module path in the command to reflect the correct `lib` folder.
Example (Windows):
```bash
--module-path "D:\New\Path\To\javafx-sdk\lib"
```

### Operating System Adjustments

On macOS/Linux, replace file path separators (`\`) with forward slashes (`/`).

Example:
```bash
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml controller.Application
```

---

## Notes

   - Make sure FXML files (e.g., Login.fxml, Dashboard.fxml) are in the same directory as their controllers.
   - The main window is titled: Football Tracking System
   - Common issues include:
     - JavaFX not added to module path.
     - JDK or SDK version mismatch.
   - UI uses a custom font (“Avenir Next Condensed Demi Bold”) and dark theme styles.

---
### Authors

- Aaditya Dhungana : aaditya.dhungana@ucalgary.ca
- Emmanuel Buhari  : emmanuel.buhari@ucalgary.ca
- Geffery Addai    : geffery.addai1@ucalgary.ca

---
