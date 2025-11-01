// src/main/java/com/example/backend_project/util/SlugUtil.java
package com.example.backend_project.util;

import java.text.Normalizer;

public class SlugUtil {

    public static String toSlug(String input) {
        if (input == null) return null;

        // tương đương:
        // .toLowerCase()
        // .normalize("NFD").replace(/[\u0300-\u036f]/g, "")
        // .replace(/[^a-z0-9 ]/g, "")
        // .replace(/\s+/g, "-");

        String lower = input.toLowerCase();
        String normalized = Normalizer.normalize(lower, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", ""); // remove accents
        String alnumSpace = normalized.replaceAll("[^a-z0-9 ]", "");
        String dashed = alnumSpace.trim().replaceAll("\\s+", "-");
        return dashed;
    }
}
