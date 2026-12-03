package com.kimikevin.eatsplorer.ui.detail;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.kimikevin.eatsplorer.R;
import com.kimikevin.eatsplorer.databinding.FragmentDetailBinding;
import com.kimikevin.eatsplorer.data.remote.model.GeoapifyPlace;
import com.kimikevin.eatsplorer.model.Restaurant;

import java.util.Objects;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class DetailFragment extends Fragment {

//    /** How far (in dp) to pull the toolbar up into the status bar area. */
//    private static final float TOOLBAR_TOP_OFFSET_DP = 11f;

    private FragmentDetailBinding binding;
    private DetailViewModel viewModel;
    private Restaurant restaurant;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

//        // Apply window insets to toolbar to account for status bar
//        ViewCompat.setOnApplyWindowInsetsListener(binding.toolbar, (v, insets) -> {
//            int statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
//            int offsetPx = Math.round(TOOLBAR_TOP_OFFSET_DP * v.getResources().getDisplayMetrics().density);
//            v.setPadding(0, Math.max(0, statusBarHeight - offsetPx), 0, 0);
//            return insets;
//        });

        binding.toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        viewModel = new ViewModelProvider(this).get(DetailViewModel.class);

        // Get Restaurant from Safe Args
        assert getArguments() != null;
        restaurant = DetailFragmentArgs.fromBundle(getArguments()).getRestaurant();

        if (restaurant != null) {
            setupInitialUI();
            viewModel.setRestaurant(restaurant);
        }

        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_favorite) {
                viewModel.toggleFavorite();
                return true;
            }
            return false;
        });

        observeViewModel();
    }

    private void setupInitialUI() {
        binding.tvDetailName.setText(restaurant.name());
        binding.tvDetailCategory.setText(restaurant.category());
        binding.tvDetailAddress.setText(restaurant.address());

        if (restaurant.photoRef() != null && !restaurant.photoRef().isEmpty()) {
            binding.pbDetail.setVisibility(View.VISIBLE);
            Glide.with(this)
                    .load(restaurant.photoRef())
                    .listener(new RequestListener<>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            if (binding != null) binding.pbDetail.setVisibility(View.GONE);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            if (binding != null) binding.pbDetail.setVisibility(View.GONE);
                            return false;
                        }
                    })
                    .error(R.drawable.bg_restaurant_placeholder)
                    .into(binding.ivRestaurantDetail);
        } else {
            binding.ivRestaurantDetail.setImageResource(R.drawable.bg_restaurant_placeholder);
        }
    }

    private void observeViewModel() {
        viewModel.details.observe(getViewLifecycleOwner(), details -> {
            if (details != null) {
                updateUI(details);
            }
        });

        viewModel.isLoading.observe(getViewLifecycleOwner(), isLoading -> {
            // Keep progress bar if image is still loading, otherwise use ViewModel state
            if (Objects.equals(isLoading, Boolean.TRUE)) {
                binding.pbDetail.setVisibility(View.VISIBLE);
            } else {
                // If not loading data, hide unless image is still pending (handled by Glide listener)
                // Actually, if data loading is done, we can hide it if no photo exists
                if (restaurant.photoRef() == null || restaurant.photoRef().isEmpty()) {
                    binding.pbDetail.setVisibility(View.GONE);
                }
            }
        });

        viewModel.isFavorite.observe(getViewLifecycleOwner(), isFavorite -> {
            MenuItem favoriteItem = binding.toolbar.getMenu().findItem(R.id.action_favorite);
            if (favoriteItem == null) return;
            boolean fav = Boolean.TRUE.equals(isFavorite);
            favoriteItem.setIcon(fav ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
            favoriteItem.setTitle(fav ? R.string.remove_from_favorites : R.string.add_to_favorites);
        });

        viewModel.errorMessage.observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(GeoapifyPlace details) {
        String description = PlaceDescriptionBuilder.build(details);
        binding.tvDetailDescription.setText(description != null ?
                description : getString(R.string.no_description_available));

        binding.tvDetailPhone.setText(details.getPhone() != null ?
                details.getPhone() : getString(R.string.no_phone_available));

        binding.tvDetailWebsite.setText(details.getWebsite() != null ?
                details.getWebsite() : getString(R.string.no_website_available));

        // Geoapify returns raw OSM opening hours (e.g. "Mo-Fr 10:00-22:00"), not an open/closed flag
        binding.tvDetailStatus.setText(details.getOpeningHours() != null ?
                getString(R.string.opening_hours_format, details.getOpeningHours())
                : getString(R.string.no_opening_hours_available));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}