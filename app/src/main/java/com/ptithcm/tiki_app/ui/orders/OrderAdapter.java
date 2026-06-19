package com.ptithcm.tiki_app.ui.orders;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.tiki_app.R;
import com.ptithcm.tiki_app.data.model.Order;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {
    private List<Order> items = new ArrayList<>();

    public void submitList(List<Order> newItems) {
        items = newItems != null ? new ArrayList<>(newItems) : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvStatus, tvTotal, tvDate, tvItemCount;

        ViewHolder(View v) {
            super(v);
            tvOrderId = v.findViewById(R.id.tv_order_id);
            tvStatus = v.findViewById(R.id.tv_order_status);
            tvTotal = v.findViewById(R.id.tv_order_total);
            tvDate = v.findViewById(R.id.tv_order_date);
            tvItemCount = v.findViewById(R.id.tv_item_count);
        }

        void bind(Order order) {
            tvOrderId.setText("Đơn #" + order.id.substring(0, Math.min(8, order.id.length())).toUpperCase());

            // Status display
            String statusLabel = getStatusLabel(order.status);
            tvStatus.setText(statusLabel);
            tvStatus.setTextColor(getStatusColor(order.status, itemView));

            NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
            tvTotal.setText("Tổng: " + fmt.format(order.total) + "₫");

            // Format date (lấy phần ngày từ ISO string)
            String date = order.createdAt != null && order.createdAt.length() >= 10
                ? order.createdAt.substring(0, 10) : order.createdAt;
            tvDate.setText(date);

            int itemCount = order.items != null ? order.items.size() : 0;
            tvItemCount.setText(itemCount + " sản phẩm");
        }

        private String getStatusLabel(String status) {
            if (status == null) return "N/A";
            switch (status.toUpperCase()) {
                case "PENDING": return "⏳ Chờ xác nhận";
                case "CONFIRMED": return "✅ Đã xác nhận";
                case "SHIPPING": return "🚚 Đang giao";
                case "DELIVERED": return "📦 Đã nhận hàng";
                case "CANCELLED": return "❌ Đã hủy";
                default: return status;
            }
        }

        private int getStatusColor(String status, View v) {
            if (status == null) return v.getResources().getColor(R.color.text_secondary, null);
            switch (status.toUpperCase()) {
                case "PENDING": return v.getResources().getColor(R.color.status_pending, null);
                case "CONFIRMED": return v.getResources().getColor(R.color.status_confirmed, null);
                case "SHIPPING": return v.getResources().getColor(R.color.status_shipping, null);
                case "DELIVERED": return v.getResources().getColor(R.color.status_delivered, null);
                case "CANCELLED": return v.getResources().getColor(R.color.status_cancelled, null);
                default: return v.getResources().getColor(R.color.text_secondary, null);
            }
        }
    }
}
