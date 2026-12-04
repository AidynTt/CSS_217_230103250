package week14_practice.StructuralPatternsLab.task03;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Base64;
import java.util.zip.*;

interface DataSource {
    void writeData(String payload);
    String readData();
}

class FileDataSource implements DataSource {
    private final Path file;

    public FileDataSource(String filename) {
        this.file = Path.of(filename);
    }

    public void writeData(String payload) {
        try {
            Files.writeString(file, payload);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String readData() {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

abstract class DataSourceDecorator implements DataSource {
    protected final DataSource source;

    public DataSourceDecorator(DataSource source) {
        this.source = source;
    }
}

class EncryptionDecorator extends DataSourceDecorator {

    public EncryptionDecorator(DataSource source) {
        super(source);
    }

    private byte[] transform(byte[] data) {
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (data[i] ^ 42);
        }
        return data;
    }

    public void writeData(String payload) {
        System.out.println("Encrypting data...");

        byte[] encrypted = transform(
            payload.getBytes(StandardCharsets.UTF_8)
        );

        source.writeData(
            Base64.getEncoder().encodeToString(encrypted)
        );
    }

    public String readData() {
        byte[] encrypted =
            Base64.getDecoder().decode(source.readData());

        System.out.println("Decrypting data...");

        return new String(
            transform(encrypted), StandardCharsets.UTF_8
        );
    }
}

class CompressionDecorator extends DataSourceDecorator {

    public CompressionDecorator(DataSource source) {
        super(source);
    }

    public void writeData(String payload) {
        System.out.println("Compressing data...");

        try {
            ByteArrayOutputStream output =
                new ByteArrayOutputStream();

            try (GZIPOutputStream gzip =
                     new GZIPOutputStream(output)) {

                gzip.write(
                    payload.getBytes(StandardCharsets.UTF_8)
                );
            }

            source.writeData(
                Base64.getEncoder().encodeToString(
                    output.toByteArray()
                )
            );

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String readData() {
        byte[] compressed =
            Base64.getDecoder().decode(source.readData());

        System.out.println("Decompressing data...");

        try (GZIPInputStream gzip = new GZIPInputStream(
                new ByteArrayInputStream(compressed))) {

            return new String(
                gzip.readAllBytes(), StandardCharsets.UTF_8
            );

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

public class Main {
    public static void main(String[] args) {

        DataSource source = new CompressionDecorator(
            new EncryptionDecorator(
                new FileDataSource(
                    "week14_practice/StructuralPatternsLab/task03/data.txt"
                )
            )
        );

        String original = "Hello Decorator Pattern!";

        System.out.println("Original: " + original);

        source.writeData(original);

        System.out.println();

        String restored = source.readData();

        System.out.println("Restored: " + restored);

        System.out.println(
            "Data integrity: " + original.equals(restored)
        );
    }
}