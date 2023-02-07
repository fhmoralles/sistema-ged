package br.com.thinkproject.ged.client;

import br.com.thinkproject.ged.infra.persistence.query.Queries;
import br.com.thinkproject.ged.infra.persistence.repository.CrudEntityRepository;
import br.com.thinkproject.ged.infra.util.PaginationDTO;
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
            .orderBy(CLIENT.id.asc())
            .fetch();
    }

    public PaginationDTO<ClientFullDTO> filterPagination(ClientFilter filters) {

        JPAQuery query = searchQuery(filters.getSearch(), CLIENT.socialName,
            CLIENT.tradeName, CLIENT.inspectionInfo).orderBy(CLIENT.id.asc());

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
