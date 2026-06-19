// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/data/repository/TikiRepository.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.data.repository;

import com.ptithcm.tiki_app.data.model.*;
import com.ptithcm.tiki_app.data.network.ApiClient;
import com.ptithcm.tiki_app.data.network.TikiApiService;
import com.ptithcm.tiki_app.utils.Logger;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.List;

/**
 * Central repository for all API calls.
 * Handles product, category, auth, cart, and order operations.
 */
public class TikiRepository {
    private static final String TAG = "TikiRepository";
    private static TikiRepository instance;
    private final TikiApiService apiService;

    private TikiRepository() {
        this.apiService = ApiClient.getService();
    }

    public static synchronized TikiRepository getInstance() {
        if (instance == null) {
            instance = new TikiRepository();
        }
        return instance;
    }

    // ── PRODUCTS ────────────────────────────────────

    /**
     * Get products with pagination and filters
     */
    public void getProducts(int page, int limit, String category, String query, String sort,
                           RepositoryCallback<ProductListResponse> callback) {
        Logger.d(TAG, "Fetching products: page=" + page + ", limit=" + limit);
        apiService.getProducts(page, limit, category, query, sort)
            .enqueue(new Callback<ProductListResponse>() {
                @Override
                public void onResponse(Call<ProductListResponse> call, Response<ProductListResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Products fetched successfully: " + response.body().items.size());
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Failed to fetch products: " + response.code());
                        callback.onError("Không thể tải sản phẩm: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<ProductListResponse> call, Throwable t) {
                    Logger.e(TAG, "Error fetching products", t);
                    callback.onError("Lỗi kết nối: " + (t.getMessage() != null ? t.getMessage() : t.toString()));
                }
            });
    }

    /**
     * Get product details by slug
     */
    public void getProductBySlug(String slug, RepositoryCallback<Product> callback) {
        Logger.d(TAG, "Fetching product by slug: " + slug);
        apiService.getProductBySlug(slug)
            .enqueue(new Callback<Product>() {
                @Override
                public void onResponse(Call<Product> call, Response<Product> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Product fetched: " + response.body().name);
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Failed to fetch product: " + response.code());
                        callback.onError("Không thể tải sản phẩm: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<Product> call, Throwable t) {
                    Logger.e(TAG, "Error fetching product", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    // ── CATEGORIES ──────────────────────────────────

    /**
     * Get all categories
     */
    public void getCategories(RepositoryCallback<List<Category>> callback) {
        Logger.d(TAG, "Fetching categories");
        apiService.getCategories()
            .enqueue(new Callback<List<Category>>() {
                @Override
                public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Categories fetched: " + response.body().size());
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Failed to fetch categories: " + response.code());
                        callback.onError("Không thể tải danh mục: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<List<Category>> call, Throwable t) {
                    Logger.e(TAG, "Error fetching categories", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    /**
     * Get products in a specific category
     */
    public void getCategoryBySlug(String slug, int page, int limit, RepositoryCallback<CategoryDetail> callback) {
        Logger.d(TAG, "Fetching category: " + slug);
        apiService.getCategoryBySlug(slug, page, limit)
            .enqueue(new Callback<CategoryDetail>() {
                @Override
                public void onResponse(Call<CategoryDetail> call, Response<CategoryDetail> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Category fetched: " + response.body());
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Failed to fetch category: " + response.code());
                        callback.onError("Không thể tải danh mục: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<CategoryDetail> call, Throwable t) {
                    Logger.e(TAG, "Error fetching category", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    // ── AUTH ────────────────────────────────────────

    /**
     * Login with email and password
     */
    public void login(String email, String password, RepositoryCallback<AuthResponse> callback) {
        Logger.d(TAG, "Attempting login for: " + email);
        apiService.login(new LoginRequest(email, password))
            .enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Login successful for: " + email);
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Login failed: " + response.code());
                        callback.onError("Email hoặc mật khẩu không đúng");
                    }
                }

                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {
                    Logger.e(TAG, "Login error", t);
                    callback.onError("Lỗi kết nối: " + (t.getMessage() != null ? t.getMessage() : t.toString()));
                }
            });
    }

    /**
     * Register new user
     */
    public void register(String email, String password, String name, RepositoryCallback<AuthResponse> callback) {
        Logger.d(TAG, "Attempting register for: " + email);
        apiService.register(new RegisterRequest(email, password, name))
            .enqueue(new Callback<AuthResponse>() {
                @Override
                public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Register successful for: " + email);
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Register failed: " + response.code());
                        callback.onError("Đăng ký thất bại: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<AuthResponse> call, Throwable t) {
                    Logger.e(TAG, "Register error", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    /**
     * Get current user profile
     */
    public void getProfile(RepositoryCallback<User> callback) {
        Logger.d(TAG, "Fetching user profile");
        apiService.getProfile()
            .enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Profile fetched: " + response.body().email);
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Failed to fetch profile: " + response.code());
                        callback.onError("Không thể tải hồ sơ: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    Logger.e(TAG, "Error fetching profile", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    // ── CART ────────────────────────────────────────

    /**
     * Get cart contents
     */
    public void getCart(RepositoryCallback<CartResponse> callback) {
        Logger.d(TAG, "Fetching cart");
        apiService.getCart()
            .enqueue(new Callback<CartResponse>() {
                @Override
                public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Cart fetched: " + response.body().items.size() + " items");
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Failed to fetch cart: " + response.code());
                        callback.onError("Không thể tải giỏ hàng: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<CartResponse> call, Throwable t) {
                    Logger.e(TAG, "Error fetching cart", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    /**
     * Add product to cart
     */
    public void addToCart(String productId, int quantity, RepositoryCallback<CartItem> callback) {
        Logger.d(TAG, "Adding to cart: " + productId + " qty: " + quantity);
        apiService.addToCart(new AddToCartRequest(productId, quantity))
            .enqueue(new Callback<CartItem>() {
                @Override
                public void onResponse(Call<CartItem> call, Response<CartItem> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Added to cart successfully");
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Failed to add to cart: " + response.code());
                        callback.onError("Không thể thêm vào giỏ: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<CartItem> call, Throwable t) {
                    Logger.e(TAG, "Error adding to cart", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    /**
     * Update cart item quantity
     */
    public void updateCartItem(String cartItemId, int quantity, RepositoryCallback<CartItem> callback) {
        Logger.d(TAG, "Updating cart item: " + cartItemId + " qty: " + quantity);
        apiService.updateCartItem(cartItemId, new UpdateCartRequest(quantity))
            .enqueue(new Callback<CartItem>() {
                @Override
                public void onResponse(Call<CartItem> call, Response<CartItem> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Cart item updated successfully");
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Failed to update cart item: " + response.code());
                        callback.onError("Không thể cập nhật: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<CartItem> call, Throwable t) {
                    Logger.e(TAG, "Error updating cart item", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    /**
     * Remove item from cart
     */
    public void removeCartItem(String cartItemId, RepositoryCallback<Void> callback) {
        Logger.d(TAG, "Removing cart item: " + cartItemId);
        apiService.removeCartItem(cartItemId)
            .enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Logger.d(TAG, "Cart item removed successfully");
                        callback.onSuccess(null);
                    } else {
                        Logger.w(TAG, "Failed to remove cart item: " + response.code());
                        callback.onError("Không thể xóa: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Logger.e(TAG, "Error removing cart item", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    /**
     * Clear all items from cart
     */
    public void clearCart(RepositoryCallback<Void> callback) {
        Logger.d(TAG, "Clearing cart");
        apiService.clearCart()
            .enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Logger.d(TAG, "Cart cleared successfully");
                        callback.onSuccess(null);
                    } else {
                        Logger.w(TAG, "Failed to clear cart: " + response.code());
                        callback.onError("Không thể xóa giỏ: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Logger.e(TAG, "Error clearing cart", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    // ── ORDERS ──────────────────────────────────────

    /**
     * Get all orders for current user
     */
    public void getOrders(RepositoryCallback<List<Order>> callback) {
        Logger.d(TAG, "Fetching orders");
        apiService.getOrders()
            .enqueue(new Callback<List<Order>>() {
                @Override
                public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Orders fetched: " + response.body().size());
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Failed to fetch orders: " + response.code());
                        callback.onError("Không thể tải đơn hàng: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<List<Order>> call, Throwable t) {
                    Logger.e(TAG, "Error fetching orders", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    /**
     * Checkout and create new order
     */
    public void checkout(String address, String phone, List<String> cartItemIds, RepositoryCallback<Order> callback) {
        Logger.d(TAG, "Processing checkout");
        apiService.checkout(new CheckoutRequest(address, phone, cartItemIds))
            .enqueue(new Callback<Order>() {
                @Override
                public void onResponse(Call<Order> call, Response<Order> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Checkout successful: " + response.body().id);
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Checkout failed: " + response.code());
                        callback.onError("Đặt hàng thất bại: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<Order> call, Throwable t) {
                    Logger.e(TAG, "Error during checkout", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    /**
     * Get order details
     */
    public void getOrder(String orderId, RepositoryCallback<Order> callback) {
        Logger.d(TAG, "Fetching order: " + orderId);
        apiService.getOrder(orderId)
            .enqueue(new Callback<Order>() {
                @Override
                public void onResponse(Call<Order> call, Response<Order> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Order fetched: " + response.body().id);
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Failed to fetch order: " + response.code());
                        callback.onError("Không thể tải đơn hàng: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<Order> call, Throwable t) {
                    Logger.e(TAG, "Error fetching order", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    /**
     * Cancel an order
     */
    public void cancelOrder(String orderId, RepositoryCallback<Order> callback) {
        Logger.d(TAG, "Cancelling order: " + orderId);
        apiService.cancelOrder(orderId)
            .enqueue(new Callback<Order>() {
                @Override
                public void onResponse(Call<Order> call, Response<Order> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Order cancelled: " + response.body().id);
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Failed to cancel order: " + response.code());
                        callback.onError("Không thể hủy đơn: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<Order> call, Throwable t) {
                    Logger.e(TAG, "Error cancelling order", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    // ── CALLBACK INTERFACE ──────────────────────────

    // ── VOUCHERS ──────────────────────────────────

    /**
     * Get list of currently available vouchers
     */
    public void getVouchers(RepositoryCallback<List<Voucher>> callback) {
        Logger.d(TAG, "Fetching vouchers");
        apiService.getVouchers()
            .enqueue(new Callback<List<Voucher>>() {
                @Override
                public void onResponse(Call<List<Voucher>> call, Response<List<Voucher>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Vouchers fetched: " + response.body().size());
                        callback.onSuccess(response.body());
                    } else {
                        Logger.w(TAG, "Failed to fetch vouchers: " + response.code());
                        callback.onError("Không thể tải voucher: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<List<Voucher>> call, Throwable t) {
                    Logger.e(TAG, "Error fetching vouchers", t);
                    callback.onError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }

    /**
     * Generic callback for repository operations
     */
    public interface RepositoryCallback<T> {
        void onSuccess(T data);
        void onError(String message);
    }
}

