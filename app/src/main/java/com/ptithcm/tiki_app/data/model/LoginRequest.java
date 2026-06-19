// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/data/model/LoginRequest.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.data.model;

public class LoginRequest {
    public String email;
    public String password;

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }
}
