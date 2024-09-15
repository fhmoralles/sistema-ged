package br.com.qualyvet.ged.directlink;

import lombok.Getter;

@Getter
public class DirectLinkDTO {

    public String type;
    
    public String id;

    public String link;

    public DirectLinkDTO(String link) {
        super();
        this.link = link;
    }

    public DirectLinkDTO() {
        super();
    }

    public DirectLinkDTO(String type, String id) {
        super();
        this.type = type;
        this.id = id;
    }

}
