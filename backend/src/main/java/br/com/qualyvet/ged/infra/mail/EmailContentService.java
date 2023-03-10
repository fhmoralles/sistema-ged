package br.com.qualyvet.ged.infra.mail;

import br.com.qualyvet.ged.document.DocumentEmailParams;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class EmailContentService {

    @ConfigProperty(name = "painel.url")
    String painelUrl;

    public String createEmailPasswordContent(String token) {
        return "<p>Olá,</p><br>" +
            "<p>Recebemos uma solicitação para redefinir a senha da sua conta. " +
            "Clique no link para criar uma nova senha para o seu usuário.</p>" +
            String.format("%s/password-reset?token=%s", painelUrl, token) + "<br> <br>" +
            "<p>Se a opção anterior não funcionou, copie e cole o link abaixo no seu navegador.</p><br>" +
            "<p>Se você não fez isso, simplesmente ignore esse e-mail.</p>";
    }

    public String createEmailWithSummaryOfAllFiles(List<DocumentEmailParams> documentEmailParamsList) {
        return "<p>Olá,</p><br>" +
            "<p>Logo abaixo estão todos os arquivos criado recentemente.</p><br>" +

            "<table border=\"1\">" +
            "<tr>" +
            "<th> Documento </th>" +
            "<th> Arquivos </th>" +
            "<th> Link </th>" +
            "</tr>" +
            createListSummary(documentEmailParamsList) +
            "</table>"
            ;
    }

    public String createListSummary(List<DocumentEmailParams> documentEmailParamsList) {
        String strLetData = "";

        for (DocumentEmailParams documentEmailParams : documentEmailParamsList) {
            strLetData += "<tr><td>" + documentEmailParams.getDirDocument() + "</td>";
            strLetData += "<td>" + documentEmailParams.getFilesAmount() + "</td>";
            strLetData += "<td> <a href=\""+ documentEmailParams.getLink() +"\"> Acesso. </td></tr>";
        }

        return strLetData;
    }
}
