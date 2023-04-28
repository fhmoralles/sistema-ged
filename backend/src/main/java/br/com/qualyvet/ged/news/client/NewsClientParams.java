package br.com.qualyvet.ged.news.client;

import br.com.qualyvet.ged.client.Client;
import javax.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class NewsClientParams {

    @NotNull
    private Long id;

    @NotNull
    private Client client;

    public NewsClientParams(Client client) {
        this.client = client;
    }
}
