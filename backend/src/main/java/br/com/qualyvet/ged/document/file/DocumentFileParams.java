package br.com.qualyvet.ged.document.file;

import br.com.qualyvet.ged.sysfile.SysFileDTO;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class DocumentFileParams {

    @NotNull
    private Long id;

    @NotNull
    private SysFileDTO file;

    private List<Long> userClickIdList;

    public DocumentFileParams(DocumentFile documentFile) {
        this.id = documentFile.getId();
        this.file = new SysFileDTO(documentFile.getFile());
        this.userClickIdList = documentFile.getClicksList()
                .stream()
                .map(c -> c.getUser().getId())
                .collect(Collectors.toSet())
                .stream()
                .collect(Collectors.toList());
    }

}
