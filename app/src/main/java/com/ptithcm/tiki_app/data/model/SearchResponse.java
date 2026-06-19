// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/data/model/SearchResponse.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.data.model;

import java.util.List;

public class SearchResponse {
    // Server may return either 'products' or 'items' depending on endpoint/version.
    // Accept both field names for robustness.
    public List<Product> products;
    public List<Product> items;
    public ProductListResponse.Pagination pagination;
}
