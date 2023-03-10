package br.com.qualyvet.ged.document;

import lombok.Data;

@Data
public class DocumentEmailParams {

    private String dirDocument;

    private Integer filesAmount;

    private String link;

    public DocumentEmailParams(String dirDocument, Integer filesAmount, String link) {
        this.dirDocument = dirDocument;
        this.filesAmount = filesAmount;
        this.link = link;
    }
}
