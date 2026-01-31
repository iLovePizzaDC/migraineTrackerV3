package com.unrealpizza.migrainetrackerv3.model.impl;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.unrealpizza.migrainetrackerv3.model.capi.User;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserVo implements User {
    private String email;
    private boolean self;

    @Override
    public String getEmail() {
        return email;
    }

    @Override
    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public boolean isSelf() {
        return self;
    }

    @Override
    public void setSelf(boolean self) {
        this.self = self;
    }
}
