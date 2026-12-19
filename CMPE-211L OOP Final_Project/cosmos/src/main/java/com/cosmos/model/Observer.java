package com.cosmos.model;

public class Observer extends User {
    public Observer(int id, String username) { super(id, username); }
    @Override public String getRole() { return "OBSERVER"; }
    @Override public boolean canManageClubs() { return false; }
}
