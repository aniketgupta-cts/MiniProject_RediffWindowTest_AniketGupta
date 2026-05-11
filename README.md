# Rediff Window Check Automation

## Project Description

This project automates validation of the **Terms and Conditions window behavior** on the Rediff website using Selenium WebDriver and TestNG.  
The test suite verifies navigation, window handling, and UI elements while running **in parallel on Google Chrome and Microsoft Edge**.

The project is designed to run both from **IntelliJ IDEA** and via **Maven CLI**, with consistent behavior in both environments.

---

## Test Coverage

The automation validates the following scenarios:

- Visibility of the *Create Account* link
- Navigation to the Create Account page
- Counting all HTTPS links on the registration page
- Visibility and clickability of the *Terms and Conditions* link
- Opening of a child window on clicking *Terms and Conditions*
- Validation of the child window title

---

## Running the Tests

### Run from IntelliJ IDEA

1. Open `src/test/resources/testng.xml`
2. Right-click the file
3. Select **Run testng.xml**

### Run from Maven CLI

Ensure Maven is installed and available in PATH.

From the project root directory:

```bash
mvn clean test
```