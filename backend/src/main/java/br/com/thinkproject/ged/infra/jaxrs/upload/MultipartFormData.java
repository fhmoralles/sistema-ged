package br.com.thinkproject.ged.infra.jaxrs.upload;

import br.com.thinkproject.ged.infra.exceptions.UnexpectedErrorException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.ws.rs.core.MultivaluedMap;
import org.apache.commons.collections4.IteratorUtils;
import org.apache.commons.io.IOUtils;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

public class MultipartFormData {

    private static final String CONTENT_DISPOSITION = "content-disposition";

    private final MultipartFormDataInput formDataInput;
    private final ObjectMapper objectMapper;

    public MultipartFormData(MultipartFormDataInput formDataInput) {
        this.formDataInput = formDataInput;
        this.objectMapper = new ObjectMapper();
    }

    public MultipartFormData(MultipartFormDataInput formDataInput, ObjectMapper objectMapper) {
        this.formDataInput = formDataInput;
        this.objectMapper = objectMapper;
    }

    public boolean hasKey(String key) {
        return formDataInput.getFormDataMap().containsKey(key);
    }

    public boolean hasKeyPrefix(String keyPrefix) {
        return formDataInput.getFormDataMap().keySet().stream()
            .anyMatch(key -> key.startsWith(keyPrefix));
    }

    public <T> T getFromJson(String key, Class<T> type) {
        try {
            String json = getInputPart(key).getBodyAsString();
            return objectMapper.readValue(json, type);
        } catch (IOException e) {
            throw new UnexpectedErrorException(e);
        }
    }

    public ByteArrayFile getFile(String key) {
        byte[] file = getFileBytes(key);
        String fileName = getFileName(key);

        return ByteArrayFile.of(file, fileName);
    }

    public String getFileName(String key) {
        InputPart inputPart = getInputPart(key);

        return getFileName(inputPart);
    }

    private InputStream getFileStream(String key) throws IOException {
        return formDataInput.getFormDataPart(key, InputStream.class, null);
    }

    private byte[] getFileBytes(String key) {
        try {
            InputStream inputStream = getFileStream(key);

            return IOUtils.toByteArray(inputStream);
        } catch (IOException e) {
            throw new UnexpectedErrorException(e);
        }
    }

    public Map<String, byte[]> getFilesByName(String keyPrefix) {
        return getFilesInputParts(keyPrefix)
            .collect(Collectors.toMap(this::getFileName, this::toByteArray));
    }

    public List<ByteArrayFile> asByteArrayFiles(String keyPrefix) {
        return getFilesInputParts(keyPrefix)
            .map(inputPart -> ByteArrayFile.of(this.toByteArray(inputPart), this.getFileName(inputPart)))
            .collect(Collectors.toList());
    }

    private Stream<InputPart> getFilesInputParts(String keyPrefix) {
        return formDataInput.getFormDataMap().entrySet().stream()
            .filter(inputPartEntry -> inputPartEntry.getKey().startsWith(keyPrefix))
            .map(Map.Entry::getValue)
            .flatMap(Collection::stream);
    }

    private InputPart getInputPart(String key) {
        List<InputPart> inputParts = formDataInput.getFormDataMap().getOrDefault(key, Collections.emptyList());

        return inputParts.stream()
            .findFirst()
            .orElseThrow(() -> new UnexpectedErrorException(
                    "Não foi possível definir informações para '" + key + "' !"
                ));
    }

    private String getFileName(InputPart inputPart) {

        String[] contentDisposition;
        try {
            contentDisposition = getContentDisposition(inputPart);

            return Arrays.stream(contentDisposition)
                    .filter(filename -> filename.trim().startsWith("filename"))
                    .map(filename -> filename.split("="))
                    .findFirst()
                    .map(name -> name[1].trim().replaceAll("\"", ""))
                    .map(name -> new String(name.getBytes(), StandardCharsets.UTF_8))
                    .orElse("unknown");

        } catch (NoSuchFieldException | IllegalAccessException | NoSuchMethodException
                | InvocationTargetException e) {
            return getFileNameFromHeader(inputPart.getHeaders());
        }

    }

    private String[] getContentDisposition(InputPart inputPart)
            throws NoSuchFieldException, IllegalAccessException, NoSuchMethodException, InvocationTargetException {

        Field field = inputPart.getClass().getDeclaredField("bodyPart");
        field.setAccessible(true);
        Object bodyPart = field.get(inputPart);
        Method methodBodyPart = bodyPart.getClass().getMethod("getHeader");
        Iterable iterable = (Iterable) methodBodyPart.invoke(bodyPart);

        Object[] headers = IteratorUtils.toArray(iterable.iterator());

        Object contentDispositionHeader = null;

        for (Object header : headers) {
            Method methodContent = header.getClass().getMethod("getName");
            String headerKey = methodContent.invoke(header).toString();

            if (headerKey.equalsIgnoreCase(CONTENT_DISPOSITION)) {
                contentDispositionHeader = header;
            }
        }

        if (contentDispositionHeader == null) {
            throw new UnexpectedErrorException("Formato do arquivo enviado não é válido.");
        }

        Method methodContent = contentDispositionHeader.getClass().getMethod("getRaw");

        return methodContent.invoke(contentDispositionHeader).toString().split(";");
    }

    /**
     * header sample { Content-Type=[image/png], Content-Disposition=[form-data;
     * name="file"; filename="filename.extension"] }
     **/
    private String getFileNameFromHeader(MultivaluedMap<String, String> header) {
        String first = header.getFirst("Content-Disposition");
        String[] contentDisposition = first.split(";");

        return Arrays.stream(contentDisposition)
            .filter(filename -> filename.trim().startsWith("filename"))
            .map(filename -> filename.split("="))
            .findFirst()
            .map(name -> name[1].trim().replaceAll("\"", ""))
            .orElse("unknown");
    }

    private byte[] toByteArray(InputPart inputPart) {
        try {
            InputStream inputStream = inputPart.getBody(InputStream.class, null);

            return IOUtils.toByteArray(inputStream);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

}
