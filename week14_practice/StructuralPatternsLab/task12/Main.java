package week14_practice.StructuralPatternsLab.task12;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

interface BlobStorage {
    void upload(String bucket, String key, byte[] bytes);
    byte[] download(String bucket, String key);
}

class LegacyFtpClient {
    private boolean connected = false;

    private final Map<String, byte[]> files = new HashMap<>();

    public void connect() {
        connected = true;
        System.out.println("FTP connection opened");
    }

    public void disconnect() {
        connected = false;
        System.out.println("FTP connection closed");
    }

    private void checkConnection() {
        if (!connected) {
            throw new IllegalStateException("FTP is not connected");
        }
    }

    public void storeFile(String path, InputStream input)
            throws IOException {

        checkConnection();

        files.put(path, input.readAllBytes());

        System.out.println("FTP file stored: " + path);
    }

    public InputStream retrieveFile(String path)
            throws IOException {

        checkConnection();

        if (!files.containsKey(path)) {
            throw new FileNotFoundException(path);
        }

        System.out.println("FTP file retrieved: " + path);

        return new ByteArrayInputStream(files.get(path));
    }
}

class FtpStorageAdapter implements BlobStorage {
    private final LegacyFtpClient ftpClient;

    public FtpStorageAdapter(LegacyFtpClient ftpClient) {
        this.ftpClient = ftpClient;
    }

    private String translatePath(String bucket, String key) {
        return "/" + bucket + "/" + key;
    }

    public void upload(String bucket, String key, byte[] bytes) {

        String path = translatePath(bucket, key);

        ftpClient.connect();

        try (InputStream input = new BufferedInputStream(
                new ByteArrayInputStream(bytes))) {

            ftpClient.storeFile(path, input);

        } catch (IOException e) {
            throw new RuntimeException("Upload failed", e);

        } finally {
            ftpClient.disconnect();
        }
    }

    public byte[] download(String bucket, String key) {

        String path = translatePath(bucket, key);

        ftpClient.connect();

        try (InputStream input = new BufferedInputStream(
                ftpClient.retrieveFile(path))) {

            return input.readAllBytes();

        } catch (IOException e) {
            throw new RuntimeException("Download failed", e);

        } finally {
            ftpClient.disconnect();
        }
    }
}

public class Main {
    public static void main(String[] args) {

        BlobStorage storage =
            new FtpStorageAdapter(new LegacyFtpClient());

        String content = "Hello Cloud Storage!";

        byte[] original =
            content.getBytes(StandardCharsets.UTF_8);

        System.out.println("=== Upload File ===");

        storage.upload(
            "documents",
            "report.txt",
            original
        );

        System.out.println();

        System.out.println("=== Download File ===");

        byte[] downloaded = storage.download(
            "documents",
            "report.txt"
        );

        System.out.println();

        System.out.println(
            "Downloaded content: " +
            new String(downloaded, StandardCharsets.UTF_8)
        );

        System.out.println(
            "Data integrity: " +
            Arrays.equals(original, downloaded)
        );

        System.out.println();

        System.out.println("=== Missing File Test ===");

        try {
            storage.download("documents", "missing.txt");

        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}