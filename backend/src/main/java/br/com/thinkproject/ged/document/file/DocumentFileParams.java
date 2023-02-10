package br.com.thinkproject.ged.document.file;

import br.com.thinkproject.ged.sysfile.SysFileDTO;
import java.util.Collections;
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

    @Deprecated
    public DocumentFileParams() {
        // Only for REST
    }

    public DocumentFileParams(DocumentFile documentFile) {
        this.id = documentFile.getId();
        this.file = new SysFileDTO(documentFile.getFile());
    }

    public static DocumentFileParams ofEntity(DocumentFile documentItem) {
        return new DocumentFileParams(documentItem);
    }

    public static List<DocumentFileParams> ofEntities(List<DocumentFile> documentFiles) {
        List<DocumentFileParams> params = documentFiles.stream()
            .map(DocumentFileParams::new).collect(Collectors.toList());
        Collections.sort(params);
        return params;
    }

    @Override
    public int compareTo(DocumentFileParams o) {
        return this.file.getName().compareTo(o.getFile().getName());
    }
}
