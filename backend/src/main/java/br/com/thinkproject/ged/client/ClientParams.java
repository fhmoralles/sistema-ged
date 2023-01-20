package br.com.thinkproject.ged.client;

import br.com.thinkproject.ged.infra.jaxrs.upload.ByteArrayFile;
import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ClientParams {

    @NotBlank
    private String socialName;
    @NotBlank
    private String tradeName;
    private ClientType clientType;
    @NotBlank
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

    @JsonIgnore
    private ByteArrayFile imageFile;

}
