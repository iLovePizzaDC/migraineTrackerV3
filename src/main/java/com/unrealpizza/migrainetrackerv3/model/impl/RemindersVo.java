package com.unrealpizza.migrainetrackerv3.model.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.Reminders;

public class RemindersVo implements Reminders {

    private boolean useDefault;

    @Override
    public boolean isUseDefault() {

        return useDefault;
    }

    @Override
    public void setUseDefault(boolean useDefault) {

        this.useDefault = useDefault;
    }
}
