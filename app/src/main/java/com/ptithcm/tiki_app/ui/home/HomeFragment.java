package com.ptithcm.tiki_app.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.widget.TextView;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import com.ptithcm.tiki_app.R;
import com.ptithcm.tiki_app.databinding.FragmentHomeBinding;
import com.ptithcm.tiki_app.ui.adapters.ProductAdapter;
import com.ptithcm.tiki_app.ui.product.ProductDetailActivity;
import com.ptithcm.tiki_app.utils.Logger;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Home Fragment - Displays featured products and categories
 */
public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private ProductAdapter adapter;
    private static final String TAG = "HomeFragment";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    // Perform search inline and show results in the home products RecyclerView
    private void performInlineSearch(String query) {
        Logger.d(TAG, "Inline search: " + query);
        // Hide keyboard is handled by dialog dismissal
        // Show loading
        binding.progressBar.setVisibility(View.VISIBLE);

        com.ptithcm.tiki_app.data.network.ApiClient.getService()
            .search(query, 1, null, null, null, null)
            .enqueue(new Callback<com.ptithcm.tiki_app.data.model.SearchResponse>() {
                @Override
                public void onResponse(Call<com.ptithcm.tiki_app.data.model.SearchResponse> call, Response<com.ptithcm.tiki_app.data.model.SearchResponse> response) {
                    binding.progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null) {
                        com.ptithcm.tiki_app.data.model.SearchResponse result = response.body();
                        if (result.items == null || result.items.isEmpty()) {
                            adapter.submitList(null);
                            android.widget.Toast.makeText(getContext(), "Không tìm thấy sản phẩm nào cho \"" + query + "\"", android.widget.Toast.LENGTH_SHORT).show();
                        } else {
                            adapter.submitList(result.items);
                            // scroll to top
                            binding.rvProducts.scrollToPosition(0);
                        }
                    } else {
                        android.widget.Toast.makeText(getContext(), "Lỗi tìm kiếm", android.widget.Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<com.ptithcm.tiki_app.data.model.SearchResponse> call, Throwable t) {
                    binding.progressBar.setVisibility(View.GONE);
                    android.widget.Toast.makeText(getContext(), getString(R.string.error_connection_failed), android.widget.Toast.LENGTH_SHORT).show();
                }
            });
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Logger.d(TAG, "HomeFragment created");
        
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        // Setup adapter
        adapter = new ProductAdapter(product -> {
            Logger.d(TAG, "Product clicked: " + product.name);
            Intent intent = new Intent(getContext(), ProductDetailActivity.class);
            intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT_SLUG, product.slug);
            intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT_NAME, product.name);
            startActivity(intent);
        });

        binding.rvProducts.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvProducts.setAdapter(adapter);

        // Setup click listeners
        setupClickListeners();

        // Setup observers
        setupObservers();

        // Load data
        Logger.d(TAG, "Loading home data...");
        viewModel.loadHomeData();
    }

    private void setupClickListeners() {
        // Search input on top - perform search when user presses search on keyboard
        binding.etSearchTop.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                String q = binding.etSearchTop.getText() != null ? binding.etSearchTop.getText().toString().trim() : "";
                if (q.isEmpty()) {
                    android.widget.Toast.makeText(getContext(), getString(R.string.error_empty_field), android.widget.Toast.LENGTH_SHORT).show();
                    return true;
                }
                performInlineSearch(q);
                return true;
            }
            return false;
        });

        // Cart button click
        binding.btnCart.setOnClickListener(v -> {
            Logger.d(TAG, "Cart clicked");
            Navigation.findNavController(v).navigate(R.id.nav_cart);
        });

        // Load more button
        binding.btnLoadMore.setOnClickListener(v -> {
            Logger.d(TAG, "Load more clicked");
            viewModel.loadMore();
            binding.btnLoadMore.setVisibility(View.GONE);
        });

        // Swipe refresh
        binding.swipeRefresh.setOnRefreshListener(() -> {
            Logger.d(TAG, "Refresh triggered");
            viewModel.loadHomeData();
            binding.swipeRefresh.setRefreshing(false);
        });
    }

    private void setupObservers() {
        // Observe products
        viewModel.getProducts().observe(getViewLifecycleOwner(), products -> {
            if (products != null) {
                Logger.d(TAG, "Products updated: " + products.size());
                adapter.submitList(products);
                if (!products.isEmpty()) {
                    binding.btnLoadMore.setVisibility(View.VISIBLE);
                } else {
                    binding.btnLoadMore.setVisibility(View.GONE);
                }
            }
        });

        // Observe loading state
        viewModel.isLoading().observe(getViewLifecycleOwner(), loading -> {
            if (loading) {
                binding.progressBar.setVisibility(View.VISIBLE);
                Logger.d(TAG, "Loading started");
            } else {
                binding.progressBar.setVisibility(View.GONE);
                Logger.d(TAG, "Loading finished");
            }
        });

        // Observe errors
        viewModel.getError().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) {
                Logger.w(TAG, "Error: " + msg);
                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });

        // Observe categories
        viewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            if (categories != null) {
                Logger.d(TAG, "Categories loaded: " + categories.size());
                bindCategories(categories);
            }
        });

    }

    private void bindCategories(java.util.List<com.ptithcm.tiki_app.data.model.Category> categories) {
        binding.llCategories.removeAllViews();
        for (com.ptithcm.tiki_app.data.model.Category category : categories) {
            View itemView = LayoutInflater.from(getContext())
                .inflate(R.layout.item_category, binding.llCategories, false);
            TextView tvName = itemView.findViewById(R.id.tv_category_name);
            if (tvName != null) {
                tvName.setText(category.name);
            }
            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(getContext(), com.ptithcm.tiki_app.ui.category.CategoryActivity.class);
                intent.putExtra(com.ptithcm.tiki_app.ui.category.CategoryActivity.EXTRA_SLUG, category.slug);
                intent.putExtra(com.ptithcm.tiki_app.ui.category.CategoryActivity.EXTRA_NAME, category.name);
                startActivity(intent);
            });
            binding.llCategories.addView(itemView);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

