package br.com.qualyvet.ged.news;

import java.util.ArrayList;
import java.util.List;
import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NewsParams {

    @NotBlank
    private String title;

    private String description;

    private List<Long> clients = new ArrayList<>();

}
