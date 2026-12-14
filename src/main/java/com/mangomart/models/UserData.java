package com.mangomart.models;

/** Plain data holder, saved to / loaded from the test-data JSON file. */
public class UserData {
    public String fullName;
    public String email;
    public String password;
    /** Used by the change-password test. */
    public String newPassword;
    /** A password that is never valid for this user. Used by negative tests. */
    public String wrongPassword;

    public UserData() { }

    public String firstName() {
        return fullName.trim().split(" ")[0];
    }
}
