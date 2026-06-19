// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/data/model/User.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.data.model;

public class User {
    public String id;
    public String email;
    // Some endpoints return `name`, others `fullName` — keep both for compatibility
    public String name;
    public String fullName;
    public String phone;
    public String role;
    public String createdAt;
}
