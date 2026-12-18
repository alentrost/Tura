package com.example.tura.ui;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tura.DetailActivity;
import com.example.tura.ItemFormActivity;
import com.example.tura.R;
import com.example.tura.data.CatalogItem;
import com.example.tura.data.CatalogRepository;
import com.example.tura.util.ItemActionHelper;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.Locale;

public class DetailFragment extends Fragment implements CatalogRepository.DataChangeListener {

    private static final String ARG_ITEM_ID = "arg_item_id";

    public interface DetailCallback {
        void onDetailItemLoaded(CatalogItem item);
        void onDetailItemDeleted(long deletedItemId);
        void onOpenRelatedItem(CatalogItem item);
    }

    private long itemId = -1L;
    private CatalogItem currentItem;
    private CatalogRepository repository;
    private DetailCallback callback;
    private boolean contextMenuActive = false;

    private ImageView ivImage;
    private TextView tvCategoryBadge;
    private TextView tvFeaturedBadge;
    private TextView tvTitle;
    private TextView tvSubtitle;
    private ImageButton btnFavorite;
    private TextView tvLocation;
    private TextView tvType;
    private TextView tvRating;
    private TextView tvLongDescription;
    private View cardArticle;
    private View relatedSection;
    private CarouselAdapter relatedAdapter;

    public static DetailFragment newInstance(long itemId) {
        DetailFragment fragment = new DetailFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_ITEM_ID, itemId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        repository = CatalogRepository.getInstance(context);
        if (context instanceof DetailCallback) {
            callback = (DetailCallback) context;
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            itemId = getArguments().getLong(ARG_ITEM_ID, -1L);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_detail, container, false);

        ivImage = view.findViewById(R.id.iv_detail_image);
        tvCategoryBadge = view.findViewById(R.id.tv_detail_category_badge);
        tvFeaturedBadge = view.findViewById(R.id.tv_detail_featured_badge);
        tvTitle = view.findViewById(R.id.tv_detail_title);
        tvSubtitle = view.findViewById(R.id.tv_detail_subtitle);
        btnFavorite = view.findViewById(R.id.btn_detail_favorite);
        tvLocation = view.findViewById(R.id.tv_detail_location);
        tvType = view.findViewById(R.id.tv_detail_type);
        tvRating = view.findViewById(R.id.tv_detail_rating);
        tvLongDescription = view.findViewById(R.id.tv_detail_long_description);
        cardArticle = view.findViewById(R.id.card_detail_article);
        relatedSection = view.findViewById(R.id.detail_related_section);

        RecyclerView rvRelated = view.findViewById(R.id.rv_detail_related);
        rvRelated.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        relatedAdapter = new CarouselAdapter(relatedItem -> {
            if (callback != null) {
                callback.onOpenRelatedItem(relatedItem);
            } else {
                Intent intent = new Intent(requireContext(), DetailActivity.class);
                intent.putExtra(DetailActivity.EXTRA_ITEM_ID, relatedItem.getId());
                startActivity(intent);
            }
        });
        rvRelated.setAdapter(relatedAdapter);

        // Register Context Menu on the detail article card
        registerForContextMenu(cardArticle);

        view.findViewById(R.id.chip_open_context_menu).setOnClickListener(v ->
                requireActivity().openContextMenu(cardArticle));

        btnFavorite.setOnClickListener(v -> {
            ItemActionHelper.animateFavoritePop(v);
            toggleFavorite();
        });
        view.findViewById(R.id.btn_detail_edit).setOnClickListener(v -> openEdit());
        view.findViewById(R.id.btn_detail_share).setOnClickListener(v -> shareCurrent());
        view.findViewById(R.id.btn_detail_copy).setOnClickListener(v -> copyCurrent());
        view.findViewById(R.id.btn_detail_delete).setOnClickListener(v -> deleteCurrent());

        loadAndBindItem();
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        repository.addListener(this);
        loadAndBindItem();
    }

    @Override
    public void onStop() {
        super.onStop();
        repository.removeListener(this);
    }

    @Override
    public void onCatalogDataChanged() {
        if (isAdded()) {
            loadAndBindItem();
        }
    }

    public long getItemId() {
        return itemId;
    }

    public CatalogItem getCurrentItem() {
        return currentItem;
    }

    private void loadAndBindItem() {
        if (itemId < 0 || repository == null || getView() == null) return;
        currentItem = repository.getItemById(itemId);
        if (currentItem == null) {
            if (callback != null) {
                callback.onDetailItemDeleted(itemId);
            }
            return;
        }

        Context ctx = requireContext();
        ivImage.setImageResource(ItemActionHelper.resolveDrawableRes(
                ctx, currentItem.getImageName(), currentItem.getCategory()));
        tvCategoryBadge.setText(ItemActionHelper.getCategoryLabel(ctx, currentItem.getCategory()));
        tvCategoryBadge.setTextColor(ItemActionHelper.getCategoryBadgeColor(ctx, currentItem.getCategory()));
        tvFeaturedBadge.setVisibility(currentItem.isFeatured() ? View.VISIBLE : View.GONE);

        tvTitle.setText(currentItem.getTitle());
        tvSubtitle.setText(currentItem.getSubtitle());
        tvLocation.setText(currentItem.getLocation());
        tvType.setText(currentItem.getExperienceType());
        tvRating.setText(String.format(Locale.getDefault(), "★ %.1f", currentItem.getRating()));
        tvLongDescription.setText(currentItem.getLongDescription());
        btnFavorite.setImageResource(currentItem.isFavorite()
                ? R.drawable.ic_star_filled
                : R.drawable.ic_star_border);

        List<CatalogItem> related = repository.getRelatedItems(currentItem, 4);
        if (related.isEmpty()) {
            relatedSection.setVisibility(View.GONE);
        } else {
            relatedSection.setVisibility(View.VISIBLE);
            relatedAdapter.submitList(related);
        }

        if (callback != null) {
            callback.onDetailItemLoaded(currentItem);
        }
    }

    public void toggleFavorite() {
        if (currentItem == null) return;
        boolean nowFav = repository.toggleFavorite(currentItem.getId());
        showMessage(getString(nowFav ? R.string.msg_favorite_added : R.string.msg_favorite_removed,
                currentItem.getTitle()));
    }

    public void openEdit() {
        if (currentItem == null) return;
        Intent intent = new Intent(requireContext(), ItemFormActivity.class);
        intent.putExtra(ItemFormActivity.EXTRA_ITEM_ID, currentItem.getId());
        startActivity(intent);
    }

    public void shareCurrent() {
        if (currentItem == null) return;
        ItemActionHelper.shareItem(requireContext(), currentItem);
    }

    public void copyCurrent() {
        if (currentItem == null) return;
        ItemActionHelper.copyItemToClipboard(requireContext(), currentItem);
        showMessage(getString(R.string.msg_copied, currentItem.getTitle()));
    }

    public void deleteCurrent() {
        if (currentItem == null) return;
        final CatalogItem toDelete = currentItem;
        ItemActionHelper.confirmDelete(requireContext(), toDelete, () -> {
            repository.deleteItem(toDelete.getId());
            Toast.makeText(requireContext(),
                    getString(R.string.msg_item_deleted, toDelete.getTitle()),
                    Toast.LENGTH_SHORT).show();
            if (callback != null) {
                callback.onDetailItemDeleted(toDelete.getId());
            }
        });
    }

    private void showMessage(String msg) {
        View root = getView();
        if (root != null) {
            Snackbar.make(root, msg, Snackbar.LENGTH_SHORT).show();
        } else if (getContext() != null) {
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (currentItem == null) return;
        contextMenuActive = true;

        MenuInflater inflater = requireActivity().getMenuInflater();
        inflater.inflate(R.menu.context_menu, menu);
        menu.setHeaderTitle(currentItem.getTitle());

        MenuItem favItem = menu.findItem(R.id.context_favorite);
        if (favItem != null) {
            favItem.setTitle(currentItem.isFavorite()
                    ? R.string.context_favorite_remove
                    : R.string.context_favorite_add);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (!isResumed() || currentItem == null || !contextMenuActive) {
            return false;
        }
        contextMenuActive = false;
        int id = item.getItemId();
        if (id == R.id.context_edit) {
            openEdit();
            return true;
        } else if (id == R.id.context_share) {
            shareCurrent();
            return true;
        } else if (id == R.id.context_favorite) {
            toggleFavorite();
            return true;
        } else if (id == R.id.context_copy) {
            copyCurrent();
            return true;
        } else if (id == R.id.context_delete) {
            deleteCurrent();
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
