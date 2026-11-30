package com.kimikevin.eatsplorer.data.remote.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Map;

/**
 * The {@code properties} object of a Geoapify Places / Place Details GeoJSON feature.
 */
public class GeoapifyPlace {
    @SerializedName("place_id")
    private String placeId;

    @SerializedName("name")
    private String name;

    @SerializedName("formatted")
    private String formatted;

    @SerializedName("address_line2")
    private String addressLine2;

    @SerializedName("lat")
    private double lat;

    @SerializedName("lon")
    private double lon;

    @SerializedName("categories")
    private List<String> categories;

    @SerializedName("catering")
    private Catering catering;

    @SerializedName("website")
    private String website;

    @SerializedName("contact")
    private Contact contact;

    @SerializedName("opening_hours")
    private String openingHours;

    /** e.g. {"outdoor_seating": true, "takeaway": true, "delivery": false} */
    @SerializedName("facilities")
    private Map<String, Object> facilities;

    /** e.g. {"cash": true, "visa": true, "lightning": true} */
    @SerializedName("payment_options")
    private Map<String, Object> paymentOptions;

    public String getPlaceId() {
        return placeId;
    }

    public String getName() {
        return name;
    }

    public String getFormatted() {
        return formatted;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public double getLat() {
        return lat;
    }

    public double getLon() {
        return lon;
    }

    public List<String> getCategories() {
        return categories;
    }

    public String getCuisine() {
        return catering != null ? catering.cuisine : null;
    }

    public String getWebsite() {
        return website;
    }

    public String getPhone() {
        return contact != null ? contact.phone : null;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public Map<String, Object> getFacilities() {
        return facilities;
    }

    public Map<String, Object> getPaymentOptions() {
        return paymentOptions;
    }

    public static class Catering {
        @SerializedName("cuisine")
        public String cuisine;
    }

    public static class Contact {
        @SerializedName("phone")
        public String phone;
    }
}
