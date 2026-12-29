package com.preloved.models;
public class Buyer extends User {
    public Buyer(int id, String name, String email, String address) { super(id, name, email, "BUYER", address); }
    @Override public boolean canAccessAdminPanel() { return false; }
}
