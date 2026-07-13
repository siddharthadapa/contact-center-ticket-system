package com.siddhu.contactcenter;

public enum Priority {
    LOW(4),
    MEDIUM(3),
    HIGH(2),
    CRITICAL(1);

    private final int rank; // lower number = higher urgency

    Priority(int rank) {
        this.rank = rank;
    }

    public int getRank() {
        return rank;
    }
}
