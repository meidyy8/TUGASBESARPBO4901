package com.preloved.models;
import com.preloved.interfaces.Authenticatable;
public abstract class User implements Authenticatable {
    private final int id; private final String name, email, role, address;
    protected User(int id, String name, String email, String role, String address) {
        this.id = id; this.name = name; this.email = email; this.role = role; this.address = address;
    }
    public int getId() { return id; } public String getName() { return name; }
    public String getEmail() { return email; } public String getAddress() { return address; }
    @Override public String getRole() { return role; }
}
