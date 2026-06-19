// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/data/model/Order.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.data.model;

import java.util.List;

public class Order {
    public String id;
    public String userId;
    public String branchId;
    public String status;
    public int total;
    public String address;
    public String phone;
    public String createdAt;
    public List<OrderItem> items;

    public static class OrderItem {
        public com.ptithcm.tiki_app.data.model.Product product;
        public int quantity;
        public int price;
    }
}
