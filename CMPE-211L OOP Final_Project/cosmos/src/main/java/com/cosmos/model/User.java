package com.cosmos.model;

public abstract class User {
    private final int id;
    private final String username;
    protected User(int id, String username) { this.id = id; this.username = username; }
    public int getId() { return id; }
    public String getUsername() { return username; }
    public abstract String getRole();
    public abstract boolean canManageClubs();
}
