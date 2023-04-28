package br.com.qualyvet.ged.client.subject;

import br.com.qualyvet.ged.client.Client;
import br.com.qualyvet.ged.client.ClientService;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.subject.Subject;
import br.com.qualyvet.ged.subject.SubjectService;
import java.util.List;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class ClientSubjectService {

    @Inject
    ClientSubjectRepository userSubjectRepository;

    @Inject
    SubjectService subjectService;

    @Inject
    ClientService userService;

    public ClientSubject findByIdOrThrow(long userSubjectId) {
        return userSubjectRepository.findByIdOptional(userSubjectId)
                .orElseThrow(() -> new BusinessException("Empresas de categoria não encontrado"));
    }

    public List<ClientSubject> filterByClient(Long userId) {
        return userSubjectRepository.filterByClient(userId);
    }

    public ClientSubject filterByClientAndSubject(Long userId, Long subjectId) {
        return userSubjectRepository.filterByClientAndSubject(userId, subjectId);
    }

    public ClientSubject create(Long userId, Long subjectId) {
        ClientSubject userSubject = filterByClientAndSubject(userId, subjectId);
        Subject subject = subjectService.findByIdOrThrow(subjectId);
        Client user = userService.findByIdOrThrow(userId);

        if (userSubject == null) {
            userSubject = new ClientSubject(user, subject);
        }

        return userSubjectRepository.persist(userSubject);
    }

    public void delete(long userSubjectId) {
        var userSubject = findByIdOrThrow(userSubjectId);
        userSubjectRepository.delete(userSubject);
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void deleteByClient(long userId) {
        List<ClientSubject> userSubjectList = this.filterByClient(userId);
        for (ClientSubject userSubject : userSubjectList) {
            userSubjectRepository.delete(userSubject);
        }
    }

    public void deleteBySubject(long subjectId) {
        List<ClientSubject> userSubjectList = this.filterBySubject(subjectId);
        for (ClientSubject userSubject : userSubjectList) {
            userSubjectRepository.delete(userSubject);
        }
    }

    public List<ClientSubjectParams> getParamsByClient(long userId) {
        return this.filterByClient(userId).stream()
                .map(userSubject -> new ClientSubjectParams(userSubject.getSubject()))
                .collect(Collectors.toList());
    }

    public List<ClientSubject> filterBySubject(Long subjectId) {
        return userSubjectRepository.filterBySubject(subjectId);
    }
}
