package com.baene1231.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FeatureRegistry {

    private static final List<Feature> FEATURES = new ArrayList<>();

    public static void registerDefaults() {
        FEATURES.clear();

        FEATURES.add(new Feature(
            "Fullbright",
            "Karanlık alanları daha görünür yapar.",
            Category.VISUALS
        ));

        FEATURES.add(new Feature(
            "Coordinate Display",
            "Koordinatlarını gösterir.",
            Category.WORLD
        ));

        FEATURES.add(new Feature(
            "Particle Reduction",
            "Görsel parçacıkları azaltır.",
            Category.PERFORMANCE
        ));

        FEATURES.add(new Feature(
            "Chat Timestamps",
            "Sohbete zaman damgası ekler.",
            Category.CHAT
        ));
    }

    public static List<Feature> getFeatures() {
        return Collections.unmodifiableList(FEATURES);
    }
}
