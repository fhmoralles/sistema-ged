package br.com.qualyvet.ged.news.read;

import br.com.qualyvet.ged.user.User;
import javax.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class NewsReadParams {

    @NotNull
    private Long id;

    @NotNull
    private User user;

    public NewsReadParams(User user) {
        this.user = user;
    }
}
