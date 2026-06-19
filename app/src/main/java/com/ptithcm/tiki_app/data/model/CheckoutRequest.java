// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/data/model/CheckoutRequest.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.data.model;

import java.util.List;

public class CheckoutRequest {
    public String address;
    public String phone;
    public List<String> cartItemIds;
    // [MỚI] Mã voucher (nullable)
    public String voucherCode;

    // No-arg constructor for UI usage / JSON deserialization
    public CheckoutRequest() {
    }

    public CheckoutRequest(String address, String phone, List<String> cartItemIds) {
        this.address = address;
        this.phone = phone;
        this.cartItemIds = cartItemIds;
    }
}
