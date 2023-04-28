package br.com.qualyvet.ged.client.subject;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class ClientSubjectRepository extends CrudEntityRepository<ClientSubject> {

    private static final QClientSubject CLIENT_SUBJECT = QClientSubject.clientSubject;

    ClientSubjectRepository() {
        super(ClientSubject.class, CLIENT_SUBJECT);
    }

    public List<ClientSubject> filterByClient(Long clientId) {
        return listWhere(CLIENT_SUBJECT.client.id.eq(clientId));
    }

    public ClientSubject filterByClientAndSubject(long clientId, long subjectId) {
        return findOneWhere(CLIENT_SUBJECT.client.id.eq(clientId), CLIENT_SUBJECT.subject.id.eq(subjectId));
    }

    public List<ClientSubject> filterBySubject(Long subjectId) {
        return listWhere(CLIENT_SUBJECT.subject.id.eq(subjectId));
    }
}
