package beacon.setup;

public class BeaconDLL {
    public String fileName = "";
    public byte[] originalDLL;
    public byte[] peProcessedDLL;
    public int customLoaderSize = 5;  // the unit is KB
    public String customFileName = "";
    public byte[] customDLL;

    public BeaconDLL() {
    }

    public BeaconDLL(String fileName) {
        this.fileName = fileName;
    }

    public void setCustomLoaderSize(int customLoaderSize) {
        switch (customLoaderSize) {
            case 0, 5, 100 -> {
                this.customLoaderSize = customLoaderSize;
            }
            default -> throw new IllegalArgumentException("Custom Loader Size is invalid: " + this.customLoaderSize);
        }
    }

    public boolean usesCustomLoaderSize() {
        return this.customLoaderSize > 0;
    }

    public String getCustomLoaderExtension() {
        return switch (this.customLoaderSize) {
            case 0, 5 -> "";
            case 100 -> ".rl100k";
            default -> throw new IllegalStateException("Custom Loader Size is undefined: " + this.customLoaderSize);
        };
    }
}
