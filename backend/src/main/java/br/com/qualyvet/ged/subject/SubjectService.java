package br.com.qualyvet.ged.subject;

import br.com.qualyvet.ged.auth.CurrentUser;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class SubjectService {

    @Inject
    SubjectRepository subjectRepository;

    @Inject
    UserService userService;
    
    @Inject
    @CurrentUser
    User user;

    public Subject findByIdOrThrow(long subjectId) {
        return subjectRepository.findByIdOptional(subjectId)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado"));
    }

    public List<Subject> filter(SubjectFilter filters) {
        return subjectRepository.filter(filters);
    }

    public PaginationDTO<SubjectDTO> filterPagination(SubjectFilter filters) {
        return subjectRepository.filterPagination(filters);
    }

    public Subject create(SubjectParams params) {

        User userLogged = userService.findByIdOrThrow(this.user.getId());

        Subject subject = new Subject(
            params.getName(),
            userLogged
        );

        return subjectRepository.persist(subject);
    }

    public Subject persist(Subject subject) {
        return subjectRepository.persist(subject);
    }

    public Subject update(long subjectId, SubjectParams params) {

        Subject subject = findByIdOrThrow(subjectId);
        User userLogged = userService.findByIdOrThrow(this.user.getId());

        subject.update(
            params.getName(),
            userLogged
        );
        return subjectRepository.merge(subject);
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void delete(long subjectId) {
        Subject subject = findByIdOrThrow(subjectId);
        subjectRepository.delete(subject);
    }
}
