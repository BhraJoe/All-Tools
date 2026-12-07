package com.darkmatter.nexora.utils;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CategorySearchTest {
    @Test
    public void matchesCategoryNameWithoutCaseSensitivity() {
        assertTrue(CategorySearch.matches("QR & Scanner", "Create and scan codes", "qR"));
    }

    @Test
    public void matchesCategoryDescription() {
        assertTrue(CategorySearch.matches("Image", "Resize and compress images", "compress"));
    }

    @Test
    public void blankQueryMatchesAllCategories() {
        assertTrue(CategorySearch.matches("PDF", "Documents", "  "));
    }

    @Test
    public void unrelatedQueryDoesNotMatch() {
        assertFalse(CategorySearch.matches("PDF", "Documents", "calculator"));
    }
}
