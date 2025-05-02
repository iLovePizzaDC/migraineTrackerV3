package com.unrealpizza.migrainetrackerv3.model.capi;

public interface Midas {

    boolean isWorkMissed();

    void setWorkMissed(boolean workMissed);

    boolean isWorkImpaired();

    void setWorkImpaired(boolean workImpaired);

    boolean isChoresMissed();

    void setChoresMissed(boolean choresMissed);

    boolean isChoresImpaired();

    void setChoresImpaired(boolean choresImpaired);

    boolean isSocialMissed();

    void setSocialMissed(boolean socialMissed);
}
