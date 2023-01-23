package br.com.thinkproject.ged.user.client;

import br.com.thinkproject.ged.client.Client;
import javax.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class UserClientParams {

    @NotNull
    private Long id;

    @NotNull
    private Client client;

    @Deprecated
    public UserClientParams() {
        // only for REST
    }

    public UserClientParams(Client client) {
        this.client = client;
    }
}
