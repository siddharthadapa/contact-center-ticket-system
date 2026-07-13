package com.siddhu.contactcenter;

import java.io.*;
import java.util.*;

/**
 * Core service layer for the Cloud Contact Center Ticket Management System.
 * Handles ticket creation, priority-based agent assignment, escalation,
 * resolution, reporting, and simple file-based persistence.
 *
 * File persistence is local (tickets.log) but is intentionally isolated
 * behind saveToFile()/loadFromFile() so it can later be swapped for a
 * cloud object store (e.g. AWS S3) without touching the rest of the app.
 */
public class ContactCenterService {

    private final List<Agent> agents = new ArrayList<>();
    private final List<Ticket> tickets = new ArrayList<>();
    private int nextTicketId = 1;

    private static final String LOG_FILE = "tickets.log";

    public Agent addAgent(String name) {
        Agent agent = new Agent(agents.size() + 1, name);
        agents.add(agent);
        return agent;
    }

    public List<Agent> getAgents() {
        return agents;
    }

    /**
     * Creates a ticket and auto-assigns it to the least-loaded agent.
     * Falls back to "Unassigned" if no agents exist yet.
     */
    public Ticket createTicket(String customerName, String issueDescription, Priority priority) {
        Ticket ticket = new Ticket(nextTicketId++, customerName, issueDescription, priority);
        Agent chosen = pickLeastLoadedAgent();
        if (chosen != null) {
            ticket.setAssignedAgent(chosen);
            ticket.setStatus(Status.IN_PROGRESS);
            chosen.incrementLoad();
        }
        tickets.add(ticket);
        appendToLog(ticket, "CREATED");
        return ticket;
    }

    private Agent pickLeastLoadedAgent() {
        return agents.stream()
                .min(Comparator.comparingInt(Agent::getActiveTicketCount))
                .orElse(null);
    }

    public boolean escalateTicket(int ticketId) {
        Optional<Ticket> found = findTicket(ticketId);
        if (found.isEmpty()) return false;
        Ticket ticket = found.get();
        ticket.setStatus(Status.ESCALATED);
        appendToLog(ticket, "ESCALATED");
        return true;
    }

    public boolean resolveTicket(int ticketId) {
        Optional<Ticket> found = findTicket(ticketId);
        if (found.isEmpty()) return false;
        Ticket ticket = found.get();
        ticket.setStatus(Status.RESOLVED);
        if (ticket.getAssignedAgent() != null) {
            ticket.getAssignedAgent().decrementLoad();
        }
        appendToLog(ticket, "RESOLVED");
        return true;
    }

    public Optional<Ticket> findTicket(int ticketId) {
        return tickets.stream().filter(t -> t.getId() == ticketId).findFirst();
    }

    /** Tickets sorted so the most urgent (CRITICAL first) appear on top. */
    public List<Ticket> getTicketsByPriority() {
        List<Ticket> sorted = new ArrayList<>(tickets);
        sorted.sort(Comparator.comparingInt(t -> t.getPriority().getRank()));
        return sorted;
    }

    public List<Ticket> getTicketsByStatus(Status status) {
        List<Ticket> result = new ArrayList<>();
        for (Ticket t : tickets) {
            if (t.getStatus() == status) result.add(t);
        }
        return result;
    }

    public List<Ticket> getAllTickets() {
        return tickets;
    }

    /** Simple counts report: how many tickets are in each status. */
    public Map<Status, Long> generateStatusReport() {
        Map<Status, Long> report = new EnumMap<>(Status.class);
        for (Status s : Status.values()) {
            report.put(s, tickets.stream().filter(t -> t.getStatus() == s).count());
        }
        return report;
    }

    private void appendToLog(Ticket ticket, String event) {
        try (FileWriter fw = new FileWriter(LOG_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(event + " | " + ticket);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Warning: could not write to log file (" + e.getMessage() + ")");
        }
    }
}
