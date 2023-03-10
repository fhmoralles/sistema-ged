package br.com.qualyvet.ged.infra.mail;

import br.com.qualyvet.ged.document.DocumentEmailParams;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EmailService {

    @Inject
    EmailContentService emailContentService;

    @Inject
    Mailer mailer;

    public void sendPasswordRequestEmail(String email, String token) {
        String title = "Recuperação de Senha";
        String content = emailContentService.createEmailPasswordContent(token);

        this.sendEmail(email, title, content);
    }

    private void sendEmail(String email, String title, String content) {
        System.out.printf("sending email to %s%n", email);
        if (email != null) {
            mailer.send(Mail.withHtml(email, title, content));
        }
    }
    public void sendEmailWithSummaryOfAllFiles(String email, List<DocumentEmailParams> documentEmailParamsList) {
        String title = "Resumo de todos os arquivos";
        String content = emailContentService.createEmailWithSummaryOfAllFiles(documentEmailParamsList);

        this.sendEmail(email, title, content);
    }


}
