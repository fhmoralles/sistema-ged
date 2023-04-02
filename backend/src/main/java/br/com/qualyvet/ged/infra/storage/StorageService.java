package br.com.qualyvet.ged.infra.storage;

import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.infra.jaxrs.upload.ByteArrayFile;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.UUID;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.ValidationException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

@ApplicationScoped
public class StorageService {

    private static final int MINUS_ONE = -1;
    private static final String BAR = "/";
    private static final String FULL_STOP = ".";

    private static final Logger LOG = Logger.getLogger(StorageService.class);
    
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
                .key(folderName + BAR + enviromentName + BAR + fileName)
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

    public String getFileExtension(String fileName) {
        int lastIndexOf = fileName.lastIndexOf(FULL_STOP);

        if (lastIndexOf == MINUS_ONE) {
            return "";
        }

        if (lastIndexOf + 1 == fileName.length()) {
            return "";
        }

        return fileName.substring(lastIndexOf + 1);
    }

    public String getFileNameExceptExtension(String fileName) {
        int lastIndexOf = fileName.lastIndexOf(FULL_STOP);

        if (lastIndexOf == MINUS_ONE) {
            return "";
        }

        if (lastIndexOf + 1 == fileName.length()) {
            return "";
        }

        return fileName.substring(0, lastIndexOf);
    }

    public String generateFileName(ByteArrayFile file) {
        return UUID.randomUUID() + FULL_STOP + getFileExtension(file.getFileName());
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

    public String saveFile(ByteArrayFile file, String filename) {

        String fileName = filename;
        PutObjectResponse putResponse = s3
            .putObject(
                this
                    .buildPutRequest(fileName),
                RequestBody.fromFile(this.uploadToTemp(new ByteArrayInputStream(file.getBytes()))));
        if (putResponse != null) {
            System.out.println(putResponse);
            return fileName;
        } else {
            throw new BusinessException("Não foi possível salvar o arquivo!");
        }
    }

    public String getTemporaryLink(String objectKey) {

        String url = null;
        String expirationTime = "60";
        S3Presigner presigner = S3Presigner.builder()
            .region(Region.of("us-east-1"))
            .build();

        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .build();
            GetObjectPresignRequest getObjectPresignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(Long.parseLong(expirationTime)))
                .getObjectRequest(getObjectRequest)
                .build();
            PresignedGetObjectRequest presignedGetObjectRequest = presigner.presignGetObject(getObjectPresignRequest);
            url = presignedGetObjectRequest.url().toString();
        } catch (software.amazon.awssdk.services.s3.model.NoSuchKeyException e) {
            LOG.error("downloadForPdf -> NoSuchKeyException -> " + objectKey);
        }
        return url;
    }
    
}
