package br.com.thinkproject.ged.infra.mail;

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
}
