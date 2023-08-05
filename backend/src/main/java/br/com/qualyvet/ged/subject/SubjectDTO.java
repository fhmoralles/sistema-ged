package br.com.qualyvet.ged.subject;

import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class SubjectDTO {

    public Long id;
    private String name;

    public SubjectDTO(Subject user) {
        this.id = user.getId();
        this.name = user.getName();
    }

    public static SubjectDTO ofEntity(Subject user) {
        return new SubjectDTO(user);
    }

    public static List<SubjectDTO> ofEntities(List<Subject> users) {
        return users.stream().map(SubjectDTO::new).collect(Collectors.toList());
    }

}
