// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/data/model/UpdateCartRequest.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.data.model;

public class UpdateCartRequest {
    public int quantity;

    // No-arg constructor for ease of use from UI code and for JSON deserialization
    public UpdateCartRequest() {
    }

    public UpdateCartRequest(int quantity) {
        this.quantity = quantity;
    }
}
