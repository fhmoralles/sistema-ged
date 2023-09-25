package br.com.qualyvet.ged.infra.mail;

import br.com.qualyvet.ged.document.DocumentEmailParams;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import org.jboss.logging.Logger;

@ApplicationScoped
public class EmailService {

    private static final Logger LOG = Logger.getLogger(EmailService.class);
    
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
        if (email != null) {
            mailer.send(Mail.withHtml(email, title, content));
        }
    }

    public void sendEmailWithSummaryOfAllFiles(
            String title, String email, List<DocumentEmailParams> documentEmailParamsList) {
        LOG.info("title: " + title + " -- email: " + email + " -- documentEmailParamsList: " + documentEmailParamsList);
        String content = emailContentService.createEmailWithSummaryOfAllFiles(documentEmailParamsList);
        this.sendEmail(email, title, content);
    }
}
