import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;


public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n--- Accounting Ledger ---");
            System.out.println("D) Add Deposit");
            System.out.println("P) Make Payment (Debit)");
            System.out.println("L) Ledger");
            System.out.println("R) Reports");
            System.out.println("X) Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim().toUpperCase();

            switch (choice) {
                case "D":
                    addDeposit();
                    break;
                case "P":
                    makePayment();
                    break;
                case "L":
                    openLedger();
                    break;
                case "R":
                    openReports();
                    break;
                case "X":
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }

        scanner.close();
    }

    private static void addDeposit() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("\n--- Add Deposit ---");

        System.out.print("Enter description: ");
        String description = scanner.nextLine();

        System.out.print("Enter vendor: ");
        String vendor = scanner.nextLine();

        System.out.print("Enter amount: ");
        String amountInput = scanner.nextLine();
        double amount = Double.parseDouble(amountInput);

        LocalDate date = LocalDate.now();
        LocalTime time = LocalTime.now();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String timeString = time.format(timeFormatter);

        String transactionLine = String.format("%s|%s|%s|%s|%.2f",
                date, timeString, description, vendor, amount);

        try (FileWriter writer = new FileWriter("transactions.csv", true)) {
            writer.write(transactionLine + "\n");
            System.out.println("✅ Deposit added successfully!");
        } catch (IOException e) {
            System.out.println("❌ Error writing to file: " + e.getMessage());
        }
    }

    private static void makePayment() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("\n--- Make Payment (Debit) ---");

        System.out.print("Enter description: ");
        String description = scanner.nextLine();

        System.out.print("Enter vendor: ");
        String vendor = scanner.nextLine();

        // read amount as positive or negative; store it as NEGATIVE
        double amount = 0.0;
        while (true) {
            System.out.print("Enter amount (e.g., 45.67): ");
            String raw = scanner.nextLine().trim();
            try {
                amount = Double.parseDouble(raw);
                amount = -Math.abs(amount); // ensure it’s negative
                break;
            } catch (NumberFormatException ex) {
                System.out.println("That wasn’t a number try again.");
            }
        }

        // timestamp
        LocalDate date = LocalDate.now();
        LocalTime time = LocalTime.now();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String timeString = time.format(timeFormatter);

        // pipe-delimited CSV line: date|time|description|vendor|amount
        String transactionLine = String.format("%s|%s|%s|%s|%.2f",
                date, timeString, description, vendor, amount);

        // append to transactions.csv
        try (FileWriter writer = new FileWriter("transactions.csv", true)) {
            writer.write(transactionLine + "\n");
            System.out.println("✅ Payment recorded!");
        } catch (IOException e) {
            System.out.println("❌ Error writing to file: " + e.getMessage());
        }
    }

    private static void openLedger() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("\n--- Ledger ---");
        System.out.println("A) All");
        System.out.println("D) Deposits");
        System.out.println("P) Payments");
        System.out.print("Enter your choice: ");
        String choice = scanner.nextLine().trim().toUpperCase();

        List<Transaction> transactions = readTransactionsFromFile("transactions.csv");

        switch (choice) {
            case "A":
                printTransactions(transactions);
                break;
            case "D":
                printTransactions(transactions.stream()
                        .filter(t -> t.getAmount() > 0)
                        .toList());
                break;
            case "P":
                printTransactions(transactions.stream()
                        .filter(t -> t.getAmount() < 0)
                        .toList());
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private static List<Transaction> readTransactionsFromFile(String fileName) {
        List<Transaction> list = new ArrayList<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] parts = line.split("\\|");
                if (parts.length < 5) continue;

                LocalDate date = LocalDate.parse(parts[0].trim());
                LocalTime time = LocalTime.parse(parts[1].trim(), timeFormatter);
                String description = parts[2].trim();
                String vendor = parts[3].trim();
                double amount = Double.parseDouble(parts[4].trim());

                list.add(new Transaction(date, time, description, vendor, amount));
            }
        } catch (IOException e) {
            System.out.println("❌ Error reading file: " + e.getMessage());
        }

        return list;
    }

    private static void printTransactions(List<Transaction> transactions) {
        System.out.printf("%-12s %-10s %-25s %-20s %10s%n",
                "Date", "Time", "Description", "Vendor", "Amount");
        System.out.println("-------------------------------------------------------------------------------------");
        for (Transaction t : transactions) {
            System.out.printf("%-12s %-10s %-25s %-20s %10.2f%n",
                    t.getDate(), t.getTime(), t.getDescription(), t.getVendor(), t.getAmount());
        }
    }

    private static void openReports() {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- Reports ---");
            System.out.println("1) Month-to-date");
            System.out.println("2) Previous month");
            System.out.println("3) Year-to-date");
            System.out.println("4) Previous year");
            System.out.println("5) Search by vendor");
            System.out.println("0) Back");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            List<Transaction> transactions = readTransactionsFromFile("transactions.csv");

            switch (choice) {
                case "1":
                    showMonthToDate(transactions);
                    break;
                case "2":
                    showPreviousMonth(transactions);
                    break;
                case "3":
                    showYearToDate(transactions);
                    break;
                case "4":
                    showPreviousYear(transactions);
                    break;
                case "5":
                    searchByVendor(transactions);
                    break;
                case "0":
                    return; // go back to ledger/home
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void showMonthToDate(List<Transaction> transactions) {
        LocalDate today = LocalDate.now();
        LocalDate startOfMonth = today.withDayOfMonth(1);

        List<Transaction> monthToDate = new ArrayList<>();
        for (Transaction t : transactions) {
            if (!t.getDate().isBefore(startOfMonth)) {
                monthToDate.add(t);
            }
        }

        if (monthToDate.isEmpty()) {
            System.out.println("No transactions found for this month.");
        } else {
            printTransactions(monthToDate);
        }
    }

    private static void showPreviousMonth(List<Transaction> transactions) {
        LocalDate today = LocalDate.now();
        LocalDate startOfPrevMonth = today.minusMonths(1).withDayOfMonth(1);
        LocalDate endOfPrevMonth = startOfPrevMonth.withDayOfMonth(startOfPrevMonth.lengthOfMonth());

        List<Transaction> prevMonthTransactions = new ArrayList<>();

        for (Transaction t : transactions) {
            LocalDate date = t.getDate();
            if ((date.isEqual(startOfPrevMonth) || date.isAfter(startOfPrevMonth)) &&
                    (date.isEqual(endOfPrevMonth) || date.isBefore(endOfPrevMonth))) {
                prevMonthTransactions.add(t);
            }
        }

        if (prevMonthTransactions.isEmpty()) {
            System.out.println("No transactions found for previous month.");
        } else {
            printTransactions(prevMonthTransactions);
        }
    }

    private static void showYearToDate(List<Transaction> transactions) {
        LocalDate today = LocalDate.now();
        LocalDate startOfYear = today.withDayOfYear(1);

        List<Transaction> yearToDateTransactions = new ArrayList<>();

        for (Transaction t : transactions) {
            LocalDate date = t.getDate();
            if (!date.isBefore(startOfYear) && !date.isAfter(today)) {
                yearToDateTransactions.add(t);
            }
        }

        if (yearToDateTransactions.isEmpty()) {
            System.out.println("No transactions found for Year-to-Date.");
        } else {
            printTransactions(yearToDateTransactions);
        }
    }

    private static void showPreviousYear(List<Transaction> transactions) {
        LocalDate today = LocalDate.now();
        int previousYear = today.minusYears(1).getYear();

        LocalDate startOfPrevYear = LocalDate.of(previousYear, 1, 1);
        LocalDate endOfPrevYear = LocalDate.of(previousYear, 12, 31);

        List<Transaction> prevYearTransactions = new ArrayList<>();

        for (Transaction t : transactions) {
            LocalDate date = t.getDate();
            if ((date.isEqual(startOfPrevYear) || date.isAfter(startOfPrevYear)) &&
                    (date.isEqual(endOfPrevYear) || date.isBefore(endOfPrevYear))) {
                prevYearTransactions.add(t);
            }
        }

        if (prevYearTransactions.isEmpty()) {
            System.out.println("No transactions found for previous year.");
        } else {
            printTransactions(prevYearTransactions);
        }
    }


    private static void searchByVendor(List<Transaction> transactions) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter the vendor name to search for: ");
        String vendorSearch = scanner.nextLine().trim().toLowerCase();

        List<Transaction> matchingTransactions = new ArrayList<>();

        for (Transaction t : transactions) {
            if (t.getVendor().toLowerCase().contains(vendorSearch)) {
                matchingTransactions.add(t);
            }
        }

        if (matchingTransactions.isEmpty()) {
            System.out.println("No transactions found for vendor: " + vendorSearch);
        } else {
            printTransactions(matchingTransactions);
        }
    }



}