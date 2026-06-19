package com.ptithcm.tiki_app.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.ptithcm.tiki_app.R;
import com.ptithcm.tiki_app.data.model.Product;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
    private List<Product> items = new ArrayList<>();
    private final OnProductClickListener listener;

    public interface OnProductClickListener {
        void onClick(Product product);
    }

    public ProductAdapter(OnProductClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Product> newItems) {
        items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvPrice, tvRating, tvSold;

        ViewHolder(View v) {
            super(v);
            ivImage = v.findViewById(R.id.iv_product_image);
            tvName = v.findViewById(R.id.tv_product_name);
            tvPrice = v.findViewById(R.id.tv_product_price);
            tvRating = v.findViewById(R.id.tv_rating);
            tvSold = v.findViewById(R.id.tv_sold);
        }

        void bind(Product product) {
            tvName.setText(product.name);

            // Format giá tiền VND
            NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
            tvPrice.setText(fmt.format(product.price) + "₫");

            tvRating.setText(String.format("⭐ %.1f", product.rating));
            tvSold.setText("Đã bán " + product.sold);

            Glide.with(itemView)
                .load(product.image)
                .placeholder(R.drawable.ic_placeholder)
                .into(ivImage);

            itemView.setOnClickListener(v -> listener.onClick(product));
        }
    }
}

