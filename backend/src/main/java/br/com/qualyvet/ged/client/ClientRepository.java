package br.com.qualyvet.ged.client;

import br.com.qualyvet.ged.infra.persistence.query.Queries;
import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import com.querydsl.jpa.impl.JPAQuery;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class ClientRepository extends CrudEntityRepository<Client> {

    private static final QClient CLIENT = QClient.client;

    ClientRepository() {
        super(Client.class, CLIENT);
    }

    public List<Client> filter(ClientFilter filters) {

        return searchQuery(filters.getSearch(), CLIENT.socialName, CLIENT.tradeName, CLIENT.inspectionInfo)
            .where(Queries.optional(CLIENT.users.any().user.id::eq, filters.getUserId()))
            .where(Queries.optional(CLIENT.active::eq, filters.getActive()))
            .orderBy(CLIENT.id.asc())
            .fetch();
    }

    public PaginationDTO<ClientBasicDTO> filterPagination(ClientFilter filters) {

        JPAQuery query = searchQuery(filters.getSearch(), CLIENT.socialName,
            CLIENT.tradeName, CLIENT.inspectionInfo)
                .where(Queries.optional(CLIENT.users.any().user.id::eq, filters.getUserId()))
                .where(Queries.optional(CLIENT.active::eq, filters.getActive()))
                .orderBy(CLIENT.id.asc())
                .limit(filters.getPageSize())
                .offset((filters.getPageIndex() - 1) * filters.getPageSize());
        

        long total = query.fetchCount();
        List<Client> clients = query.fetch();
        List<ClientBasicDTO> clientDTOs = ClientBasicDTO.ofEntities(clients);
        return new PaginationDTO<>(filters.getPageIndex(), filters.getPageSize(), total, clientDTOs);
    }

    public boolean existsUserWithCpfCnpj(Client client, String email) {
        return existsWhere(CLIENT.cnpjCpf.equalsIgnoreCase(email),
            Queries.optional(CLIENT.id::ne, client.getId()));
    }

}
