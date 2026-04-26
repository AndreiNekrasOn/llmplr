package ru.andnekon.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import ru.andnekon.util.MusicMetadataExtractor;

public class MusicScanService {

    private final String dirPath;

    private final Map<String, Path> titleToPath = new HashMap<>();
    private final Map<Path, String> pathToTitle = new HashMap<>();

    public MusicScanService(String dirPath) {
        this.dirPath = dirPath;
    }

    public List<String> scan() throws IOException {
        List<Path> result = new ArrayList<>();
        // Source - https://stackoverflow.com/a/24006711
        // Posted by Brett Ryan, modified by community. See post 'Timeline' for change history
        // Retrieved 2026-04-26, License - CC BY-SA 4.0
        try (Stream<Path> stream = Files.walk(Paths.get(dirPath))) {
            stream.filter(Files::isRegularFile)
                .forEach(p -> result.add(p.toAbsolutePath()));;
        }
        enrichMetadata(result);
        return result.stream().map(path -> pathToTitle.get(path)).toList();
    }

    public Path getPath(String title) {
        return titleToPath.get(title);
    }

    private void enrichMetadata(List<Path> paths) {
        paths.forEach(path -> {
            String title = MusicMetadataExtractor.getTitle(path);
            this.titleToPath.put(title, path);
            this.pathToTitle.put(path, title);
        });
    }
}
