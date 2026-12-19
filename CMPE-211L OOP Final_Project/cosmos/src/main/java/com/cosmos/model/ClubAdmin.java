package com.cosmos.model;

/** Inheritance: an admin is an observer who may also manage clubs. */
public class ClubAdmin extends Observer {
    public ClubAdmin(int id, String username) { super(id, username); }
    @Override public String getRole() { return "CLUB_ADMIN"; }
    @Override public boolean canManageClubs() { return true; }
}
