package com.ptithcm.tiki_app.ui.product;

import android.graphics.Paint;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.ptithcm.tiki_app.R;
import com.ptithcm.tiki_app.data.model.AddToCartRequest;
import com.ptithcm.tiki_app.data.model.CartItem;
import com.ptithcm.tiki_app.data.model.Product;
import com.ptithcm.tiki_app.data.network.ApiClient;
import com.ptithcm.tiki_app.databinding.ActivityProductDetailBinding;
import com.ptithcm.tiki_app.utils.AuthPrefs;
import com.ptithcm.tiki_app.utils.Logger;
import com.ptithcm.tiki_app.utils.NetworkUtil;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Product Detail Activity - Shows detailed information about a product
 */
public class ProductDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT_SLUG = "product_slug";
    public static final String EXTRA_PRODUCT_NAME = "product_name";
    private static final String TAG = "ProductDetailActivity";

    private ActivityProductDetailBinding binding;
    private AuthPrefs authPrefs;
    private Product currentProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authPrefs = new AuthPrefs(this);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            String name = getIntent().getStringExtra(EXTRA_PRODUCT_NAME);
            getSupportActionBar().setTitle(name != null ? name : getString(R.string.screen_product_detail));
        }

        String slug = getIntent().getStringExtra(EXTRA_PRODUCT_SLUG);
        if (slug != null) {
            loadProduct(slug);
        } else {
            Logger.w(TAG, "Product slug not provided");
            Toast.makeText(this, "Không tìm thấy sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
        }

        binding.btnAddToCart.setOnClickListener(v -> addToCart());
    }

    private void loadProduct(String slug) {
        if (!NetworkUtil.isConnected(this)) {
            Toast.makeText(this, R.string.error_network_not_connected, Toast.LENGTH_SHORT).show();
            Logger.w(TAG, "Network not available");
            return;
        }

        setLoading(true);
        ApiClient.getService().getProductBySlug(slug)
            .enqueue(new Callback<Product>() {
                @Override
                public void onResponse(Call<Product> call, Response<Product> response) {
                    setLoading(false);
                    if (response.isSuccessful() && response.body() != null) {
                        currentProduct = response.body();
                        Logger.d(TAG, "Product loaded: " + currentProduct.name);
                        bindProduct(currentProduct);
                    } else {
                        Logger.w(TAG, "Failed to load product: " + response.code());
                        Toast.makeText(ProductDetailActivity.this,
                            "Không tải được sản phẩm", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Product> call, Throwable t) {
                    setLoading(false);
                    Logger.e(TAG, "Network error loading product", t);
                    Toast.makeText(ProductDetailActivity.this,
                        getString(R.string.error_connection_failed), Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void bindProduct(Product product) {
        binding.contentLayout.setVisibility(View.VISIBLE);

        Glide.with(this)
            .load(product.image)
            .placeholder(R.drawable.ic_placeholder)
            .into(binding.ivProductImage);

        binding.tvProductName.setText(product.name);

        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        binding.tvPrice.setText(fmt.format(product.price) + "₫");

        if (product.listPrice != null && product.listPrice > product.price) {
            binding.tvListPrice.setVisibility(View.VISIBLE);
            binding.tvListPrice.setText(fmt.format(product.listPrice) + "₫");
            binding.tvListPrice.setPaintFlags(binding.tvListPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

            int discount = (int) (((product.listPrice - product.price) * 100.0) / product.listPrice);
            binding.tvDiscount.setVisibility(View.VISIBLE);
            binding.tvDiscount.setText("-" + discount + "%");
        } else {
            binding.tvListPrice.setVisibility(View.GONE);
            binding.tvDiscount.setVisibility(View.GONE);
        }

        binding.tvRating.setText(String.format("⭐ %.1f (%d đánh giá)", product.rating, product.reviewCount));
        binding.tvSold.setText("Đã bán: " + product.sold);

        if (product.description != null && !product.description.isEmpty()) {
            binding.tvDescription.setText(product.description);
        } else {
            binding.tvDescription.setText("Chưa có mô tả sản phẩm.");
        }

        if (product.brand != null) {
            binding.tvBrand.setVisibility(View.VISIBLE);
            binding.tvBrand.setText("Thương hiệu: " + product.brand);
        }
    }

    private void addToCart() {
        if (currentProduct == null) return;

        if (!authPrefs.isLoggedIn()) {
            Toast.makeText(this, "Vui lòng đăng nhập để thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnAddToCart.setEnabled(false);

        AddToCartRequest request = new AddToCartRequest(currentProduct.id, 1);
        ApiClient.getService().addToCart(request)
            .enqueue(new Callback<CartItem>() {
                @Override
                public void onResponse(Call<CartItem> call, Response<CartItem> response) {
                    binding.btnAddToCart.setEnabled(true);
                    if (response.isSuccessful()) {
                        Toast.makeText(ProductDetailActivity.this,
                            "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                    } else if (response.code() == 401) {
                        Toast.makeText(ProductDetailActivity.this,
                            "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(ProductDetailActivity.this,
                            "Không thể thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<CartItem> call, Throwable t) {
                    binding.btnAddToCart.setEnabled(true);
                    Toast.makeText(ProductDetailActivity.this,
                        "Lỗi kết nối", Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.contentLayout.setVisibility(loading ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
