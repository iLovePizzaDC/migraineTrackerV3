package com.unrealpizza.migrainetrackerv3.model.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.Midas;

public class MidasVo implements Midas {

    private boolean workMissed;
    private boolean workImpaired;
    private boolean choresMissed;
    private boolean choresImpaired;
    private boolean socialMissed;

    @Override
    public boolean isWorkMissed() {

        return workMissed;
    }

    @Override
    public void setWorkMissed(boolean workMissed) {

        this.workMissed = workMissed;
    }

    @Override
    public boolean isWorkImpaired() {

        return workImpaired;
    }

    @Override
    public void setWorkImpaired(boolean workImpaired) {

        this.workImpaired = workImpaired;
    }

    @Override
    public boolean isChoresMissed() {

        return choresMissed;
    }

    @Override
    public void setChoresMissed(boolean choresMissed) {

        this.choresMissed = choresMissed;
    }

    @Override
    public boolean isChoresImpaired() {

        return choresImpaired;
    }

    @Override
    public void setChoresImpaired(boolean choresImpaired) {

        this.choresImpaired = choresImpaired;
    }

    @Override
    public boolean isSocialMissed() {

        return socialMissed;
    }

    @Override
    public void setSocialMissed(boolean socialMissed) {

        this.socialMissed = socialMissed;
    }
}
