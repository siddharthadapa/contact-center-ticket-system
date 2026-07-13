package com.siddhu.contactcenter;

public class Agent {
    private final int id;
    private final String name;
    private int activeTicketCount;

    public Agent(int id, String name) {
        this.id = id;
        this.name = name;
        this.activeTicketCount = 0;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getActiveTicketCount() {
        return activeTicketCount;
    }

    public void incrementLoad() {
        activeTicketCount++;
    }

    public void decrementLoad() {
        if (activeTicketCount > 0) {
            activeTicketCount--;
        }
    }

    @Override
    public String toString() {
        return "Agent#" + id + " - " + name + " (active tickets: " + activeTicketCount + ")";
    }
}
