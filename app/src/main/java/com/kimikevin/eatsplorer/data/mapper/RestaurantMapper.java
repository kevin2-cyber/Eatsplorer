package com.kimikevin.eatsplorer.data.mapper;

import com.kimikevin.eatsplorer.data.remote.model.GeoapifyPlace;
import com.kimikevin.eatsplorer.model.Restaurant;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RestaurantMapper {
    private static final String DEFAULT_CATEGORY = "Restaurant";

    public static List<Restaurant> mapToDomain(List<GeoapifyPlace> apiList) {
        List<Restaurant> domainList = new ArrayList<>();

        if (apiList == null) return domainList;

        for (GeoapifyPlace item : apiList) {
            if (item.getPlaceId() == null || isBlank(item.getName())) continue;

            String address = !isBlank(item.getAddressLine2()) ? item.getAddressLine2()
                    : !isBlank(item.getFormatted()) ? item.getFormatted()
                    : "Unknown Address";

            // Geoapify doesn't provide photos or ratings
            domainList.add(new Restaurant(item.getPlaceId(), item.getName(),
                    formatCuisine(item.getCuisine()), null, 0.0, address,
                    item.getLat(), item.getLon()));
        }
        return domainList;
    }

    /**
     * Turns an OSM cuisine value like "pizza;italian" or "fast_food" into "Pizza, Italian" / "Fast food".
     */
    static String formatCuisine(String cuisine) {
        if (isBlank(cuisine)) return DEFAULT_CATEGORY;

        List<String> parts = new ArrayList<>();
        for (String raw : cuisine.split(";")) {
            String part = raw.trim().replace('_', ' ');
            if (part.isEmpty()) continue;
            parts.add(part.substring(0, 1).toUpperCase(Locale.ROOT) + part.substring(1));
        }
        return parts.isEmpty() ? DEFAULT_CATEGORY : String.join(", ", parts);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
