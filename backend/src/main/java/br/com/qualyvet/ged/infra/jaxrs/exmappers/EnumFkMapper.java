package br.com.qualyvet.ged.infra.jaxrs.exmappers;

public enum EnumFkMapper {

    FK_DOCUMENT_FILE_CLICKED_DOCUMENT_FILE_ID("fk_document_file_clicked_document_file_id",
             "Existem visualizações para o(s) arquivo(s)!"),
    FK_DOCUMENT_FILE_CLICKED_USER_ID("fk_document_file_clicked_user_id",
             "Usuário referenciado em documentos visualizados!"),
    FK_DOCUMENT_FILE_NOTIFIED_DOCUMENT_FILE_ID("fk_document_file_notified_document_file_id",
             "Existem notificações para o(s) arquivo(s)!"),
    FK_DOCUMENT_FILE_NOTIFIED_USER_ID("fk_document_file_notified_user_id",
            "Usuário referenciado em documentos notificados!"),

    FK_DOCUMENT_FILE_DOCUMENT_ID("fk_document_file_document_id", "Arquivo referenciado por doucmento(FD)!"),
    FK_DOCUMENT_FILE_FILE_ID("fk_document_file_file_id", "Arquivo referenciado por doucmento(FF)!"),

    FK_DOCUMENT_COMMENT_CREATOR_ID("fk_document_comment_creator_id", "Usuário possui comentários no documento!"), 
    FK_DOCUMENT_COMMENT_DOCUMENT_ID("fk_document_comment_document_id", "Documento possui comentários!");
    

    private String key;
    private String value;

    EnumFkMapper(String key, String value) {
        this.key = key;
        this.value = value;
    }

    EnumFkMapper(String key, EnumFkMapper value) {
        this.key = key;
        this.value = value.getValue();
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
