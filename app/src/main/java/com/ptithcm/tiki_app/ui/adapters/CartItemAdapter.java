package com.ptithcm.tiki_app.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.ptithcm.tiki_app.R;
import com.ptithcm.tiki_app.data.model.CartItem;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartItemAdapter extends RecyclerView.Adapter<CartItemAdapter.ViewHolder> {
    private List<CartItem> items = new ArrayList<>();
    private final OnCartActionListener listener;

    public interface OnCartActionListener {
        void onIncrease(CartItem item);
        void onDecrease(CartItem item);
        void onRemove(CartItem item);
    }

    public CartItemAdapter(OnCartActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<CartItem> newItems) {
        items = newItems != null ? new ArrayList<>(newItems) : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() { return items.size(); }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvPrice, tvQuantity;
        ImageButton btnIncrease, btnDecrease, btnRemove;

        ViewHolder(View v) {
            super(v);
            ivImage = v.findViewById(R.id.iv_cart_image);
            tvName = v.findViewById(R.id.tv_cart_name);
            tvPrice = v.findViewById(R.id.tv_cart_price);
            tvQuantity = v.findViewById(R.id.tv_cart_quantity);
            btnIncrease = v.findViewById(R.id.btn_increase);
            btnDecrease = v.findViewById(R.id.btn_decrease);
            btnRemove = v.findViewById(R.id.btn_remove);
        }

        void bind(CartItem item) {
            if (item.product != null) {
                tvName.setText(item.product.name);
                NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
                tvPrice.setText(fmt.format(item.product.price) + "₫");
                Glide.with(itemView)
                    .load(item.product.image)
                    .placeholder(R.drawable.ic_placeholder)
                    .into(ivImage);
            }
            tvQuantity.setText(String.valueOf(item.quantity));
            btnIncrease.setOnClickListener(v -> listener.onIncrease(item));
            btnDecrease.setOnClickListener(v -> listener.onDecrease(item));
            btnRemove.setOnClickListener(v -> listener.onRemove(item));
        }
    }
}
