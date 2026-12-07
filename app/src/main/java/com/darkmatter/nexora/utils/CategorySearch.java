package com.darkmatter.nexora.utils;

import java.util.Locale;

public final class CategorySearch {
    private CategorySearch() { }

    public static boolean matches(String name, String description, String query) {
        String normalizedQuery = normalize(query);
        return normalizedQuery.isEmpty()
                || normalize(name).contains(normalizedQuery)
                || normalize(description).contains(normalizedQuery);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
