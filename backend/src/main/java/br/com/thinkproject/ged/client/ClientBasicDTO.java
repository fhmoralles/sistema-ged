package br.com.thinkproject.ged.client;

import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class ClientBasicDTO {

    private Long id;
    private String socialName;
    private String tradeName;
    private String cnpjCpf;
    private String inspectionInfo;
    private Boolean active;

    public ClientBasicDTO(Client client) {
        this.id = client.getId();
        this.socialName = client.getSocialName();
        this.tradeName = client.getTradeName();
        this.cnpjCpf = client.getCnpjCpf();
        this.inspectionInfo = client.getInspectionInfo();
        this.active = client.getActive();
    }

    public static ClientBasicDTO ofEntity(Client client) {
        return new ClientBasicDTO(client);
    }

    public static List<ClientBasicDTO> ofEntities(List<Client> clients) {
        return clients.stream().map(ClientBasicDTO::new).collect(Collectors.toList());
    }

}
