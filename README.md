💰 Personal Budget & Subscription Analyzer
Author: Aneesh Bagad (Reg No: 24BAI10788)

A command-line application built in Java that helps users track recurring expenses, calculate their true disposable income, and flag subscriptions that consume a disproportionate amount of their monthly budget — solving the real-world problem of subscription fatigue and overdrawn accounts.

🖼️ Features
Feature Description
Income Tracking Input and update your total monthly gross income
Subscription Management Add, view, and remove recurring expenses (e.g., Netflix, Gym)
Disposable Income Calc Automatically subtracts total subscription costs from gross income
Percentage Analysis Calculates the exact percentage of your budget each service consumes
Warning Alerts Automatically flags subscriptions that exceed a safe budget threshold (e.g., > 5%)
Data Validation Prevents app crashes when users type letters instead of numbers
Persistent Storage Subscriptions are saved to a plain-text file — survive app restarts

🗂️ Project Structure
BudgetAnalyzer/
├── src/
│ └── budgetapp/
│ ├── Main.java ← Entry point (CLI Menu)
│ ├── model/
│ │ ├── Account.java ← Manages income and disposable balance
│ │ ├── Transaction.java ← Base class for money movement (OOP)
│ │ └── Subscription.java ← Subclass for recurring expenses (Inheritance)
│ ├── service/
│ │ ├── BudgetService.java ← Business logic & list management
│ │ └── ReportAnalyzer.java ← Percentage math and warning generation
│ └── util/
│ ├── InputValidator.java ← Safe Scanner input handling
│ └── FileHandler.java ← File I/O persistence
├── data/
│ └── budget.dat ← Auto-created on first run
├── compile.sh ← Linux/macOS build script
├── compile.bat ← Windows build script
└── README.md

✅ Prerequisites
Java JDK 17 or higher

No external libraries — only the Java Standard Library

Verify your installation:

Bash
java -version
javac -version
Both should report version 17 or above.

🚀 How to Run
Option 1 — Linux / macOS
Bash

# 1. Clone or download the project

git clone https://github.com/YOUR_USERNAME/budget-analyzer.git
cd budget-analyzer

# 2. Make the script executable (one-time step)

chmod +x compile.sh

# 3. Compile and run

./compile.sh run
Option 2 — Windows
DOS
REM Open Command Prompt in the project folder, then:
compile.bat run
Option 3 — Manual (any OS)
Bash

# Compile

mkdir out
find src -name "\*.java" | xargs javac -d out # Linux/macOS

# OR on Windows:

dir /s /b src\*.java > out\sources.txt && javac -d out @out\sources.txt

# Run (from project root — important for the data/ path)

java -cp out budgetapp.Main
Option 4 — IntelliJ IDEA / Eclipse
Open the project root as an existing project

Mark src/ as the Sources Root

Set budgetapp.Main as the run configuration's main class

Run the project from the IDE

Important: Always run from the project root directory so that data/budget.dat is created in the right place.

🎮 How to Use
Setting Your Income
Launch the app and select Option 1: Set Monthly Income from the main menu.

Enter your total monthly take-home pay (e.g., 3500.50).

Adding a Subscription
Select Option 2: Add Subscription.

Fill in the service name (e.g., Spotify), category (e.g., Entertainment), and monthly cost (e.g., 10.99).

Generating the Analysis Report
Select Option 3: View Budget Report.

The system will print out your gross income, list all subscriptions, show your true disposable income, and print warnings for any subscription eating up too much of your budget.

Deleting a Subscription
Select Option 4: Remove Subscription.

Enter the exact name or ID of the subscription you wish to cancel to remove it from your budget pool.

🎨 CLI Output Legend
Since this is a text-based application, it uses specific tags to draw your eye to important financial data:

Tag format Meaning
[INFO] Standard system message (e.g., "Subscription added successfully")
[BALANCE] Displays your true, safe-to-spend disposable income
[WARNING] Triggered when a single subscription exceeds 5% of your total income
[ALERT] Triggered when total combined subscriptions exceed 20% of your income

💾 Data File
User data is stored in data/budget.dat (created automatically). The file uses a pipe-delimited format:

# Account Income setup

INCOME|3500.50

# Subscriptions

SUB|1|Netflix|Entertainment|15.99
SUB|2|Equinox Gym|Health|180.00
SUB|3|Adobe CC|Software|54.99
You can safely back this file up or delete it to completely reset your budget profile.

🔧 Java Concepts Demonstrated
Concept Where
OOP — Encapsulation Account.java — private fields for balance, getters/setters
OOP — Inheritance Subscription extends Transaction
Control Flow & Logic ReportAnalyzer.java — if/else checks for percentage thresholds
Exception Handling InputValidator.java — try-catch to prevent InputMismatchException
File I/O BufferedReader / BufferedWriter in FileHandler
Collections ArrayList to dynamically store and iterate through subscriptions
Math/Formatting System.out.printf("%.2f") to properly display currency

🐛 Troubleshooting
Problem Solution
javac: command not found Install JDK 17+ and add it to your PATH
App crashes on typing Ensure you aren't typing symbols (like $) when prompted for numeric amounts
Data not saving Make sure you run from the project root, not from src/ or out/
Math looks slightly off Standard double precision can cause 0.0001 differences; refer to the formatted [BALANCE] output
