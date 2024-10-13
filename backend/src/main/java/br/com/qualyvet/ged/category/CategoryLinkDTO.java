package br.com.qualyvet.ged.category;

import lombok.Getter;

@Getter
public class CategoryLinkDTO {

    public String link;
    
    public CategoryLinkDTO(String link) {
        this.link = link;
    }
}
