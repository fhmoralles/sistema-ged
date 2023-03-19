package br.com.qualyvet.ged.document.file;

import br.com.qualyvet.ged.sysfile.SysFileDTO;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class DocumentFileParams implements Comparable<DocumentFileParams> {

    @NotNull
    private Long id;

    @NotNull
    private SysFileDTO file;

    private List<Long> userClickIdList;

    @Deprecated
    public DocumentFileParams() {
        // Only for REST
    }

    public DocumentFileParams(DocumentFile documentFile) {
        this.id = documentFile.getId();
        this.file = new SysFileDTO(documentFile.getFile());
        this.userClickIdList = documentFile.getClicksList()
            .stream().map(c -> c.getUser().getId()).collect(Collectors.toList());
    }

    public static DocumentFileParams ofEntity(DocumentFile documentItem) {
        return new DocumentFileParams(documentItem);
    }

    public static List<DocumentFileParams> ofEntities(List<DocumentFile> documentFiles) {
        List<DocumentFileParams> params = documentFiles.stream()
            .map(DocumentFileParams::new).collect(Collectors.toList());
        return params;
    }

    @Override
    public int compareTo(DocumentFileParams o) {
        return this.file.getName().compareTo(o.getFile().getName());
    }
}
