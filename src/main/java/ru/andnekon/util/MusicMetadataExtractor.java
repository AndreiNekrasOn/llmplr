package ru.andnekon.util;

import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;

import java.nio.file.Path;

/**
 * author: Qwen3.6-Plus
 */
public class MusicMetadataExtractor {

    public static String getTitle(Path audioPath) {
        try {
            AudioFile audio = AudioFileIO.read(audioPath.toFile());
            Tag tag = audio.getTag();
            if (tag != null && tag.hasField(FieldKey.TITLE.name())) {
                String artist = tag.getFirst(FieldKey.ARTIST);
                String title = tag.getFirst(FieldKey.TITLE);
                if (artist != null && title != null) {
                    return artist + " - " + title;
                }
            }
            return fallbackTitle(audioPath);
        } catch (Exception e) {
            return fallbackTitle(audioPath);
        }
    }



    private static String fallbackTitle(Path path) {
        String filename = path.getFileName().toString();
        String name = filename.contains(".")
            ? filename.substring(0, filename.lastIndexOf('.'))
            : filename;
        return name.replaceAll("[_\\-]", " ").replaceAll("\\s+", " ").trim();
    }
}
