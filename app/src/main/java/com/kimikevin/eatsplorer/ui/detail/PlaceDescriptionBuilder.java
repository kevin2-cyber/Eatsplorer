package com.kimikevin.eatsplorer.ui.detail;

import androidx.annotation.Nullable;

import com.kimikevin.eatsplorer.data.remote.model.GeoapifyPlace;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Builds a short human-readable description from Geoapify's structured place data
 * (cuisine, facilities, payment options), since Geoapify has no free-text description.
 * <p>
 * Example: "Chinese cuisine · Outdoor seating · Takeaway · No delivery\nPayment: Cash, Visa"
 */
final class PlaceDescriptionBuilder {

    private PlaceDescriptionBuilder() {
    }

    /** Returns the description, or {@code null} if the place has no structured details. */
    @Nullable
    static String build(GeoapifyPlace place) {
        List<String> highlights = new ArrayList<>();

        String cuisine = place.getCuisine();
        if (cuisine != null && !cuisine.trim().isEmpty()) {
            highlights.add(joinLabels(cuisine.split(";")) + " cuisine");
        }

        Map<String, Object> facilities = place.getFacilities();
        if (facilities != null) {
            for (Map.Entry<String, Object> entry : facilities.entrySet()) {
                Object value = entry.getValue();
                String label = humanize(entry.getKey());
                if (Boolean.TRUE.equals(value)) {
                    highlights.add(label);
                } else if (Boolean.FALSE.equals(value)) {
                    highlights.add("No " + label.toLowerCase(Locale.ROOT));
                }
                // Non-boolean values (nested objects, strings) are skipped
            }
        }

        List<String> payments = new ArrayList<>();
        Map<String, Object> paymentOptions = place.getPaymentOptions();
        if (paymentOptions != null) {
            for (Map.Entry<String, Object> entry : paymentOptions.entrySet()) {
                if (Boolean.TRUE.equals(entry.getValue())) {
                    payments.add(humanize(entry.getKey()));
                }
            }
        }

        StringBuilder sb = new StringBuilder(String.join(" · ", highlights));
        if (!payments.isEmpty()) {
            if (sb.length() > 0) sb.append('\n');
            sb.append("Payment: ").append(String.join(", ", payments));
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    private static String joinLabels(String[] values) {
        List<String> labels = new ArrayList<>();
        for (String value : values) {
            if (!value.trim().isEmpty()) labels.add(humanize(value));
        }
        return String.join(", ", labels);
    }

    /** "outdoor_seating" → "Outdoor seating" */
    private static String humanize(String key) {
        String text = key.trim().replace('_', ' ');
        if (text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1);
    }
}
