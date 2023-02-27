package br.com.qualyvet.ged.sysfile;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SysFileParams {

    private String name;

    @NotBlank
    private String filePath;

}
