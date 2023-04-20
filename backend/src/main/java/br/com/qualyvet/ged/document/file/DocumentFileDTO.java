package br.com.qualyvet.ged.document.file;

import br.com.qualyvet.ged.sysfile.SysFileDTO;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class DocumentFileDTO implements Comparable<DocumentFileDTO> {

    @NotNull
    private Long id;

    @NotNull
    private SysFileDTO file;

    private List<Long> userClickIdList;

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

    public static DocumentFileDTO ofEntity(DocumentFile documentFile) {
        return new DocumentFileDTO(documentFile);
    }

    public static List<DocumentFileDTO> ofEntities(List<DocumentFile> documentFiles) {
        List<DocumentFileDTO> params = documentFiles.stream()
            .map(DocumentFileDTO::new).collect(Collectors.toList());
        Collections.sort(params);
        return params;
    }

    @Override
    public int compareTo(DocumentFileDTO o) {
        return this.file.getName().compareTo(o.getFile().getName());
    }
}
