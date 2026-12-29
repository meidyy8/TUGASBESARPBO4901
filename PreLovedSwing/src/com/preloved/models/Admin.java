package com.preloved.models;
public class Admin extends User {
    public Admin(int id, String name, String email, String address) { super(id, name, email, "ADMIN", address); }
    @Override public boolean canAccessAdminPanel() { return true; }
}
