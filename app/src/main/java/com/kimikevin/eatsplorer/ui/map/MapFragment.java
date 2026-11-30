package com.kimikevin.eatsplorer.ui.map;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PointF;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.kimikevin.eatsplorer.BuildConfig;
import com.kimikevin.eatsplorer.R;
import com.kimikevin.eatsplorer.databinding.FragmentMapBinding;
import com.kimikevin.eatsplorer.model.Restaurant;
import com.kimikevin.eatsplorer.ui.home.HomeViewModel;

import org.maplibre.android.MapLibre;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.location.LocationComponent;
import org.maplibre.android.location.LocationComponentActivationOptions;
import org.maplibre.android.location.modes.CameraMode;
import org.maplibre.android.location.modes.RenderMode;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.Style;
import org.maplibre.android.style.layers.Property;
import org.maplibre.android.style.layers.PropertyFactory;
import org.maplibre.android.style.layers.SymbolLayer;
import org.maplibre.android.style.sources.GeoJsonSource;
import org.maplibre.geojson.Feature;
import org.maplibre.geojson.FeatureCollection;
import org.maplibre.geojson.Point;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MapFragment extends Fragment {

    private static final String STYLE_URL =
            "https://maps.geoapify.com/v1/styles/osm-bright/style.json?apiKey=" + BuildConfig.GEOAPIFY_API_KEY;
    private static final String PIN_IMAGE_ID = "restaurant-pin";
    private static final String SOURCE_ID = "restaurants-source";
    private static final String LAYER_ID = "restaurants-layer";
    private static final String PROP_ID = "id";

    private FragmentMapBinding binding;
    private MapLibreMap map;
    private Style mapStyle;
    private HomeViewModel viewModel;
    private FusedLocationProviderClient fusedLocationClient;
    private final Map<String, Restaurant> restaurantsById = new HashMap<>();

    private final ActivityResultLauncher<String[]> locationPermissionRequest =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if ((fineGranted != null && fineGranted) || (coarseGranted != null && coarseGranted)) {
                    fetchLocation();
                }
            });

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // MapLibre must be initialised before the MapView is inflated
        MapLibre.getInstance(requireContext().getApplicationContext());
        binding = FragmentMapBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.mapView.onCreate(savedInstanceState);
        binding.mapView.getMapAsync(mapLibreMap -> {
            if (binding == null) return;
            map = mapLibreMap;
            map.setStyle(new Style.Builder().fromUri(STYLE_URL), this::onStyleLoaded);
        });
    }

    private void onStyleLoaded(@NonNull Style style) {
        if (binding == null || map == null) return;
        mapStyle = style;

        Bitmap pin = buildMarkerBitmap();
        if (pin != null) style.addImage(PIN_IMAGE_ID, pin);
        style.addSource(new GeoJsonSource(SOURCE_ID));
        style.addLayer(new SymbolLayer(LAYER_ID, SOURCE_ID).withProperties(
                PropertyFactory.iconImage(PIN_IMAGE_ID),
                PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true)));

        map.addOnMapClickListener(point -> {
            if (map == null) return false;
            PointF screenPoint = map.getProjection().toScreenLocation(point);
            List<Feature> features = map.queryRenderedFeatures(screenPoint, LAYER_ID);
            if (features.isEmpty()) return false;

            Restaurant restaurant = restaurantsById.get(features.get(0).getStringProperty(PROP_ID));
            if (restaurant != null) {
                RestaurantBottomSheetFragment.newInstance(restaurant)
                        .show(getChildFragmentManager(), "restaurant_sheet");
            }
            return true;
        });

        // Draw any restaurants already loaded (e.g. from the Home tab), then observe future updates
        List<Restaurant> existing = viewModel.restaurants.getValue();
        if (existing != null && !existing.isEmpty()) {
            drawMarkers(existing);
        }
        viewModel.restaurants.observe(getViewLifecycleOwner(), restaurants -> {
            if (restaurants != null && !restaurants.isEmpty()) {
                drawMarkers(restaurants);
            }
        });

        // Fetch current location → animate camera → load nearby restaurants
        if (hasLocationPermission()) {
            fetchLocation();
        } else {
            locationPermissionRequest.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    @SuppressLint("MissingPermission") // guarded by hasLocationPermission()
    private void fetchLocation() {
        if (map == null || mapStyle == null || !hasLocationPermission()) return;

        enableLocationComponent();

        fusedLocationClient.getLastLocation().addOnCompleteListener(task -> {
            if (!isAdded() || map == null) return;
            double lat, lng;
            if (task.isSuccessful() && task.getResult() != null) {
                lat = task.getResult().getLatitude();
                lng = task.getResult().getLongitude();
            } else {
                lat = 6.5244;
                lng = 3.3792;
            }
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(lat, lng), 13));
            viewModel.fetchNearbyRestaurants(lat, lng);
        });
    }

    @SuppressLint("MissingPermission") // only called after a permission check
    private void enableLocationComponent() {
        LocationComponent locationComponent = map.getLocationComponent();
        if (locationComponent.isLocationComponentActivated()) return;
        locationComponent.activateLocationComponent(
                LocationComponentActivationOptions.builder(requireContext(), mapStyle).build());
        locationComponent.setLocationComponentEnabled(true);
        locationComponent.setCameraMode(CameraMode.NONE);
        locationComponent.setRenderMode(RenderMode.NORMAL);
    }

    private void drawMarkers(List<Restaurant> restaurants) {
        if (mapStyle == null) return;
        GeoJsonSource source = mapStyle.getSourceAs(SOURCE_ID);
        if (source == null) return;

        restaurantsById.clear();
        List<Feature> features = new ArrayList<>();
        for (Restaurant restaurant : restaurants) {
            restaurantsById.put(restaurant.id(), restaurant);
            Feature feature = Feature.fromGeometry(
                    Point.fromLngLat(restaurant.longitude(), restaurant.latitude()));
            feature.addStringProperty(PROP_ID, restaurant.id());
            features.add(feature);
        }
        source.setGeoJson(FeatureCollection.fromFeatures(features));
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED;
    }

    @Nullable
    private Bitmap buildMarkerBitmap() {
        Drawable drawable = AppCompatResources.getDrawable(requireContext(), R.drawable.ic_restaurant_pin);
        if (drawable == null) return null;
        float density = getResources().getDisplayMetrics().density;
        int width = Math.round(32 * density);
        int height = Math.round(44 * density);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, width, height);
        drawable.draw(canvas);
        return bitmap;
    }

    // MapView lifecycle forwarding

    @Override
    public void onStart() {
        super.onStart();
        if (binding != null) binding.mapView.onStart();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) binding.mapView.onResume();
    }

    @Override
    public void onPause() {
        if (binding != null) binding.mapView.onPause();
        super.onPause();
    }

    @Override
    public void onStop() {
        if (binding != null) binding.mapView.onStop();
        super.onStop();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (binding != null) binding.mapView.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroyView() {
        if (binding != null) binding.mapView.onDestroy();
        map = null;
        mapStyle = null;
        restaurantsById.clear();
        binding = null;
        super.onDestroyView();
    }
}
