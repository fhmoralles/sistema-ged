package br.com.qualyvet.ged.news;

import br.com.qualyvet.ged.infra.jaxrs.upload.ByteArrayFile;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;
import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NewsParams {

    @NotBlank
    private String title;

    private String description;

    private String image;

    private String backgroundColor;
    
    private List<Long> clients = new ArrayList<>();
    private List<Long> subjects = new ArrayList<>();

    @JsonIgnore
    private ByteArrayFile imageFile;
    
}
