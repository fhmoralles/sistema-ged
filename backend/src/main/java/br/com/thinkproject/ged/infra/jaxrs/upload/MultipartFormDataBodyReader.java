package br.com.thinkproject.ged.infra.jaxrs.upload;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.ext.MessageBodyReader;
import javax.ws.rs.ext.Provider;
import javax.ws.rs.ext.Providers;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

@Provider
@Consumes({"multipart/form-data"})
public class MultipartFormDataBodyReader implements MessageBodyReader<MultipartFormData> {

    @Inject
    ObjectMapper objectMapper;

    @Context
    Providers providers;

    @Override
    public boolean isReadable(Class<?> type, Type genericType, Annotation[] annotations, MediaType mediaType) {
        return type.equals(MultipartFormData.class);
    }

    @Override
    public MultipartFormData readFrom(
        Class<MultipartFormData> type,
        Type genericType,
        Annotation[] annotations,
        MediaType mediaType,
        MultivaluedMap<String, String> httpHeaders,
        InputStream entityStream
    ) throws IOException, WebApplicationException {
        MessageBodyReader<MultipartFormDataInput> multiPartInputReader = providers.getMessageBodyReader(
            MultipartFormDataInput.class,
            genericType,
            annotations,
            mediaType
        );

        MultipartFormDataInput multipartFormDataInput = multiPartInputReader.readFrom(
            MultipartFormDataInput.class,
            genericType,
            annotations,
            mediaType,
            httpHeaders,
            entityStream
        );

        return new MultipartFormData(multipartFormDataInput, objectMapper);
    }
}
