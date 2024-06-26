package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.auth.TokenIssuer;
import br.com.qualyvet.ged.category.CategoryBasicDTO;
import br.com.qualyvet.ged.client.Client;
import br.com.qualyvet.ged.client.ClientFilter;
import br.com.qualyvet.ged.client.ClientService;
import br.com.qualyvet.ged.document.file.DocumentFile;
import br.com.qualyvet.ged.document.file.DocumentFileService;
import br.com.qualyvet.ged.document.file.notified.DocumentFileNotifiedService;
import br.com.qualyvet.ged.infra.mail.EmailContentService;
import br.com.qualyvet.ged.infra.mail.EmailService;
import br.com.qualyvet.ged.notification.NotificationParams;
import br.com.qualyvet.ged.notification.NotificationService;
import br.com.qualyvet.ged.notification.NotificationType;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserService;
import br.com.qualyvet.ged.user.UserType;
import io.quarkus.scheduler.Scheduled;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

@ApplicationScoped
@Transactional
public class DocumentSummaryScheduler {

    private static final Logger LOG = Logger.getLogger(DocumentSummaryScheduler.class);

    @Inject
    ClientService clientService;

    @Inject
    UserService userService;

    @Inject
    DocumentService documentService;

    @Inject
    DocumentFileService documentFileService;

    @Inject
    DocumentFileNotifiedService documentFileNotifiedService;

    @Inject
    TokenIssuer tokenIssuer;

    @ConfigProperty(name = "painel.url")
    String painelUrl;

    @Inject
    EmailService emailService;

    @Inject
    EmailContentService emailContentService;

    @Inject
    NotificationService notificationService;

    @Scheduled(cron = "{cron.expr.summary}")
    void notifySummary() {
        List<Client> clients = clientService.filter(new ClientFilter());
        clients = clients.stream().filter(clientFilter -> 
            clientFilter.getActive()).collect(Collectors.toList());
        for (Client client : clients) {
            List<User> users = client.getUsers().stream()
                    .filter(userMap -> userMap.getUser().getType() == UserType.CLIENT
                            && userMap.getUser().getActive())
                    .map(userMap -> userMap.getUser())
                    .collect(Collectors.toList());

            List<Document> documentsList = documentService.filterByClient(client.getId());
            documentsList = documentsList
                    .stream()
                    .filter(document -> document.getNotNotifySummary() != null
                        && !document.getNotNotifySummary()).collect(Collectors.toList());

            for (User user : users) {
                List<DocumentEmailParams> documentEmailParamsList = new ArrayList<>();
                for (Document document : documentsList) {
                    List<DocumentFile> documentFiles = documentFileService.filterByDocument(document.getId())
                            .stream()
                            .filter(dfFilter ->
                                !dfFilter.getClicksList().stream()
                                    .map(n -> n.getUser().getId())
                                    .collect(Collectors.toList()).contains(user.getId()))
                            .collect(Collectors.toList());

                    if (!documentFiles.isEmpty()) {
                        String token = tokenIssuer.issueForLogin(user, true);
                        String link = String.format("%s/collection?token=%s&documentId=%s",
                            painelUrl, token, document.getId());

                        CategoryBasicDTO categoryDTO = new CategoryBasicDTO(document.getCategory());
                        documentEmailParamsList.add(
                            new DocumentEmailParams(categoryDTO.getDirectoryHierarchy() +
                                document.getName(), documentFiles.size(), link));
                    }
                }

                if (!documentEmailParamsList.isEmpty()) {
                    LOG.info("Notificando arquivos não visualizados para o email: " + user.getEmail());

                    new Thread(new Runnable() {
                        
                        @Override
                        public void run() {
                            // TODO Auto-generated method stub
                            emailService.sendEmailWithSummaryOfAllFiles(
                                    "Arquivos não visualizados", user, documentEmailParamsList);
                        }
                    }).start();
                    
                    new Thread(new Runnable() {
                        
                        @Override
                        public void run() {
                            // TODO Auto-generated method stub
                            String content = emailContentService
                                    .createEmailWithSummaryOfAllFiles(documentEmailParamsList);
                            notificationService.createFromScheduler(new NotificationParams("Arquivos não visualizados", 
                                    content, 
                                    NotificationType.SUMMARY,user.getId()));
                        }
                    }).start();
                }
            }
        }

    }

}
