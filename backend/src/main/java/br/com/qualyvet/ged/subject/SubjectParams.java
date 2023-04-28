package br.com.qualyvet.ged.subject;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SubjectParams {

    @NotBlank
    private String name;

}
