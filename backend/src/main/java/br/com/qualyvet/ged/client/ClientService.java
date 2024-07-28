package br.com.qualyvet.ged.client;

import br.com.qualyvet.ged.auth.CurrentUser;
import br.com.qualyvet.ged.client.subject.ClientSubjectService;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.infra.storage.StorageService;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserType;

import java.util.List;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class ClientService {

    @Inject
    ClientRepository clientRepository;

    @Inject
    ClientSubjectService clientSubjectService;
    
    @Inject
    StorageService storageService;

    @Inject
    @CurrentUser
    User user;

    public Client findByIdOrThrow(long clientId) {
        return clientRepository.findByIdOptional(clientId)
            .orElseThrow(() -> new BusinessException("Cliente não encontrado"));
    }

    public List<Client> filter(ClientFilter filters) {
        if (!user.getType().equals(UserType.ADMIN)) {
            filters.setUserId(user.getId());
        }
        return clientRepository.filter(filters);
    }

    public PaginationDTO<ClientBasicDTO> filterPagination(ClientFilter filters) {
        if (!user.getType().equals(UserType.ADMIN)) {
            filters.setUserId(user.getId());
        }
        return clientRepository.filterPagination(filters);
    }

    public List<Client> filterActive(ClientFilter filters) {
        if (!user.getType().equals(UserType.ADMIN)) {
            filters.setUserId(user.getId());
        }
        filters.setActive(true);
        var clients = clientRepository.filter(filters);
        return clients.stream()
            .filter(client -> client.getActive()).collect(Collectors.toList());
    }

    public Client create(ClientParams params) {

        Client client = new Client(
            params.getSocialName(), params.getTradeName(), params.getClientType(), params.getCnpjCpf(),
            params.getInspectionInfo(), params.getCep(), params.getAddress(), params.getNumber(),
            params.getNeighborhood(), params.getCity(), params.getState(), params.getComplement(),
            params.getPhone(), params.getCellphone(), params.getActive(), params.getDisallowDownload()
        );

        validateUniqueCpfCnpj(client, params.getCnpjCpf());
        if (params.getImageFile() != null) {
            client.setImage(storageService
                .createImageFile(params.getImageFile()));
        }

        client = clientRepository.persist(client);
        extractedUpdateSubjectReferences(params, client);
        
        return client;
    }

    public Client persist(Client client) {
        return clientRepository.persist(client);
    }

    private void validateUniqueCpfCnpj(Client client, String cpfCnpj) {
        if (clientRepository.existsUserWithCpfCnpj(client, cpfCnpj)) {
            throw new BusinessException("Já existe uma empresa com o CPF/CNPJ: %s", cpfCnpj);
        }
    }

    public Client update(long clientId, ClientParams params) {

        Client client = findByIdOrThrow(clientId);
        validateUniqueCpfCnpj(client, params.getCnpjCpf());

        client.update(
            params.getSocialName(), params.getTradeName(), params.getClientType(), params.getCnpjCpf(),
            params.getInspectionInfo(), params.getCep(), params.getAddress(), params.getNumber(),
            params.getNeighborhood(), params.getCity(), params.getState(), params.getComplement(),
            params.getPhone(), params.getCellphone(), params.getActive(), params.getDisallowDownload()
        );

        if (params.getImageFile() != null) {
            client.setImage(storageService
                .createImageFile(params.getImageFile()));
        }

        client = clientRepository.merge(client);
        extractedUpdateSubjectReferences(params, client);

        return client;
    }

    private void extractedUpdateSubjectReferences(ClientParams params, Client client) {

        clientSubjectService.deleteByClient(client.getId());
        if (params.getSubjects() != null) {
            params.getSubjects().forEach(subjectId -> clientSubjectService.create(client.getId(), subjectId));
        }
    }
    
    public void delete(long clientId) {
        Client client = findByIdOrThrow(clientId);
        clientRepository.delete(client);
    }

}
