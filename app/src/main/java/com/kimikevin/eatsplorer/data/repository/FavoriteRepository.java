package com.kimikevin.eatsplorer.data.repository;


import androidx.lifecycle.LiveData;

import com.kimikevin.eatsplorer.data.local.dao.FavoriteDao;
import com.kimikevin.eatsplorer.data.local.entity.FavoriteRestaurant;
import com.kimikevin.eatsplorer.model.Restaurant;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class FavoriteRepository {

    private final FavoriteDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Inject
    public FavoriteRepository(FavoriteDao dao) {
        this.dao = dao;
    }

    public LiveData<List<FavoriteRestaurant>> getAllFavorites() {
        return dao.getAll();
    }

    public void addFavorite(Restaurant restaurant) {
        executor.execute(() -> dao.insert(FavoriteRestaurant.fromRestaurant(restaurant)));
    }

    public void removeFavorite(Restaurant restaurant) {
        executor.execute(() -> dao.delete(FavoriteRestaurant.fromRestaurant(restaurant)));
    }

    /** Emits whenever the favourite state of {@code id} changes, from any screen. */
    public LiveData<Boolean> observeIsFavorite(String id) {
        return dao.observeIsFavorite(id);
    }

    public void isFavorite(String id, IsFavoriteCallback callback) {
        executor.execute(() -> callback.onResult(dao.exists(id) > 0));
    }

    public interface IsFavoriteCallback {
        void onResult(boolean isFavorite);
    }
}