package br.com.thinkproject.ged.client;

import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

@Getter
public class ClientFullDTO {

    private Long id;
    private String socialName;
    private String tradeName;
    private ClientType clientType;
    private String cnpjCpf;
    private String inspectionInfo;
    private String cep;
    private String address;
    private String number;
    private String neighborhood;
    private String city;
    private String state;
    private String complement;
    private String phone;
    private String cellphone;
    private String image;

    private Boolean active;

    public ClientFullDTO(Client client) {
        this.id = client.getId();
        this.socialName = client.getSocialName();
        this.tradeName = client.getTradeName();
        this.clientType = client.getClientType();
        this.cnpjCpf = client.getCnpjCpf();
        this.inspectionInfo = client.getInspectionInfo();
        this.cep = client.getCep();
        this.address = client.getAddress();
        this.number = client.getNumber();
        this.neighborhood = client.getNeighborhood();
        this.city = client.getCity();
        this.state = client.getState();
        this.complement = client.getComplement();
        this.phone = client.getPhone();
        this.cellphone = client.getCellphone();
        this.image = client.getImage();
        this.active = client.getActive();
    }

    public static ClientFullDTO ofEntity(Client client) {
        return new ClientFullDTO(client);
    }

    public static List<ClientFullDTO> ofEntities(List<Client> clients) {
        return clients.stream().map(ClientFullDTO::new).collect(Collectors.toList());
    }

}
