package br.com.qualyvet.ged.subject;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import com.querydsl.jpa.impl.JPAQuery;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class SubjectRepository extends CrudEntityRepository<Subject> {

    private static final QSubject SUBJECT = QSubject.subject;

    SubjectRepository() {
        super(Subject.class, SUBJECT);
    }

    public List<Subject> filter(SubjectFilter filters) {
        return searchQuery(filters.getSearch(), SUBJECT.name)
            .orderBy(SUBJECT.id.asc())
            .fetch();
    }

    public PaginationDTO<SubjectDTO> filterPagination(SubjectFilter filters) {

        JPAQuery query = searchQuery(filters.getSearch(), SUBJECT.name)
            .orderBy(SUBJECT.id.asc())
            .limit(filters.getPageSize())
            .offset((filters.getPageIndex() - 1) * filters.getPageSize());

        long total = query.fetchCount();
        List<Subject> users = query.fetch();
        List<SubjectDTO> userDTOs = SubjectDTO.ofEntities(users);
        return new PaginationDTO<>(filters.getPageIndex(), filters.getPageSize(), total, userDTOs);
    }

}
