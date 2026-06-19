package com.ptithcm.tiki_app.ui.orders;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.ptithcm.tiki_app.R;
import com.ptithcm.tiki_app.data.model.Order;
import com.ptithcm.tiki_app.data.network.ApiClient;
import com.ptithcm.tiki_app.databinding.ActivityOrderDetailBinding;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Màn hình Chi tiết Đơn hàng
 * - Hiển thị đầy đủ thông tin đơn hàng (trạng thái, địa chỉ, SĐT, danh sách sản phẩm, tổng tiền)
 * - Cho phép hủy đơn khi trạng thái là PENDING hoặc CONFIRMED
 *
 * Cách dùng: thêm vào AndroidManifest.xml, gọi từ OrderAdapter hoặc OrdersActivity
 *   Intent intent = new Intent(context, OrderDetailActivity.class);
 *   intent.putExtra(OrderDetailActivity.EXTRA_ORDER_ID, order.id);
 *   startActivity(intent);
 */
public class OrderDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ORDER_ID = "order_id";
    private static final String TAG = "OrderDetailActivity";

    private ActivityOrderDetailBinding binding;
    private Order currentOrder;
    private String orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Chi tiết đơn hàng");
        }

        orderId = getIntent().getStringExtra(EXTRA_ORDER_ID);
        if (orderId == null) {
            Toast.makeText(this, "Không tìm thấy đơn hàng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadOrderDetail();

        binding.btnCancelOrder.setOnClickListener(v -> showCancelConfirmDialog());
    }

    private void loadOrderDetail() {
        setLoading(true);
        ApiClient.getService().getOrderDetail(orderId)
            .enqueue(new Callback<Order>() {
                @Override
                public void onResponse(Call<Order> call, Response<Order> response) {
                    setLoading(false);
                    if (response.isSuccessful() && response.body() != null) {
                        currentOrder = response.body();
                        bindOrder(currentOrder);
                    } else {
                        Toast.makeText(OrderDetailActivity.this,
                            "Không tải được đơn hàng", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                }

                @Override
                public void onFailure(Call<Order> call, Throwable t) {
                    setLoading(false);
                    Toast.makeText(OrderDetailActivity.this,
                        "Lỗi kết nối", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
    }

    private void bindOrder(Order order) {
        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

        // ID + ngày tạo
        String shortId = order.id.substring(0, Math.min(8, order.id.length())).toUpperCase();
        binding.tvOrderId.setText("Đơn #" + shortId);
        if (order.createdAt != null && order.createdAt.length() >= 10) {
            binding.tvOrderDate.setText("Ngày đặt: " + order.createdAt.substring(0, 10));
        }

        // Trạng thái
        binding.tvOrderStatus.setText(getStatusLabel(order.status));
        binding.tvOrderStatus.setTextColor(getStatusColor(order.status));

        // Thông tin giao hàng
        binding.tvOrderAddress.setText("Địa chỉ: " + (order.address != null ? order.address : ""));
        binding.tvOrderPhone.setText("SĐT: " + (order.phone != null ? order.phone : ""));

        // Danh sách sản phẩm
        binding.layoutOrderItems.removeAllViews();
        if (order.items != null) {
            for (Order.OrderItem item : order.items) {
                TextView tv = new TextView(this);
                tv.setTextSize(14);
                tv.setPadding(0, 8, 0, 8);
                String productName = item.product != null ? item.product.name : "Sản phẩm";
                String itemLine = "• " + productName
                    + " × " + item.quantity
                    + "  —  " + fmt.format((long) item.price * item.quantity) + "₫";
                tv.setText(itemLine);
                binding.layoutOrderItems.addView(tv);
            }
        }

        // Tổng tiền
        binding.tvOrderTotal.setText("Tổng tiền: " + fmt.format(order.total) + "₫");

        // Hiện nút hủy chỉ khi đơn còn hủy được
        boolean canCancel = "pending".equalsIgnoreCase(order.status)
            || "confirmed".equalsIgnoreCase(order.status);
        binding.btnCancelOrder.setVisibility(canCancel ? View.VISIBLE : View.GONE);
    }

    private void showCancelConfirmDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Hủy đơn hàng")
            .setMessage("Bạn có chắc muốn hủy đơn hàng này không?")
            .setPositiveButton("Hủy đơn", (dialog, which) -> cancelOrder())
            .setNegativeButton("Không", null)
            .show();
    }

    private void cancelOrder() {
        binding.btnCancelOrder.setEnabled(false);
        ApiClient.getService().cancelOrder(orderId)
            .enqueue(new Callback<Order>() {
                @Override
                public void onResponse(Call<Order> call, Response<Order> response) {
                    binding.btnCancelOrder.setEnabled(true);
                    if (response.isSuccessful() && response.body() != null) {
                        currentOrder = response.body();
                        bindOrder(currentOrder);
                        Toast.makeText(OrderDetailActivity.this,
                            "Đã hủy đơn hàng", Toast.LENGTH_SHORT).show();
                    } else {
                        String msg = "Không thể hủy đơn hàng";
                        if (response.code() == 400) msg = "Đơn đang giao, không thể hủy";
                        Toast.makeText(OrderDetailActivity.this, msg, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Order> call, Throwable t) {
                    binding.btnCancelOrder.setEnabled(true);
                    Toast.makeText(OrderDetailActivity.this,
                        "Lỗi kết nối", Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.scrollContent.setVisibility(loading ? View.GONE : View.VISIBLE);
    }

    private String getStatusLabel(String status) {
        if (status == null) return "N/A";
        switch (status.toLowerCase()) {
            case "pending":   return "⏳ Chờ xác nhận";
            case "confirmed": return "✅ Đã xác nhận";
            case "shipping":  return "🚚 Đang giao";
            case "delivered": return "📦 Đã nhận hàng";
            case "cancelled": return "❌ Đã hủy";
            default: return status;
        }
    }

    private int getStatusColor(String status) {
        if (status == null) return getColor(R.color.text_secondary);
        switch (status.toLowerCase()) {
            case "pending":   return getColor(R.color.status_pending);
            case "confirmed": return getColor(R.color.status_confirmed);
            case "shipping":  return getColor(R.color.status_shipping);
            case "delivered": return getColor(R.color.status_delivered);
            case "cancelled": return getColor(R.color.status_cancelled);
            default: return getColor(R.color.text_secondary);
        }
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

