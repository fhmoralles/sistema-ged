package br.com.qualyvet.ged.document.file;

import br.com.qualyvet.ged.sysfile.SysFileDTO;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class DocumentFileDTO implements Comparable<DocumentFileDTO> {

    @NotNull
    private Long id;

    @NotNull
    private SysFileDTO file;

    private List<Long> userClickIdList;

    @Deprecated
    public DocumentFileDTO() {
        // Only for REST
    }

    public DocumentFileDTO(DocumentFile documentFile) {
        this.id = documentFile.getId();
        this.file = new SysFileDTO(documentFile.getFile());
        this.userClickIdList = documentFile.getClicksList()
            .stream()
            .map(c -> c.getUser().getId())
            .collect(Collectors.toSet())
            .stream()
            .collect(Collectors.toList());
    }

    public static DocumentFileDTO ofEntity(DocumentFile documentItem) {
        return new DocumentFileDTO(documentItem);
    }

    public static List<DocumentFileDTO> ofEntities(List<DocumentFile> documentFiles) {
        List<DocumentFileDTO> params = documentFiles.stream()
            .map(DocumentFileDTO::new).collect(Collectors.toList());
        return params;
    }

    @Override
    public int compareTo(DocumentFileDTO o) {
        return this.file.getName().compareTo(o.getFile().getName());
    }
}
