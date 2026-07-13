package com.siddhu.contactcenter;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Cloud Contact Center Ticket Management System
 * A console-based Core Java application that simulates how a contact
 * center logs customer issues, assigns them to support agents based on
 * current workload, escalates unresolved issues, and reports status.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final ContactCenterService service = new ContactCenterService();

    public static void main(String[] args) {
        seedAgents();
        System.out.println("=== Cloud Contact Center Ticket Management System ===");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> createTicketFlow();
                case "2" -> viewAllTickets();
                case "3" -> viewTicketsByStatus();
                case "4" -> escalateTicketFlow();
                case "5" -> resolveTicketFlow();
                case "6" -> viewAgents();
                case "7" -> viewStatusReport();
                case "0" -> {
                    running = false;
                    System.out.println("Exiting. Ticket activity saved to tickets.log");
                }
                default -> System.out.println("Invalid option, try again.");
            }
        }
    }

    private static void seedAgents() {
        service.addAgent("Ravi Teja");
        service.addAgent("Anitha Reddy");
        service.addAgent("Kiran Kumar");
    }

    private static void printMenu() {
        System.out.println("\n1. Create Ticket");
        System.out.println("2. View All Tickets (sorted by priority)");
        System.out.println("3. View Tickets by Status");
        System.out.println("4. Escalate Ticket");
        System.out.println("5. Resolve Ticket");
        System.out.println("6. View Agents & Workload");
        System.out.println("7. View Status Report");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void createTicketFlow() {
        System.out.print("Customer name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Issue description: ");
        String issue = scanner.nextLine().trim();
        System.out.print("Priority (LOW, MEDIUM, HIGH, CRITICAL): ");
        String priorityInput = scanner.nextLine().trim().toUpperCase();

        Priority priority;
        try {
            priority = Priority.valueOf(priorityInput);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid priority, defaulting to MEDIUM.");
            priority = Priority.MEDIUM;
        }

        Ticket ticket = service.createTicket(name, issue, priority);
        System.out.println("Ticket created: " + ticket);
    }

    private static void viewAllTickets() {
        List<Ticket> tickets = service.getTicketsByPriority();
        if (tickets.isEmpty()) {
            System.out.println("No tickets yet.");
            return;
        }
        tickets.forEach(System.out::println);
    }

    private static void viewTicketsByStatus() {
        System.out.print("Status (OPEN, IN_PROGRESS, ESCALATED, RESOLVED, CLOSED): ");
        String input = scanner.nextLine().trim().toUpperCase();
        try {
            Status status = Status.valueOf(input);
            List<Ticket> tickets = service.getTicketsByStatus(status);
            if (tickets.isEmpty()) {
                System.out.println("No tickets with status " + status);
            } else {
                tickets.forEach(System.out::println);
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid status.");
        }
    }

    private static void escalateTicketFlow() {
        System.out.print("Ticket ID to escalate: ");
        int id = readInt();
        System.out.println(service.escalateTicket(id) ? "Ticket escalated." : "Ticket not found.");
    }

    private static void resolveTicketFlow() {
        System.out.print("Ticket ID to resolve: ");
        int id = readInt();
        System.out.println(service.resolveTicket(id) ? "Ticket resolved." : "Ticket not found.");
    }

    private static void viewAgents() {
        service.getAgents().forEach(System.out::println);
    }

    private static void viewStatusReport() {
        Map<Status, Long> report = service.generateStatusReport();
        System.out.println("--- Ticket Status Report ---");
        report.forEach((status, count) -> System.out.println(status + ": " + count));
    }

    private static int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
