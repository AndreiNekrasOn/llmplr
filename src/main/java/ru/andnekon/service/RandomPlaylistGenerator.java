package ru.andnekon.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RandomPlaylistGenerator implements PlaylistGenerator {

    private static final int DEFAULT_QUEUE_SIZE = 20;

    @Override
    public List<String> generate(String prompt, List<String> songs) {
        List<String> shuffled = new ArrayList<>(songs);
        Collections.shuffle(shuffled);
        int limit = Math.min(DEFAULT_QUEUE_SIZE, shuffled.size());
        return shuffled.subList(0, limit);
    }
}
