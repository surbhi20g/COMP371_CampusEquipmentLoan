package ca.ufv.comp371.ui;

import ca.ufv.comp371.domain.*;
import ca.ufv.comp371.service.LoanService;

import java.util.Scanner;

public final class ConsoleMenu {
    private final Scanner scanner;
    private final LoanService service;

    public ConsoleMenu(Scanner scanner, LoanService service) {
        this.scanner = scanner;
        this.service = service;
    }

    public void run() {
        while (true) {
            System.out.println("""

                    ===== CAMPUS EQUIPMENT LOAN SYSTEM =====
                    1. Register equipment
                    2. View equipment
                    3. Request equipment loan
                    4. Approve loan
                    5. Reject loan
                    6. Check out equipment
                    7. Return equipment
                    8. View all loans
                    0. Exit
                    """);

            System.out.print("Choose an option: ");
            if (!scanner.hasNextLine()) {
                break;
            }

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> registerEquipment();
                    case "2" -> viewEquipment();
                    case "3" -> requestLoan();
                    case "4" -> updateLoan("approve");
                    case "5" -> updateLoan("reject");
                    case "6" -> updateLoan("checkout");
                    case "7" -> updateLoan("return");
                    case "8" -> viewLoans();
                    case "0" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid menu option.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private String ask(String question) {
        System.out.print(question);
        return scanner.nextLine().trim();
    }

    private void registerEquipment() {
        String id = ask("Equipment ID: ");
        String name = ask("Equipment name: ");

        System.out.println("Categories: LAPTOP, CAMERA, PROJECTOR");
        EquipmentCategory category = EquipmentCategory.valueOf(
                ask("Category: ").toUpperCase());

        service.registerEquipment(id, name, category);
        System.out.println("Equipment registered successfully.");
    }

    private void viewEquipment() {
        var equipment = service.equipmentList();

        if (equipment.isEmpty()) {
            System.out.println("No equipment registered.");
            return;
        }

        for (Equipment item : equipment) {
            System.out.printf("%s | %s | %s%n",
                    item.equipmentId(),
                    item.name(),
                    item.category());
        }
    }

    private void requestLoan() {
        String studentId = ask("Student ID: ");
        String equipmentId = ask("Equipment ID: ");
        int days = Integer.parseInt(ask("Number of days: "));

        Loan loan = service.requestLoan(studentId, equipmentId, days);

        System.out.println("Loan request created successfully.");
        System.out.println("Loan ID: " + loan.loanId());
        System.out.println("Status: " + loan.status());
    }

    private void updateLoan(String action) {
        String loanId = ask("Enter Loan ID: ");
        Loan loan;

        switch (action) {
            case "approve" -> loan = service.approveLoan(loanId);
            case "reject" -> loan = service.rejectLoan(loanId);
            case "checkout" -> loan = service.checkOutLoan(loanId);
            case "return" -> loan = service.returnLoan(loanId);
            default -> throw new IllegalArgumentException("Unknown action.");
        }

        System.out.println("Operation completed.");
        System.out.println("New status: " + loan.status());

        if (loan.dueAt() != null) {
            System.out.println("Due date: " + loan.dueAt());
        }
    }

    private void viewLoans() {
        var loans = service.loanList();

        if (loans.isEmpty()) {
            System.out.println("No loans found.");
            return;
        }

        for (Loan loan : loans) {
            System.out.println("-----------------------------");
            System.out.println("Loan ID: " + loan.loanId());
            System.out.println("Student: " + loan.studentId());
            System.out.println("Equipment: " + loan.equipmentId());
            System.out.println("Duration: " + loan.requestedDays() + " days");
            System.out.println("Status: " + loan.status());
        }
    }
}
