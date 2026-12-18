package com.example.tura.ui;

import android.content.Context;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tura.R;
import com.example.tura.util.ItemActionHelper;
import com.google.android.material.card.MaterialCardView;

public class ArtworkPickerAdapter extends RecyclerView.Adapter<ArtworkPickerAdapter.ArtworkViewHolder> {

    public interface OnArtworkSelectedListener {
        void onArtworkSelected(String artworkName);
    }

    private final String[] artworks;
    private String selectedArtwork;
    private final OnArtworkSelectedListener listener;

    public ArtworkPickerAdapter(String[] artworks, String initialArtwork, OnArtworkSelectedListener listener) {
        this.artworks = artworks;
        this.selectedArtwork = initialArtwork;
        this.listener = listener;
    }

    public void setSelectedArtwork(String artworkName) {
        this.selectedArtwork = artworkName;
        notifyDataSetChanged();
    }

    public String getSelectedArtwork() {
        return selectedArtwork;
    }

    @NonNull
    @Override
    public ArtworkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_artwork_picker, parent, false);
        return new ArtworkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArtworkViewHolder holder, int position) {
        String name = artworks[position];
        Context ctx = holder.itemView.getContext();
        int resId = ItemActionHelper.resolveDrawableRes(ctx, name, null);
        holder.ivThumb.setImageResource(resId);

        boolean isSelected = name.equals(selectedArtwork);
        holder.ivCheck.setVisibility(isSelected ? View.VISIBLE : View.GONE);

        if (isSelected) {
            TypedValue tv = new TypedValue();
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorPrimary, tv, true);
            holder.card.setStrokeColor(tv.data);
            holder.card.setStrokeWidth(Math.round(3 * ctx.getResources().getDisplayMetrics().density));
        } else {
            holder.card.setStrokeColor(ContextCompat.getColor(ctx, R.color.divider_color));
            holder.card.setStrokeWidth(Math.round(1 * ctx.getResources().getDisplayMetrics().density));
        }

        holder.itemView.setOnClickListener(v -> {
            selectedArtwork = name;
            notifyDataSetChanged();
            if (listener != null) {
                listener.onArtworkSelected(name);
            }
        });
    }

    @Override
    public int getItemCount() {
        return artworks.length;
    }

    static class ArtworkViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final ImageView ivThumb;
        final ImageView ivCheck;

        ArtworkViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.card_artwork_option);
            ivThumb = itemView.findViewById(R.id.iv_artwork_thumb);
            ivCheck = itemView.findViewById(R.id.iv_artwork_selected);
        }
    }
}
