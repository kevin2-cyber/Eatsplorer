package com.kimikevin.eatsplorer.ui.detail;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.kimikevin.eatsplorer.data.remote.model.GeoapifyPlace;
import com.kimikevin.eatsplorer.data.repository.FavoriteRepository;
import com.kimikevin.eatsplorer.data.repository.RestaurantRepository;
import com.kimikevin.eatsplorer.model.Restaurant;

import java.util.Objects;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class DetailViewModel extends ViewModel {
    private final RestaurantRepository restaurantRepository;
    private final FavoriteRepository favoriteRepository;

    private final MutableLiveData<GeoapifyPlace> _details = new MutableLiveData<>();
    public LiveData<GeoapifyPlace> details = _details;

    private final MediatorLiveData<Boolean> _isLoading = new MediatorLiveData<>();
    public LiveData<Boolean> isLoading = _isLoading;

    private final MutableLiveData<String> _errorMessage = new MutableLiveData<>();
    public LiveData<String> errorMessage = _errorMessage;

    private final MutableLiveData<Restaurant> _restaurant = new MutableLiveData<>();

    /** Favourite state of the current restaurant, backed by Room so it stays in sync with other screens. */
    public final LiveData<Boolean> isFavorite;

    @Inject
    public DetailViewModel(RestaurantRepository restaurantRepository, FavoriteRepository favoriteRepository) {
        this.restaurantRepository = restaurantRepository;
        this.favoriteRepository = favoriteRepository;
        this.isFavorite = Transformations.switchMap(_restaurant,
                restaurant -> favoriteRepository.observeIsFavorite(restaurant.id()));
        _isLoading.setValue(false);
        _isLoading.addSource(_details, d -> _isLoading.setValue(false));
        _isLoading.addSource(_errorMessage, e -> _isLoading.setValue(false));
    }

    /** Sets the restaurant shown on this screen and loads its details (once per restaurant). */
    public void setRestaurant(Restaurant restaurant) {
        if (Objects.equals(_restaurant.getValue(), restaurant)) return;
        _restaurant.setValue(restaurant);
        fetchRestaurantDetails(restaurant.id());
    }

    public void fetchRestaurantDetails(String placeId) {
        _isLoading.setValue(true);
        restaurantRepository.getPlaceDetails(placeId, _details, _errorMessage);
    }

    public void toggleFavorite() {
        Restaurant restaurant = _restaurant.getValue();
        if (restaurant == null) return;
        if (Boolean.TRUE.equals(isFavorite.getValue())) {
            favoriteRepository.removeFavorite(restaurant);
        } else {
            favoriteRepository.addFavorite(restaurant);
        }
    }
}
