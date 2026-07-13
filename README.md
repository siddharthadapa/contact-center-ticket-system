# Cloud Contact Center Ticket Management System

A console-based Core Java application that simulates how a contact center
logs customer issues, assigns them to support agents, escalates unresolved
issues, and tracks resolution status.

## Features

- **Create tickets** with customer name, issue description, and priority (LOW, MEDIUM, HIGH, CRITICAL)
- **Automatic agent assignment** — each new ticket is routed to the agent with the lowest current workload
- **Priority-based viewing** — tickets sort with CRITICAL/HIGH issues surfaced first
- **Escalation and resolution workflow** — move tickets through OPEN → IN_PROGRESS → ESCALATED → RESOLVED
- **Status reporting** — quick counts of tickets by status
- **Activity logging** — every create/escalate/resolve event is appended to `tickets.log`

## Tech Stack

Core Java (OOP, Enums, Collections, Streams, File I/O) — no external dependencies or frameworks.

## Project Structure

```
src/com/siddhu/contactcenter/
├── Priority.java              # Enum: LOW, MEDIUM, HIGH, CRITICAL
├── Status.java                # Enum: OPEN, IN_PROGRESS, ESCALATED, RESOLVED, CLOSED
├── Agent.java                 # Support agent with workload tracking
├── Ticket.java                # Ticket entity
├── ContactCenterService.java  # Business logic: assignment, escalation, reporting
└── Main.java                  # Console menu / entry point
```

## How to Run

```bash
# Compile
javac -d bin src/com/siddhu/contactcenter/*.java

# Run
java -cp bin com.siddhu.contactcenter.Main
```

## Sample Output

```
=== Cloud Contact Center Ticket Management System ===

1. Create Ticket
2. View All Tickets (sorted by priority)
3. View Tickets by Status
4. Escalate Ticket
5. Resolve Ticket
6. View Agents & Workload
7. View Status Report
0. Exit
Choose an option: 1
Customer name: Priya Singh
Issue description: Call drop issue
Priority (LOW, MEDIUM, HIGH, CRITICAL): CRITICAL
Ticket created: Ticket#1 | CRITICAL | IN_PROGRESS | Customer: Priya Singh | Agent: Anitha Reddy | Issue: Call drop issue | Created: 13-07-2026 02:16
```

## Design Notes

- File persistence (`tickets.log`) is isolated inside `ContactCenterService`,
  so it can be swapped for a cloud object store (e.g. AWS S3) later without
  changing the rest of the application.
- Agent assignment uses a least-loaded strategy so ticket volume is spread
  evenly across the team, similar to basic load balancing used in real
  contact center / call routing systems.
