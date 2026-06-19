package com.ptithcm.tiki_app.ui.cart;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.ptithcm.tiki_app.R;
import com.ptithcm.tiki_app.data.model.CartItem;
import com.ptithcm.tiki_app.data.model.CartResponse;
import com.ptithcm.tiki_app.data.model.CheckoutRequest;
import com.ptithcm.tiki_app.data.model.Order;
import com.ptithcm.tiki_app.data.model.UpdateCartRequest;
import com.ptithcm.tiki_app.data.network.ApiClient;
import com.ptithcm.tiki_app.databinding.FragmentCartBinding;
import com.ptithcm.tiki_app.ui.adapters.CartItemAdapter;
import com.ptithcm.tiki_app.utils.AuthPrefs;
import com.ptithcm.tiki_app.utils.Logger;
import com.ptithcm.tiki_app.utils.NetworkUtil;
import com.ptithcm.tiki_app.utils.ValidationUtil;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import android.content.Intent;
import com.ptithcm.tiki_app.ui.orders.OrdersActivity;

/**
 * Cart Fragment - Displays user's shopping cart
 */
public class CartFragment extends Fragment {
    private FragmentCartBinding binding;
    private CartItemAdapter adapter;
    private AuthPrefs authPrefs;
    private static final String TAG = "CartFragment";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authPrefs = new AuthPrefs(getContext());

        adapter = new CartItemAdapter(new CartItemAdapter.OnCartActionListener() {
            @Override
            public void onIncrease(CartItem item) {
                updateQuantity(item, item.quantity + 1);
            }
            @Override
            public void onDecrease(CartItem item) {
                if (item.quantity > 1) {
                    updateQuantity(item, item.quantity - 1);
                } else {
                    removeItem(item);
                }
            }
            @Override
            public void onRemove(CartItem item) {
                removeItem(item);
            }
        });

        binding.rvCartItems.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvCartItems.setAdapter(adapter);

        binding.btnCheckout.setOnClickListener(v -> showCheckoutDialog());

        if (authPrefs.isLoggedIn()) {
            loadCart();
        } else {
            showEmpty("Vui lòng đăng nhập để xem giỏ hàng");
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (authPrefs != null && authPrefs.isLoggedIn()) {
            loadCart();
        }
    }

    private void loadCart() {
        if (!NetworkUtil.isConnected(getContext())) {
            Toast.makeText(getContext(), getString(R.string.error_network_not_connected), Toast.LENGTH_SHORT).show();
            return;
        }

        binding.rvCartItems.setVisibility(View.GONE);
        binding.tvEmpty.setVisibility(View.GONE);
        
        ApiClient.getService().getCart()
            .enqueue(new Callback<CartResponse>() {
                @Override
                public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        CartResponse cart = response.body();
                        Logger.d(TAG, "Cart loaded: " + (cart.items != null ? cart.items.size() : 0) + " items");
                        displayCart(cart.items, cart.subtotal);
                    } else {
                        Logger.w(TAG, "Failed to load cart: " + response.code());
                        showEmpty("Không thể tải giỏ hàng");
                    }
                }
                @Override
                public void onFailure(Call<CartResponse> call, Throwable t) {
                    Logger.e(TAG, "Network error loading cart", t);
                    showEmpty("Lỗi kết nối");
                }
            });
    }

    private void displayCart(List<CartItem> items, int subtotal) {
        if (items == null || items.isEmpty()) {
            showEmpty("Giỏ hàng trống");
            return;
        }
        binding.tvEmpty.setVisibility(View.GONE);
        binding.rvCartItems.setVisibility(View.VISIBLE);
        adapter.submitList(items);

        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        binding.tvSubtotal.setText(fmt.format(subtotal) + "₫");
        Logger.d(TAG, "Cart displayed: " + items.size() + " items, subtotal: " + subtotal);
    }

    private void showEmpty(String message) {
        adapter.submitList(null);
        binding.rvCartItems.setVisibility(View.GONE);
        binding.tvEmpty.setVisibility(View.VISIBLE);
        binding.tvEmpty.setText(message);
        binding.tvSubtotal.setText("0₫");
    }


    private void updateQuantity(CartItem item, int newQuantity) {
        if (!NetworkUtil.isConnected(getContext())) {
            Toast.makeText(getContext(), getString(R.string.error_network_not_connected), Toast.LENGTH_SHORT).show();
            return;
        }

        UpdateCartRequest request = new UpdateCartRequest();
        request.quantity = newQuantity;
        
        ApiClient.getService().updateCartItem(item.id, request)
            .enqueue(new Callback<CartItem>() {
                @Override
                public void onResponse(Call<CartItem> call, Response<CartItem> response) {
                    if (response.isSuccessful()) {
                        Logger.d(TAG, "Cart item updated: " + item.id);
                        loadCart();
                    } else {
                        Toast.makeText(getContext(), "Không thể cập nhật", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<CartItem> call, Throwable t) {
                    Logger.e(TAG, "Error updating cart item", t);
                    Toast.makeText(getContext(), getString(R.string.error_connection_failed), Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void removeItem(CartItem item) {
        if (!NetworkUtil.isConnected(getContext())) {
            Toast.makeText(getContext(), getString(R.string.error_network_not_connected), Toast.LENGTH_SHORT).show();
            return;
        }

        ApiClient.getService().removeCartItem(item.id)
            .enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Logger.d(TAG, "Item removed from cart: " + item.id);
                        Toast.makeText(getContext(), getString(R.string.success_remove_from_cart), Toast.LENGTH_SHORT).show();
                        loadCart();
                    } else {
                        Toast.makeText(getContext(), "Không thể xóa", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Logger.e(TAG, "Error removing cart item", t);
                    Toast.makeText(getContext(), getString(R.string.error_connection_failed), Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void showCheckoutDialog() {
        View dialogView = LayoutInflater.from(getContext())
            .inflate(R.layout.dialog_checkout, null);

        new AlertDialog.Builder(requireContext())
            .setTitle("Thông tin giao hàng")
            .setView(dialogView)
            .setPositiveButton("Đặt hàng", (dialog, which) -> {
                android.widget.EditText etAddress = dialogView.findViewById(R.id.et_address);
                android.widget.EditText etPhone = dialogView.findViewById(R.id.et_phone);
                android.widget.EditText etVoucher = dialogView.findViewById(R.id.et_voucher_code);
                String address = etAddress.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();
                String voucherCode = etVoucher != null ? etVoucher.getText().toString().trim() : "";
                if (address.isEmpty() || phone.isEmpty()) {
                    Toast.makeText(getContext(), "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                } else if (!ValidationUtil.isValidAddress(address)) {
                    Toast.makeText(getContext(), "Địa chỉ phải có ít nhất 5 ký tự", Toast.LENGTH_SHORT).show();
                } else if (!ValidationUtil.isValidVietnamPhoneNumber(phone)) {
                    Toast.makeText(getContext(), "Số điện thoại không hợp lệ", Toast.LENGTH_SHORT).show();
                } else {
                    doCheckout(address, phone, voucherCode.isEmpty() ? null : voucherCode);
                }
            })
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void doCheckout(String address, String phone, String voucherCode) {
        if (!NetworkUtil.isConnected(getContext())) {
            Toast.makeText(getContext(), getString(R.string.error_network_not_connected), Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnCheckout.setEnabled(false);
        CheckoutRequest request = new CheckoutRequest();
        request.address = address;
        request.phone = phone;
        request.voucherCode = voucherCode;

        ApiClient.getService().checkout(request)
            .enqueue(new Callback<Order>() {
                @Override
                public void onResponse(Call<Order> call, Response<Order> response) {
                    binding.btnCheckout.setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        Logger.d(TAG, "Checkout successful: " + response.body().id);
                        Toast.makeText(getContext(),
                            getString(R.string.success_checkout) + " Mã đơn: " + response.body().id,
                            Toast.LENGTH_LONG).show();
                        // Sau khi đặt hàng thành công, chuyển sang màn "Đơn hàng của tôi"
                        Intent i = new Intent(requireContext(), OrdersActivity.class);
                        startActivity(i);
                        loadCart();
                    } else {
                        Toast.makeText(getContext(), "Đặt hàng thất bại", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<Order> call, Throwable t) {
                    binding.btnCheckout.setEnabled(true);
                    Logger.e(TAG, "Checkout error", t);
                    Toast.makeText(getContext(), getString(R.string.error_connection_failed), Toast.LENGTH_SHORT).show();
                }
            });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
