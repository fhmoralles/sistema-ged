package br.com.qualyvet.ged.document;

import java.util.ArrayList;
import java.util.List;
import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DocumentParams {

    @NotBlank
    private String name;

    private Long categoryId;

    private String revision;

    private Boolean comments;

    private Long clientId;

    private String description;

    private Boolean notNotifyUpload;

    private Boolean notNotifySummary;
    
    private List<Long> sysFilesId = new ArrayList<>();
}
