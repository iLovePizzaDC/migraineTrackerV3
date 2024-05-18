package com.unrealpizza.migrainetrackerv3.model.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.User;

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
