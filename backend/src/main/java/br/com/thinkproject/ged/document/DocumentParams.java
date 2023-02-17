package br.com.thinkproject.ged.document;

import java.util.ArrayList;
import java.util.List;
import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DocumentParams {

    @NotBlank
    private String name;

    private Long categoryId;

    @NotBlank
    private String revision;

    private Boolean comments;

    private Long clientId;

    @NotBlank
    private String description;

    private List<Long> sysFilesId = new ArrayList<>();
}
