package com.ptithcm.tiki_app.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.ptithcm.tiki_app.data.model.Category;
import com.ptithcm.tiki_app.data.model.Product;
import com.ptithcm.tiki_app.data.model.ProductListResponse;
import com.ptithcm.tiki_app.data.repository.TikiRepository;
import com.ptithcm.tiki_app.data.repository.TikiRepository.RepositoryCallback;
import com.ptithcm.tiki_app.utils.Logger;
import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel for Home screen - manages product and category data
 */
public class HomeViewModel extends ViewModel {
    private static final String TAG = "HomeViewModel";
    private static final int PAGE_SIZE = 20;

    private final MutableLiveData<List<Product>> products = new MutableLiveData<>();
    private final MutableLiveData<List<Category>> categories = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    private int currentPage = 1;
    private final List<Product> allProducts = new ArrayList<>();
    private final TikiRepository repository = TikiRepository.getInstance();

    public LiveData<List<Product>> getProducts() {
        return products;
    }

    public LiveData<List<Category>> getCategories() {
        return categories;
    }

    public LiveData<Boolean> isLoading() {
        return loading;
    }

    public LiveData<String> getError() {
        return error;
    }

    /**
     * Load initial home data (categories + bestseller products)
     */
    public void loadHomeData() {
        Logger.d(TAG, "Loading home data");
        currentPage = 1;
        allProducts.clear();
        loading.setValue(true);

        // Load categories
        repository.getCategories(new RepositoryCallback<List<Category>>() {
            @Override
            public void onSuccess(List<Category> data) {
                Logger.d(TAG, "Categories loaded: " + data.size());
                categories.setValue(data);
            }

            @Override
            public void onError(String message) {
                Logger.w(TAG, "Failed to load categories: " + message);
                error.setValue(message);
            }
        });

        // Load bestseller products
        fetchProducts(1);
    }

    /**
     * Load more products (pagination)
     */
    public void loadMore() {
        Logger.d(TAG, "Loading more products");
        fetchProducts(currentPage + 1);
    }

    /**
     * Fetch products from API
     */
    private void fetchProducts(int page) {
        Logger.d(TAG, "Fetching products page: " + page);
        
        repository.getProducts(page, PAGE_SIZE, null, null, "bestseller", new RepositoryCallback<ProductListResponse>() {
            @Override
            public void onSuccess(ProductListResponse result) {
                loading.setValue(false);
                if (result.items != null && !result.items.isEmpty()) {
                    allProducts.addAll(result.items);
                    Logger.d(TAG, "Products added: " + result.items.size() + 
                        ", Total: " + allProducts.size());
                    products.setValue(new ArrayList<>(allProducts));
                    currentPage = page;
                } else {
                    Logger.w(TAG, "Empty product list received");
                    error.setValue("Không có sản phẩm");
                }
            }

            @Override
            public void onError(String message) {
                loading.setValue(false);
                Logger.e(TAG, "Error loading products: " + message);
                error.setValue(message);
            }
        });
    }
}

