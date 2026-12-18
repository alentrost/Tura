package com.example.tura.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tura.R;
import com.example.tura.data.CatalogItem;
import com.example.tura.util.ItemActionHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.CarouselViewHolder> {

    public interface OnCarouselItemClickListener {
        void onCarouselItemClick(CatalogItem item);
    }

    private final List<CatalogItem> items = new ArrayList<>();
    private final OnCarouselItemClickListener listener;

    public CarouselAdapter(OnCarouselItemClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<CatalogItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarouselViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carousel, parent, false);
        return new CarouselViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarouselViewHolder holder, int position) {
        CatalogItem item = items.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvTitle.setText(item.getTitle());
        holder.tvSubtitle.setText(item.getSubtitle());
        holder.tvCategory.setText(ItemActionHelper.getCategoryLabel(ctx, item.getCategory()));
        holder.tvCategory.setTextColor(ItemActionHelper.getCategoryBadgeColor(ctx, item.getCategory()));
        holder.tvRating.setText(String.format(Locale.getDefault(), "★ %.1f", item.getRating()));
        if (holder.tvLocation != null) {
            holder.tvLocation.setText(item.getLocation());
        }

        int imgRes = ItemActionHelper.resolveDrawableRes(ctx, item.getImageName(), item.getCategory());
        holder.ivImage.setImageResource(imgRes);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCarouselItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CarouselViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImage;
        final TextView tvTitle;
        final TextView tvSubtitle;
        final TextView tvCategory;
        final TextView tvRating;
        final TextView tvLocation;

        CarouselViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_carousel_image);
            tvTitle = itemView.findViewById(R.id.tv_carousel_title);
            tvSubtitle = itemView.findViewById(R.id.tv_carousel_subtitle);
            tvCategory = itemView.findViewById(R.id.tv_carousel_category);
            tvRating = itemView.findViewById(R.id.tv_carousel_rating);
            tvLocation = itemView.findViewById(R.id.tv_carousel_location);
        }
    }
}
