package ru.andnekon.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
  * @author Qwen3.6-Plus
 */
public class PromptEnrichmentService {

    private static final int MAX_TRACKS_FOR_PROMPT = 100;

    public String enrich(String userPrompt, List<String> availableTitles) {
        if (userPrompt == null || userPrompt.isBlank()) {
            userPrompt = "Create a balanced, cohesive playlist with good flow";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("# ROLE\n")
          .append("You are an expert music curator and DJ.\n\n")

          .append("# TASK\n")
          .append("Build a playlist matching this vibe: \"")
          .append(userPrompt.trim())
          .append("\"\n\n")

          .append("# AVAILABLE TRACKS\n")
          .append("You MUST only use titles from this exact list:\n")
          .append(formatTrackList(availableTitles))
          .append("\n\n")

          .append("# RULES\n")
          .append("- Return ONLY a valid JSON array of strings.\n")
          .append("- Use EXACT titles from the list above (case-sensitive).\n")
          .append("- Do NOT add markdown, explanations, or extra text.\n")
          .append("- Order tracks for logical energy flow and pacing.\n")
          .append("- If the vibe is ambiguous, create a well-structured sequence.\n\n")

          .append("# OUTPUT FORMAT\n")
          .append("[\"Exact Track Title 1\", \"Exact Track Title 2\", ...]");
        return sb.toString();
    }

    private String formatTrackList(List<String> titles) {
        List<String> shuffled = new ArrayList<>(titles);
        Collections.shuffle(shuffled);
        return shuffled.stream()
            .limit(MAX_TRACKS_FOR_PROMPT)
            .map(t -> "\t- " + t)
            .collect(Collectors.joining("\n"));
    }
}
