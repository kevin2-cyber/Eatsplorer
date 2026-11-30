package com.kimikevin.eatsplorer.data.repository;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.kimikevin.eatsplorer.BuildConfig;
import com.kimikevin.eatsplorer.data.remote.api.RetrofitClient;
import com.kimikevin.eatsplorer.data.remote.api.PlacesService;
import com.kimikevin.eatsplorer.data.remote.model.GeoapifyPlace;
import com.kimikevin.eatsplorer.data.remote.model.PlacesResponse;
import com.kimikevin.eatsplorer.model.Restaurant;
import com.kimikevin.eatsplorer.data.mapper.RestaurantMapper;

import java.util.List;
import java.util.Locale;

import javax.inject.Inject;
import javax.inject.Singleton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository class that abstracts the data source (Geoapify Places API).
 */
@Singleton
public class RestaurantRepository {
    private static final String TAG = "RestaurantRepo";
    private static final String API_KEY = BuildConfig.GEOAPIFY_API_KEY;
    private static final int SEARCH_RADIUS_METERS = 5000;
    private static final int MAX_RESULTS = 20;
    private static final String LANGUAGE = "en";

    private final PlacesService apiService;

    @Inject
    public RestaurantRepository() {
        apiService = RetrofitClient.getClient().create(PlacesService.class);
    }

    /**
     * Search for nearby restaurants based on latitude and longitude.
     */
    public void searchNearby(double lat, double lng, MutableLiveData<List<Restaurant>> restaurantLiveData, MutableLiveData<String> errorData) {
        // Geoapify expects lon,lat ordering
        String filter = String.format(Locale.ROOT, "circle:%f,%f,%d", lng, lat, SEARCH_RADIUS_METERS);
        String bias = String.format(Locale.ROOT, "proximity:%f,%f", lng, lat);

        apiService.searchNearby(PlacesService.RESTAURANT_CATEGORY, PlacesService.CONDITION_NAMED,
                        filter, bias, MAX_RESULTS, LANGUAGE, API_KEY)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<PlacesResponse> call, @NonNull Response<PlacesResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Restaurant> cleanList = RestaurantMapper.mapToDomain(response.body().getPlaces());
                            restaurantLiveData.postValue(cleanList);
                        } else {
                            handleError(response.code(), response.message(), errorData);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<PlacesResponse> call, @NonNull Throwable t) {
                        handleFailure(t, errorData);
                    }
                });
    }

    /**
     * Fetch detailed information for a specific restaurant.
     */
    public void getPlaceDetails(String placeId, MutableLiveData<GeoapifyPlace> placeDetailLiveData, MutableLiveData<String> errorData) {
        apiService.getPlaceDetails(placeId, LANGUAGE, API_KEY)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<PlacesResponse> call, @NonNull Response<PlacesResponse> response) {
                        GeoapifyPlace place = response.body() != null ? response.body().getFirstPlace() : null;
                        if (response.isSuccessful() && place != null) {
                            placeDetailLiveData.postValue(place);
                        } else if (response.isSuccessful()) {
                            handleError(response.code(), "Place details not found", errorData);
                        } else {
                            handleError(response.code(), response.message(), errorData);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<PlacesResponse> call, @NonNull Throwable t) {
                        handleFailure(t, errorData);
                    }
                });
    }

    private void handleError(int code, String message, MutableLiveData<String> errorData) {
        String errorMessage = "API Error (" + code + "): " + message;
        Log.e(TAG, errorMessage);
        errorData.postValue(errorMessage);
    }

    private void handleFailure(Throwable t, MutableLiveData<String> errorData) {
        String failureMessage = "Network Failure: " + t.getMessage();
        Log.e(TAG, failureMessage, t);
        errorData.postValue(failureMessage);
    }
}
