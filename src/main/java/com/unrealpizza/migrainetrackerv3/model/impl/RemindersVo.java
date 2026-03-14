package com.unrealpizza.migrainetrackerv3.model.impl;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.unrealpizza.migrainetrackerv3.model.capi.Reminders;

@JsonInclude(JsonInclude.Include.NON_NULL)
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
