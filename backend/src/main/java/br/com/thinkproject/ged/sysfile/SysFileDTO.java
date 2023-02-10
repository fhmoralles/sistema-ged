package br.com.thinkproject.ged.sysfile;

import br.com.thinkproject.ged.user.User;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Data;

@Data
public class SysFileDTO {

    private Long id;
    private String name;
    private String type;
    private Long size;
    private String objectKey;
    private User createdBy;
    private LocalDateTime createdAt;

    public SysFileDTO() {
    }

    public SysFileDTO(SysFile sysFile) {
        this.id = sysFile.getId();
        this.name = sysFile.getName();
        this.type = sysFile.getType();
        this.objectKey = sysFile.getObjectKey();
    }

    public static SysFileDTO ofEntity(SysFile sysFile) {
        return new SysFileDTO(sysFile);
    }

    public static List<SysFileDTO> ofEntities(List<SysFile> sysFiles) {
        return sysFiles.stream().map(SysFileDTO::new).collect(Collectors.toList());
    }
}
