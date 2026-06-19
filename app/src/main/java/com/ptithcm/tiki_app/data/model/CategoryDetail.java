// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/data/model/CategoryDetail.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.data.model;

import java.util.List;

public class CategoryDetail {
    public Category category;
    public List<Product> products;
    public ProductListResponse.Pagination pagination;
}
