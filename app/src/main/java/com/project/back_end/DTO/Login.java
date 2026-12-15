package com.project.back_end.DTO;

// Login request body: { "email": "...", "password": "..." }
public class Login {

    // Email used to log in
    private String email;

    // Password to verify the user's identity
    private String password;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
