package com.ptithcm.tiki_app.data.model;

public class Voucher {
    public String id;
    public String code;
    public String type;           // "percent" hoặc "fixed"
    public int value;             // phần trăm hoặc số tiền giảm
    public int minOrder;          // đơn tối thiểu để áp dụng
    public String expiresAt;      // ISO date string

    /** Hiển thị mô tả ngắn gọn cho user */
    public String getDescription() {
        if ("percent".equals(type)) {
            return "Giảm " + value + "%  |  Đơn từ " + minOrder / 1000 + "k₫  |  Mã: " + code;
        } else {
            return "Giảm " + value / 1000 + "k₫  |  Đơn từ " + minOrder / 1000 + "k₫  |  Mã: " + code;
        }
    }
}

