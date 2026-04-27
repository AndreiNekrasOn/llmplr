package ru.andnekon.service;

import java.io.IOException;
import java.util.List;
import java.util.Properties;

public class LlmPlaylistGenerator implements PlaylistGenerator {

    private final PromptEnrichmentService promptService;
    private final TitleMatcherService matcherService;
    private final OllamaClient llmClient;

    public LlmPlaylistGenerator(Properties config) {
        this.promptService = new PromptEnrichmentService();
        this.matcherService = new TitleMatcherService();
        this.llmClient = new OllamaClient(config);
    }

    @Override
    public List<String> generate(String prompt, List<String> availableTitles) {
        try {
            String enrichedPrompt = promptService.enrich(prompt, availableTitles);

            List<String> rawSuggestions = llmClient.generatePlaylist(enrichedPrompt);

            return matcherService.match(rawSuggestions, availableTitles);

        } catch (IOException e) {
            System.err.println("LLM I/O error: " + e.getMessage());
            return List.of();

        } catch (InterruptedException e) {
            System.err.println("LLM request interrupted");
            Thread.currentThread().interrupt(); // Preserve interrupt status
            return List.of();

        } catch (Exception e) {
            System.err.println("Unexpected LLM generation error: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
}
