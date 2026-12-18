package com.unrealpizza.migrainetrackerv3.domain;

public final class EventSummary {

    public static final String MIGRAINE = "Migraine";
    public static final String PROPHYLAXIS = "Prophylaxis";

    private EventSummary() {
    }

    public static boolean isMigraine(String summary) {
        return summary != null && summary.contains(MIGRAINE);
    }

    public static boolean isProphylaxis(String summary) {
        return PROPHYLAXIS.equals(summary);
    }
}
