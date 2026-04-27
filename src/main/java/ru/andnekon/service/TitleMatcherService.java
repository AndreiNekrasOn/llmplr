package ru.andnekon.service;

import java.util.*;

/**
  * @author Qwen3.6-Plus
 */
public class TitleMatcherService {

    private static final double SIMILARITY_THRESHOLD = 0.80;

    public List<String> match(List<String> llmTitles, List<String> libraryTitles) {
        Set<String> usedLibraryTitles = new HashSet<>();
        List<String> resolvedPlaylist = new ArrayList<>();

        Map<String, String> lowerToOriginal = new HashMap<>(libraryTitles.size());
        for (String t : libraryTitles) {
            lowerToOriginal.putIfAbsent(t.toLowerCase().trim(), t);
        }

        for (String llmTitle : llmTitles) {
            String llmClean = llmTitle.trim();
            if (llmClean.isEmpty()) {
                continue;
            };

            String llmLower = llmClean.toLowerCase();

            if (lowerToOriginal.containsKey(llmLower)) {
                String exact = lowerToOriginal.get(llmLower);
                if (!usedLibraryTitles.contains(exact)) {
                    resolvedPlaylist.add(exact);
                    usedLibraryTitles.add(exact);
                }
                continue;
            }

            String bestMatch = null;
            double bestScore = 0.0;

            for (String libTitle : libraryTitles) {
                if (usedLibraryTitles.contains(libTitle)) continue;

                double score = normalizedSimilarity(llmClean, libTitle);
                if (score > bestScore) {
                    bestScore = score;
                    bestMatch = libTitle;
                }
            }

            if (bestMatch != null && bestScore >= SIMILARITY_THRESHOLD) {
                resolvedPlaylist.add(bestMatch);
                usedLibraryTitles.add(bestMatch);
            }
        }
        return resolvedPlaylist;
    }

    private double normalizedSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null) return 0.0;
        int maxLen = Math.max(s1.length(), s2.length());
        if (maxLen == 0) return 1.0;
        int distance = levenshteinDistance(s1.toLowerCase(), s2.toLowerCase());
        return 1.0 - ((double) distance / maxLen);
    }

    private int levenshteinDistance(CharSequence s1, CharSequence s2) {
        int[] prev = new int[s2.length() + 1];
        for (int j = 0; j <= s2.length(); j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= s1.length(); i++) {
            int[] curr = new int[s2.length() + 1];
            curr[0] = i;
            for (int j = 1; j <= s2.length(); j++) {
                int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;
                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            prev = curr;
        }
        return prev[s2.length()];
    }
}
