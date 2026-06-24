package com.unrealpizza.migrainetrackerv3.dto;

public class MidasDto {

    private boolean workMissed;
    private boolean workImpaired;
    private boolean choresMissed;
    private boolean choresImpaired;
    private boolean socialMissed;

    public boolean isWorkMissed() {
        return workMissed;
    }

    public void setWorkMissed(boolean workMissed) {
        this.workMissed = workMissed;
    }

    public boolean isWorkImpaired() {
        return workImpaired;
    }

    public void setWorkImpaired(boolean workImpaired) {
        this.workImpaired = workImpaired;
    }

    public boolean isChoresMissed() {
        return choresMissed;
    }

    public void setChoresMissed(boolean choresMissed) {
        this.choresMissed = choresMissed;
    }

    public boolean isChoresImpaired() {
        return choresImpaired;
    }

    public void setChoresImpaired(boolean choresImpaired) {
        this.choresImpaired = choresImpaired;
    }

    public boolean isSocialMissed() {
        return socialMissed;
    }

    public void setSocialMissed(boolean socialMissed) {
        this.socialMissed = socialMissed;
    }
}
