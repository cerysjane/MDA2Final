package com.example.mda2;

import java.util.Locale;

class MovieMatcher {
    // Both filters have to match. A blank search still lets the user browse by genre.
    static boolean matches(String title, String genre, String search, String category) {
        String words = search.trim().toLowerCase(Locale.ROOT);
        boolean titleMatches = title.toLowerCase(Locale.ROOT).contains(words);
        boolean genreMatches = category.equals("All") || category.equals(genre);
        return titleMatches && genreMatches;
    }
}
