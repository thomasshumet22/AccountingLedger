# Accounting Ledger Project

This project is a simple console-based accounting ledger built in Java.  
It lets users keep track of deposits and payments, view all their transactions in a ledger, and run different types of reports like month-to-date or by vendor.

I built this as part of my Year Up Java coursework to practice object-oriented programming, working with files, and handling user input.

---

## Features

- **Add Deposit** – Add money to the ledger. The program saves it as a positive number in a CSV file.
- **Make Payment** – Record a payment. These are saved as negative numbers.
- **Ledger** – View transactions stored in the file. You can see:
    - All transactions
    - Only deposits
    - Only payments
- **Reports** – Run filters to see:
    1. Month-to-date
    2. Previous month
    3. Year-to-date
    4. Previous year
    5. Transactions by vendor name

---

## How It Works

All transactions are saved in a file called `transactions.csv` in this format:

YYYY-MM-DD|HH:mm:ss|Description|Vendor|Amount

makefile
Copy code

Example:
2025-10-12|09:30:05|Groceries|Safeway|-54.23

yaml
Copy code

The program uses that file to display data in the Ledger and Reports menus.

---

## Running the Program

1. Open the project in IntelliJ IDEA.
2. Run `Main.java`.
3. Use the menu options to add transactions or view reports.

> Make sure you have Java 17+ installed.

---

## What I Practiced

- Basic **object-oriented programming** (creating classes and methods)
- **File I/O** in Java for reading/writing CSV data
- Using **LocalDate** and **LocalTime** for date-based filters
- Writing a clean, menu-based console program

---

## Example Output

Welcome to the Accounting Ledger
D) Add Deposit
P) Make Payment
L) Ledger
R) Reports
X) Exit
Enter your choice: D

--- Add Deposit ---
Enter description: Paycheck
Enter vendor: Company XYZ
Enter amount: 2000
Deposit recorded!

Enter your choice: L
--- Ledger ---
A) All
D) Deposits
P) Payments
Enter your choice: A

yaml
Copy code

---




## Author

Thomas Shumet  
Year Up Seattle — App Development Track  
October 2025