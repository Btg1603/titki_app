package com.ptithcm.tiki_app.ui.search;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import com.ptithcm.tiki_app.R;
import com.ptithcm.tiki_app.data.model.SearchResponse;
import com.ptithcm.tiki_app.data.network.ApiClient;
import com.ptithcm.tiki_app.databinding.FragmentSearchBinding;
import com.ptithcm.tiki_app.ui.adapters.ProductAdapter;
import com.ptithcm.tiki_app.ui.product.ProductDetailActivity;
import com.ptithcm.tiki_app.utils.Logger;
import com.ptithcm.tiki_app.utils.NetworkUtil;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Search Fragment - Search for products
 */
public class SearchFragment extends Fragment {
    private FragmentSearchBinding binding;
    private ProductAdapter adapter;
    private static final String TAG = "SearchFragment";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Logger.d(TAG, "SearchFragment created");

        adapter = new ProductAdapter(product -> {
            Logger.d(TAG, "Product clicked: " + product.name);
            Intent intent = new Intent(getContext(), ProductDetailActivity.class);
            intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT_SLUG, product.slug);
            intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT_NAME, product.name);
            startActivity(intent);
        });

        binding.rvSearchResults.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvSearchResults.setAdapter(adapter);

        binding.btnSearch.setOnClickListener(v -> performSearch());

        binding.etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    private void performSearch() {
        String query = binding.etSearch.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(getContext(), getString(R.string.error_empty_field), Toast.LENGTH_SHORT).show();
            return;
        }

        if (!NetworkUtil.isConnected(getContext())) {
            Toast.makeText(getContext(), getString(R.string.error_network_not_connected), 
                Toast.LENGTH_SHORT).show();
            Logger.w(TAG, "Network not available");
            return;
        }

        // Hide keyboard
        InputMethodManager imm = (InputMethodManager)
            requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && binding.etSearch.getWindowToken() != null) {
            imm.hideSoftInputFromWindow(binding.etSearch.getWindowToken(), 0);
        }

        setLoading(true);
        Logger.d(TAG, "Searching for: " + query);

        ApiClient.getService().search(query, 1, null, null, null, null)
            .enqueue(new Callback<SearchResponse>() {
                @Override
                public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                    setLoading(false);
                    if (response.isSuccessful() && response.body() != null) {
                        SearchResponse result = response.body();
                        if (result.items == null || result.items.isEmpty()) {
                            Logger.d(TAG, "No products found for: " + query);
                            adapter.submitList(null);
                            Toast.makeText(getContext(), "Không tìm thấy sản phẩm nào cho \"" + query + "\"", 
                                Toast.LENGTH_SHORT).show();
                        } else {
                            Logger.d(TAG, "Found " + result.items.size() + " products");
                            adapter.submitList(result.items);
                        }
                    } else {
                        Logger.w(TAG, "Search failed: " + response.code());
                        Toast.makeText(getContext(), "Lỗi tìm kiếm", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<SearchResponse> call, Throwable t) {
                    setLoading(false);
                    Logger.e(TAG, "Search network error", t);
                    Toast.makeText(getContext(), getString(R.string.error_connection_failed), 
                        Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
