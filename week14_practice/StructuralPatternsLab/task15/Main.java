package week14_practice.StructuralPatternsLab.task15;

interface Graphic {
    void display();
    String getDimensions();
}

class HighResImage implements Graphic {
    private final String fileName;
    private final String dimensions;

    public HighResImage(String fileName, String dimensions) {
        this.fileName = fileName;
        this.dimensions = dimensions;

        loadFromDisk();
    }

    private void loadFromDisk() {
        System.out.println("Loading image from disk: " + fileName);

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Loading interrupted", e);
        }

        System.out.println("Image loaded successfully");
    }

    public void display() {
        System.out.println("Displaying image: " + fileName);
    }

    public String getDimensions() {
        return dimensions;
    }
}

class ImageProxy implements Graphic {
    private final String fileName;
    private final String cachedDimensions;

    private HighResImage realImage;

    public ImageProxy(String fileName, String dimensions) {
        this.fileName = fileName;
        this.cachedDimensions = dimensions;
    }

    public String getDimensions() {
        return cachedDimensions;
    }

    public void display() {
        if (realImage == null) {
            realImage = new HighResImage(
                fileName, cachedDimensions
            );
        }

        realImage.display();
    }
}

public class Main {
    public static void main(String[] args) {

        Graphic image = new ImageProxy(
            "mountains.jpg",
            "7680 x 4320"
        );

        System.out.println("=== Image Metadata ===");

        System.out.println(
            "Dimensions: " + image.getDimensions()
        );

        System.out.println();

        System.out.println("=== First Display ===");

        image.display();

        System.out.println();

        System.out.println("=== Second Display ===");

        image.display();
    }
}