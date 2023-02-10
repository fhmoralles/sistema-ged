package br.com.thinkproject.ged.document;

import br.com.thinkproject.ged.document.file.DocumentFileParams;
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

//    private List<DocumentFileParams> files = new ArrayList<>();

    private List<Long> sysFilesId = new ArrayList<>();

}
