package com.example.tura.util;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.tura.R;
import com.example.tura.data.CatalogItem;
import com.example.tura.data.CatalogRepository;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class ItemActionHelper {

    public static final String[] ALL_ARTWORK_NAMES = new String[]{
            "img_bled",
            "img_triglav",
            "img_postojna",
            "img_soca",
            "img_logarska",
            "img_ljubljana",
            "img_piran",
            "img_ptuj",
            "img_maribor",
            "img_skofja_loka",
            "img_kremsnita",
            "img_klobasa",
            "img_prsut",
            "img_gibanica",
            "img_zlikrofi"
    };

    private ItemActionHelper() {
    }

    public static int resolveDrawableRes(Context context, String imageName, String category) {
        if (imageName != null && !imageName.isEmpty()) {
            int resId = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());
            if (resId != 0) {
                return resId;
            }
        }
        if (CatalogItem.CAT_NATURE.equals(category)) {
            return R.drawable.img_bled;
        } else if (CatalogItem.CAT_CITIES.equals(category)) {
            return R.drawable.img_ljubljana;
        } else {
            return R.drawable.img_kremsnita;
        }
    }

    public static String defaultImageForCategory(String category) {
        if (CatalogItem.CAT_NATURE.equals(category)) {
            return "img_soca";
        } else if (CatalogItem.CAT_CITIES.equals(category)) {
            return "img_ljubljana";
        } else {
            return "img_kremsnita";
        }
    }

    public static String getCategoryLabel(Context context, String category) {
        if (CatalogItem.CAT_NATURE.equals(category)) {
            return context.getString(R.string.cat_nature);
        } else if (CatalogItem.CAT_CITIES.equals(category)) {
            return context.getString(R.string.cat_cities);
        } else if (CatalogItem.CAT_CULINARY.equals(category)) {
            return context.getString(R.string.cat_culinary);
        }
        return context.getString(R.string.cat_all);
    }

    public static int getCategoryBadgeColor(Context context, String category) {
        if (CatalogItem.CAT_NATURE.equals(category)) {
            return ContextCompat.getColor(context, R.color.cat_nature_badge);
        } else if (CatalogItem.CAT_CITIES.equals(category)) {
            return ContextCompat.getColor(context, R.color.cat_cities_badge);
        } else {
            return ContextCompat.getColor(context, R.color.cat_culinary_badge);
        }
    }

    public static void styleExperienceBadge(TextView badge, String experienceType) {
        Context ctx = badge.getContext();
        badge.setText(experienceType);
        int bgColor;
        int txtColor;
        if (ctx.getString(R.string.type_active).equalsIgnoreCase(experienceType)) {
            bgColor = ContextCompat.getColor(ctx, R.color.type_active_bg);
            txtColor = ContextCompat.getColor(ctx, R.color.type_active_text);
        } else if (ctx.getString(R.string.type_cultural).equalsIgnoreCase(experienceType)) {
            bgColor = ContextCompat.getColor(ctx, R.color.type_cultural_bg);
            txtColor = ContextCompat.getColor(ctx, R.color.type_cultural_text);
        } else {
            bgColor = ContextCompat.getColor(ctx, R.color.type_family_bg);
            txtColor = ContextCompat.getColor(ctx, R.color.type_family_text);
        }
        badge.setBackgroundTintList(ColorStateList.valueOf(bgColor));
        badge.setTextColor(txtColor);
    }

    public static String getShortSortLabel(Context context, String sortOrder) {
        if (CatalogRepository.SORT_TITLE_DESC.equals(sortOrder)) {
            return context.getString(R.string.sort_short_title_desc);
        } else if (CatalogRepository.SORT_RATING_DESC.equals(sortOrder)) {
            return context.getString(R.string.sort_short_rating_desc);
        } else if (CatalogRepository.SORT_RATING_ASC.equals(sortOrder)) {
            return context.getString(R.string.sort_short_rating_asc);
        }
        return context.getString(R.string.sort_short_title_asc);
    }

    public static void animateFavoritePop(View view) {
        view.animate().cancel();
        view.setScaleX(0.72f);
        view.setScaleY(0.72f);
        view.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(260)
                .setInterpolator(new OvershootInterpolator(2.6f))
                .start();
    }

    public static void shareItem(Context context, CatalogItem item) {
        String categoryLabel = getCategoryLabel(context, item.getCategory());
        String shareText = context.getString(
                R.string.share_item_template,
                item.getTitle(),
                categoryLabel,
                item.getLocation(),
                item.getRating(),
                item.getShortDescription()
        );
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, item.getTitle());
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_title)));
    }

    public static void shareApp(Context context) {
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name));
        sendIntent.putExtra(Intent.EXTRA_TEXT, context.getString(R.string.share_app_text));
        context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_title)));
    }

    public static void copyItemToClipboard(Context context, CatalogItem item) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            String content = item.getTitle() + " – " + item.getShortDescription();
            ClipData clip = ClipData.newPlainText(context.getString(R.string.clipboard_label), content);
            clipboard.setPrimaryClip(clip);
        }
    }

    public static void confirmDelete(Context context, CatalogItem item, Runnable onConfirm) {
        new MaterialAlertDialogBuilder(context)
                .setIcon(R.drawable.ic_delete)
                .setTitle(R.string.delete_dialog_title)
                .setMessage(context.getString(R.string.delete_dialog_message, item.getTitle()))
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> onConfirm.run())
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}
