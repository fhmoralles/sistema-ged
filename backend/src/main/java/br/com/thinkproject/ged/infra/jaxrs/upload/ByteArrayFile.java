package br.com.thinkproject.ged.infra.jaxrs.upload;

public class ByteArrayFile {

    private final byte[] bytes;
    private final String fileName;

    public ByteArrayFile(byte[] bytes, String fileName) {
        this.bytes = bytes;
        this.fileName = fileName;
    }

    public static ByteArrayFile of(byte[] file, String fileName) {
        return new ByteArrayFile(file, fileName);
    }

    public byte[] getBytes() {
        return bytes;
    }

    public String getFileName() {
        return fileName;
    }

    @Override
    public String toString() {
        return fileName;
    }

}
