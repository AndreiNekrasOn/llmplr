package ru.andnekon.service;

import java.util.List;

public interface PlaylistGenerator {

    List<String> generate(String prompt, List<String> songs);
}
