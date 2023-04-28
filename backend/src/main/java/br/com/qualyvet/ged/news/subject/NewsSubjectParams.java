package br.com.qualyvet.ged.news.subject;

import br.com.qualyvet.ged.subject.Subject;
import javax.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class NewsSubjectParams {

    @NotNull
    private Long id;

    @NotNull
    private Subject subject;

    public NewsSubjectParams(Subject subject) {
        this.subject = subject;
    }
}
