package br.com.thinkproject.ged.infra.storage;

import br.com.thinkproject.ged.infra.jaxrs.upload.ByteArrayFile;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.ValidationException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

@ApplicationScoped
public class StorageService {

    private static final int MENUS_UM = -1;
    private static final String BARRA = "/";

    @ConfigProperty(name = "bucket.name")
    String bucketName;

    @ConfigProperty(name = "folder.name")
    String folderName;

    @ConfigProperty(name = "enviroment.name")
    String enviromentName;

    @Inject
    S3Client s3;

    public String createImageFile(ByteArrayFile imageFile) {
        String fileName = generateFileNameHash(imageFile);
        PutObjectResponse putResponse = s3.putObject(buildPutRequest(fileName), RequestBody
            .fromFile(uploadToTemp(new ByteArrayInputStream(imageFile.getBytes()))));
        if (putResponse != null) {
            return fileName;
        } else {
            throw new ValidationException("Não foi possível registrar a evidência!");
        }
    }

    public PutObjectRequest buildPutRequest(String fileName) {
        return PutObjectRequest.builder()
                .bucket(bucketName)
                .key(folderName + BARRA + enviromentName + BARRA + fileName)
                .contentType("multipart/form-data")
                .build();
    }

    public File uploadToTemp(InputStream data) {
        File tempPath;
        try {
            tempPath = File.createTempFile("uploadS3Tmp", ".tmp");
            Files.copy(data, tempPath.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

        return tempPath;
    }

    public String generateFileNameHash(ByteArrayFile file) {
        var uuid = UUID.randomUUID().toString();
        return uuid + "." + getFileExtension(file.getFileName());
    }

    private String getFileExtension(String fileName) {
        int lastIndexOf = fileName.lastIndexOf(".");

        if (lastIndexOf == MENUS_UM) {
            return "";
        }

        if (lastIndexOf + 1 == fileName.length()) {
            return "";
        }

        return fileName.substring(lastIndexOf + 1);
    }

    /*
    The resource URL is not working in the JAR
    If we try to access a file that is inside a JAR,
    It throws NoSuchFileException (linux), InvalidPathException (Windows)

    Resource URL Sample: file:java-io.jar!/json/file1.json
     */
    // get a file from the resources folder
    // works everywhere, IDEA, unit test and JAR file.
    public InputStream getFileFromResourceAsStream(String fileName) {

        // The class loader that loaded the class
        ClassLoader classLoader = getClass().getClassLoader();
        InputStream inputStream = classLoader.getResourceAsStream(fileName);

        // the stream holding the file content
        if (inputStream == null) {
            throw new IllegalArgumentException("file not found! " + fileName);
        } else {
            return inputStream;
        }

    }

    /*
    The resource URL is not working in the JAR
    If we try to access a file that is inside a JAR,
    It throws NoSuchFileException (linux), InvalidPathException (Windows)

    Resource URL Sample: file:java-io.jar!/json/file1.json
     */
    public File getFileFromResource(String fileName) {

        ClassLoader classLoader = getClass().getClassLoader();
        URL resource = classLoader.getResource(fileName);
        if (resource == null) {
            throw new IllegalArgumentException("file not found! " + fileName);
        } else {

            // failed if files have whitespaces or special characters
            return new File(resource.getFile());
            /*
            try {
                return new File(resource.toURI());
            } catch (URISyntaxException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                return null;
            }
            */
        }

    }

}
