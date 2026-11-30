package com.kimikevin.eatsplorer.data.remote.model;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * GeoJSON FeatureCollection returned by both the Geoapify Places and Place Details APIs.
 */
public class PlacesResponse {
    @SerializedName("features")
    private List<Feature> features;

    public List<GeoapifyPlace> getPlaces() {
        List<GeoapifyPlace> places = new ArrayList<>();
        if (features == null) return places;
        for (Feature feature : features) {
            if (feature != null && feature.properties != null) {
                places.add(feature.properties);
            }
        }
        return places;
    }

    @Nullable
    public GeoapifyPlace getFirstPlace() {
        List<GeoapifyPlace> places = getPlaces();
        return places.isEmpty() ? null : places.get(0);
    }

    public static class Feature {
        @SerializedName("properties")
        public GeoapifyPlace properties;
    }
}
