package br.com.qualyvet.ged.client.subject;

import br.com.qualyvet.ged.subject.Subject;
import javax.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class ClientSubjectParams {

    @NotNull
    private Long id;

    @NotNull
    private Subject subject;

    public ClientSubjectParams(Subject subject) {
        this.subject = subject;
    }
}
