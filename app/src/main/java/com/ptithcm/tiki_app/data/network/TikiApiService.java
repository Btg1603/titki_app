// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/data/network/TikiApiService.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.data.network;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;
import com.ptithcm.tiki_app.data.model.*;

/**
 * TikiApiService - PHIÊN BẢN CẬP NHẬT
 *
 * ĐÃ THÊM SO VỚI BẢN CŨ:
 * - cancelOrder()          → POST /api/orders/{id}/cancel
 * - getOrderDetail()       → GET  /api/orders/{id}  (đã có, giữ nguyên)
 * - getVouchers()          → GET  /api/vouchers
 * - applyVoucher()         → dùng trong CheckoutRequest với field voucherCode
 *
 * HƯỚNG DẪN: Thay thế toàn bộ file
 *   app/src/main/java/com/ptithcm/tiki_app/data/network/TikiApiService.java
 */
public interface TikiApiService {

    // ── AUTH ──────────────────────────────────────────
    @POST("/api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest body);

    @POST("/api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest body);

    @GET("/api/auth/me")
    Call<User> getMe();

    // Backwards-compatible alias used by existing repository code
    @GET("/api/user/profile")
    Call<User> getProfile();

    // ── PRODUCTS ──────────────────────────────────────
    @GET("/api/products")
    Call<ProductListResponse> getProducts(
        @Query("page") int page,
        @Query("limit") int limit,
        @Query("category") String category,
        @Query("q") String q,
        @Query("sort") String sort
    );

    @GET("/api/products/slug/{slug}")
    Call<Product> getProductBySlug(@Path("slug") String slug);

    // ── CATEGORIES ────────────────────────────────────
    @GET("/api/categories")
    Call<List<Category>> getCategories();

    @GET("/api/categories/{slug}")
    Call<CategoryDetail> getCategoryBySlug(
        @Path("slug") String slug,
        @Query("page") int page,
        @Query("limit") int limit
    );

    // ── SEARCH ────────────────────────────────────────
    @GET("/api/search")
    Call<SearchResponse> search(
        @Query("q") String q,
        @Query("page") int page,
        @Query("minPrice") Integer minPrice,
        @Query("maxPrice") Integer maxPrice,
        @Query("category") String category,
        @Query("sort") String sort
    );

    // ── CART (cần Bearer token) ────────────────────────
    @GET("/api/cart")
    Call<CartResponse> getCart();

    @POST("/api/cart")
    Call<CartItem> addToCart(@Body AddToCartRequest body);

    @PATCH("/api/cart/{id}")
    Call<CartItem> updateCartItem(@Path("id") String id, @Body UpdateCartRequest body);

    @DELETE("/api/cart/{id}")
    Call<Void> removeCartItem(@Path("id") String id);

    @POST("/api/cart/clear/all")
    Call<Void> clearCart();

    // ── ORDERS ────────────────────────────────────────
    @GET("/api/orders")
    Call<List<Order>> getOrders();

    @POST("/api/orders/checkout")
    Call<Order> checkout(@Body CheckoutRequest body);

    @GET("/api/orders/{id}")
    Call<Order> getOrderDetail(@Path("id") String id);

    // Backwards-compatible alias
    @GET("/api/orders/{id}")
    Call<Order> getOrder(@Path("id") String id);

    /** [MỚI] Khách hủy đơn — chỉ được khi status là pending hoặc confirmed */
    @POST("/api/orders/{id}/cancel")
    Call<Order> cancelOrder(@Path("id") String id);

    // ── USER ──────────────────────────────────────────
    @PATCH("/api/user/profile")
    Call<User> updateProfile(@Body UpdateProfileRequest body);

    @POST("/api/user/change-password")
    Call<Void> changePassword(@Body ChangePasswordRequest body);

    // ── VOUCHERS ──────────────────────────────────────
    /** [MỚI] Lấy danh sách voucher hiện hành (dùng để hiển thị cho user chọn khi checkout) */
    @GET("/api/vouchers")
    Call<List<Voucher>> getVouchers();
}
