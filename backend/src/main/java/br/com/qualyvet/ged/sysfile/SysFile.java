package br.com.qualyvet.ged.sysfile;

import br.com.qualyvet.ged.infra.persistence.converters.StringTrimConverter;
import br.com.qualyvet.ged.infra.persistence.repository.BaseEntity;
import br.com.qualyvet.ged.user.User;
import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Table(name = "sys_file")
@Data
public class SysFile implements BaseEntity<SysFile>, Comparable<SysFile> {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "name", nullable = false)
    @Convert(converter = StringTrimConverter.class)
    private String name;

    @NotNull
    @Column(name = "type", nullable = false)
    @Convert(converter = StringTrimConverter.class)
    private String type;

    @NotNull
    @Column(name = "size", nullable = false)
    private Integer size;

    @NotNull
    @Column(name = "object_key", nullable = false)
    @Convert(converter = StringTrimConverter.class)
    private String objectKey;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public SysFile() {
    }

    public SysFile(String name, String type, Integer size, String objectKey, User createdBy) {
        this.name = name;
        this.type = type;
        this.size = size;
        this.objectKey = objectKey;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
    }

    @Override
    public int compareTo(SysFile o) {
        return 0;
    }

    public void update(String name, String type, Integer size, String objectKey, User createdBy) {
        this.name = name;
        this.type = type;
        this.size = size;
        this.objectKey = objectKey;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
    }
}
