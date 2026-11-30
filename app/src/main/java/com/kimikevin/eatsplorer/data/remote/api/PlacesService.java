package com.kimikevin.eatsplorer.data.remote.api;

import com.kimikevin.eatsplorer.data.remote.model.PlacesResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Geoapify Places API endpoints.
 * See https://apidocs.geoapify.com/docs/places/ and https://apidocs.geoapify.com/docs/place-details/
 */
public interface PlacesService {
    String RESTAURANT_CATEGORY = "catering.restaurant";
    String CONDITION_NAMED = "named";

    @GET("v2/places")
    Call<PlacesResponse> searchNearby(
            @Query("categories") String categories,
            @Query("conditions") String conditions,
            @Query("filter") String filter,
            @Query("bias") String bias,
            @Query("limit") int limit,
            @Query("lang") String language,
            @Query("apiKey") String apiKey
    );

    @GET("v2/place-details")
    Call<PlacesResponse> getPlaceDetails(
            @Query("id") String placeId,
            @Query("lang") String language,
            @Query("apiKey") String apiKey
    );
}
