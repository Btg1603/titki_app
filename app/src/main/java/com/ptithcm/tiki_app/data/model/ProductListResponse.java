// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/data/model/ProductListResponse.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.data.model;

import java.util.List;

public class ProductListResponse {
    public List<Product> items;
    public Pagination pagination;

    public static class Pagination {
        public int page;
        public int limit;
        public int total;
        public int totalPages;
    }
}
