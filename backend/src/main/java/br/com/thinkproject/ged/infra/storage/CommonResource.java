package br.com.thinkproject.ged.infra.storage;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.UUID;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

public abstract class CommonResource {

    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir");

    @ConfigProperty(name = "bucket.name")
    String bucketName;

    @ConfigProperty(name = "folder.name")
    String folderName;

    @ConfigProperty(name = "enviroment.name")
    String enviromentName;

    String bar = "/";

    protected PutObjectRequest buildPutRequest(FormData formData) {
        return PutObjectRequest.builder().bucket(bucketName)
                .key(folderName + bar + enviromentName + bar + formData.fileName).contentType(formData.mimeType)
                .build();
    }

    protected GetObjectRequest buildGetRequest(String objectKey) {
        return GetObjectRequest.builder().bucket(bucketName).key(folderName + bar + enviromentName + bar + objectKey)
                .build();
    }

    protected File tempFilePath() {
        return new File(TEMP_DIR, new StringBuilder().append("s3AsyncDownloadedTemp").append((new Date()).getTime())
                .append(UUID.randomUUID()).append(".").append(".tmp").toString());
    }

    protected File uploadToTemp(InputStream data) {
        File tempPath;
        try {
            tempPath = File.createTempFile("uploadS3Tmp", ".tmp");
            Files.copy(data, tempPath.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }

        return tempPath;
    }
}
