package week14_practice.StructuralPatternsLab.task09;

import java.util.Locale;

interface AudioPlayer {
    void play(String fileName);
}

class AdvancedCodecLibrary {

    public void decodeFlac(String path) {
        System.out.println("Playing FLAC file: " + path);
    }

    public void decodeOgg(String path) {
        System.out.println("Playing OGG file: " + path);
    }
}

class MediaFormatAdapter implements AudioPlayer {
    private final AdvancedCodecLibrary codecLibrary;

    public MediaFormatAdapter(AdvancedCodecLibrary codecLibrary) {
        this.codecLibrary = codecLibrary;
    }

    public void play(String fileName) {
        String name = fileName.toLowerCase(Locale.ROOT);

        if (name.endsWith(".flac")) {
            codecLibrary.decodeFlac(fileName);

        } else if (name.endsWith(".ogg")) {
            codecLibrary.decodeOgg(fileName);

        } else {
            System.out.println("Unsupported format: " + fileName);
        }
    }
}

class MediaPlayer implements AudioPlayer {
    private final AudioPlayer adapter;

    public MediaPlayer() {
        adapter = new MediaFormatAdapter(
            new AdvancedCodecLibrary()
        );
    }

    public void play(String fileName) {
        String name = fileName.toLowerCase(Locale.ROOT);

        if (name.endsWith(".mp3")) {
            System.out.println("Playing MP3 file: " + fileName);

        } else {
            adapter.play(fileName);
        }
    }
}

public class Main {
    public static void main(String[] args) {

        AudioPlayer player = new MediaPlayer();

        System.out.println("=== Media Player ===");

        player.play("music.mp3");
        player.play("concert.flac");
        player.play("podcast.ogg");
        player.play("video.mp4");
    }
}