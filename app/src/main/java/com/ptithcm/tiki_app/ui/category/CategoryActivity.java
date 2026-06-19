package com.ptithcm.tiki_app.ui.category;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import com.ptithcm.tiki_app.R;
import com.ptithcm.tiki_app.data.model.CategoryDetail;
import com.ptithcm.tiki_app.data.model.Product;
import com.ptithcm.tiki_app.data.network.ApiClient;
import com.ptithcm.tiki_app.databinding.ActivityCategoryBinding;
import com.ptithcm.tiki_app.ui.adapters.ProductAdapter;
import com.ptithcm.tiki_app.ui.product.ProductDetailActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Màn hình Danh mục sản phẩm
 * - Hiển thị lưới sản phẩm theo danh mục (slug)
 * - Tên danh mục hiển thị trên toolbar
 * - Nhấn vào sản phẩm → chuyển sang ProductDetailActivity
 *
 * Cách dùng: gọi từ HomeFragment (khi nhấn vào danh mục)
 *   Intent intent = new Intent(context, CategoryActivity.class);
 *   intent.putExtra(CategoryActivity.EXTRA_SLUG, category.slug);
 *   intent.putExtra(CategoryActivity.EXTRA_NAME, category.name);
 *   startActivity(intent);
 */
public class CategoryActivity extends AppCompatActivity {

    public static final String EXTRA_SLUG = "category_slug";
    public static final String EXTRA_NAME = "category_name";
    private static final int PAGE = 1;
    private static final int LIMIT = 20;

    private ActivityCategoryBinding binding;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String slug = getIntent().getStringExtra(EXTRA_SLUG);
        String name = getIntent().getStringExtra(EXTRA_NAME);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(name != null ? name : "Danh mục");
        }

        adapter = new ProductAdapter(product -> {
            Intent intent = new Intent(this, ProductDetailActivity.class);
            intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT_SLUG, product.slug);
            intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT_NAME, product.name);
            startActivity(intent);
        });

        binding.rvProducts.setLayoutManager(new GridLayoutManager(this, 2));
        binding.rvProducts.setAdapter(adapter);

        if (slug != null) {
            loadCategory(slug);
        } else {
            Toast.makeText(this, "Danh mục không hợp lệ", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadCategory(String slug) {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvEmpty.setVisibility(View.GONE);

        ApiClient.getService().getCategoryBySlug(slug, PAGE, LIMIT)
            .enqueue(new Callback<CategoryDetail>() {
                @Override
                public void onResponse(Call<CategoryDetail> call, Response<CategoryDetail> response) {
                    binding.progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null) {
                        CategoryDetail detail = response.body();
                        if (detail.products == null || detail.products.isEmpty()) {
                            binding.tvEmpty.setVisibility(View.VISIBLE);
                        } else {
                            adapter.submitList(detail.products);
                        }
                    } else {
                        Toast.makeText(CategoryActivity.this,
                            "Không tải được danh mục", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<CategoryDetail> call, Throwable t) {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(CategoryActivity.this,
                        "Lỗi kết nối", Toast.LENGTH_SHORT).show();
                }
            });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { onBackPressed(); return true; }
        return super.onOptionsItemSelected(item);
    }
}

