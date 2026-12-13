package com.example.mda2;

import org.junit.Test;
import static org.junit.Assert.*;

public class MovieMatcherTest {
    @Test
    public void titleAndGenreMustBothMatch() {
        assertTrue(MovieMatcher.matches("Catching Fire", "Adventure", " CATCH ", "Adventure"));
        assertFalse(MovieMatcher.matches("Catching Fire", "Adventure", "catch", "Drama"));
        assertFalse(MovieMatcher.matches("Catching Fire", "Adventure", "xyz", "All"));
        assertTrue(MovieMatcher.matches("Catching Fire", "Adventure", "", "All"));
    }
}
