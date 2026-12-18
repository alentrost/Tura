package com.example.tura.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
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

public class CatalogAdapter extends RecyclerView.Adapter<CatalogAdapter.ItemViewHolder> {

    public static final int VIEW_TYPE_LIST = 0;
    public static final int VIEW_TYPE_GRID = 1;

    public interface OnItemInteractionListener {
        void onItemClick(CatalogItem item);
        void onItemFavoriteClick(CatalogItem item);
        void onRegisterContextMenuView(View view);
        void onItemLongPressed(CatalogItem item);
    }

    private final List<CatalogItem> items = new ArrayList<>();
    private final OnItemInteractionListener listener;
    private boolean gridMode;

    public CatalogAdapter(boolean gridMode, OnItemInteractionListener listener) {
        this.gridMode = gridMode;
        this.listener = listener;
    }

    public void setGridMode(boolean gridMode) {
        if (this.gridMode != gridMode) {
            this.gridMode = gridMode;
            notifyDataSetChanged();
        }
    }

    public void submitList(List<CatalogItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return gridMode ? VIEW_TYPE_GRID : VIEW_TYPE_LIST;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = viewType == VIEW_TYPE_GRID
                ? R.layout.item_catalog_grid
                : R.layout.item_catalog_list;
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutId, parent, false);
        if (listener != null) {
            listener.onRegisterContextMenuView(view);
        }
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        CatalogItem item = items.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvTitle.setText(item.getTitle());
        holder.tvShortDesc.setText(item.getShortDescription());
        holder.tvMeta.setText(item.getLocation());
        holder.tvRating.setText(String.format(Locale.getDefault(), "★ %.1f", item.getRating()));

        if (holder.tvTypeBadge != null) {
            holder.tvTypeBadge.setText(item.getExperienceType());
        }

        int imgRes = ItemActionHelper.resolveDrawableRes(ctx, item.getImageName(), item.getCategory());
        holder.ivImage.setImageResource(imgRes);

        holder.btnFavorite.setImageResource(item.isFavorite()
                ? R.drawable.ic_star_filled
                : R.drawable.ic_star_border);

        holder.itemView.setTag(item);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onItemLongPressed(item);
            }
            return false;
        });

        holder.btnFavorite.setOnClickListener(v -> {
            ItemActionHelper.animateFavoritePop(v);
            if (listener != null) {
                listener.onItemFavoriteClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImage;
        final TextView tvTitle;
        final TextView tvShortDesc;
        final TextView tvMeta;
        final TextView tvRating;
        final TextView tvTypeBadge;
        final ImageButton btnFavorite;

        ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_item_image);
            tvTitle = itemView.findViewById(R.id.tv_item_title);
            tvShortDesc = itemView.findViewById(R.id.tv_item_short_desc);
            tvMeta = itemView.findViewById(R.id.tv_item_meta);
            tvRating = itemView.findViewById(R.id.tv_item_rating);
            tvTypeBadge = itemView.findViewById(R.id.tv_item_type_badge);
            btnFavorite = itemView.findViewById(R.id.btn_item_favorite);
        }
    }
}
