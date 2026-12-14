package com.mangomart.models;

public class ProfileUpdate {
    public String fullName;
    public String phone;
    public String address;
    public String city;
    public String pin;

    public ProfileUpdate() { }

    public String firstName() {
        return fullName.trim().split(" ")[0];
    }
}
