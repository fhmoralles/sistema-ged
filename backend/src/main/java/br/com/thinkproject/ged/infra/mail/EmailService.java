package br.com.thinkproject.ged.infra.mail;

import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EmailService {

    @Inject
    EmailContentService emailContentService;

    @Inject
    Mailer mailer;

    public void sendPasswordRequestEmail(String email, String token) {
        String title = "Recuperação de Senha”";
        String content = emailContentService.createEmailPasswordContent(token);

        this.sendEmail(email, title, content);
    }

    private void sendEmail(String email, String title, String content) {
        System.out.printf("sending email to %s%n", email);
        if (email != null) {
            mailer.send(Mail.withHtml(email, title, content));
        }
    }
}
