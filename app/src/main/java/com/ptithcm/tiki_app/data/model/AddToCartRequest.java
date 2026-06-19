// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/data/model/AddToCartRequest.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.data.model;

public class AddToCartRequest {
    public String productId;
    public int quantity;

    public AddToCartRequest(String productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
}
