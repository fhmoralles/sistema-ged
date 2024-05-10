package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.auth.TokenIssuer;
import br.com.qualyvet.ged.category.CategoryBasicDTO;
import br.com.qualyvet.ged.client.Client;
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
import java.time.LocalDateTime;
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
public class DocumentUploadedScheduler {

    private static final Logger LOG = Logger.getLogger(DocumentUploadedScheduler.class);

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
    
    @Scheduled(cron = "{cron.expr.uploaded}")
    void notifyUploaded() {

        List<DocumentFile> documentFilesForClients = documentFileService.filterUploadedAndNotNotifiedwithClient();
        List<Client> clients = extractedClients(documentFilesForClients);

        for (Client client : clients) {
            Boolean allNotified = true;
            List<Document> documentsClientList = extractedDocumentsClientList(documentFilesForClients, client);
            List<User> usersClientList = extractedUsersClientList(client);

            for (User user : usersClientList) {
                List<DocumentEmailParams> documentEmailParamsList = new ArrayList<>();
                for (Document document : documentsClientList) {

                    List<DocumentFile> documentFilesNotNotifiedToUser = documentFilesForClients
                        .stream()
                        .filter(dfFilter ->
                            dfFilter.getDocument().equals(document)
                            && !dfFilter.getNotifiedList().stream()
                                .map(n -> n.getUser().getId())
                                .collect(Collectors.toList()).contains(user.getId()))
                        .collect(Collectors.toList());

                    if (!documentFilesNotNotifiedToUser.isEmpty()) {
                        allNotified = false;
                        String token = tokenIssuer.issueForLogin(user, true);
                        String link = String.format("%s/collection?token=%s&documentId=%s",
                            painelUrl, token, document.getId());

                        CategoryBasicDTO categoryDTO = new CategoryBasicDTO(document.getCategory());
                        documentEmailParamsList.add(
                            new DocumentEmailParams(categoryDTO.getDirectoryHierarchy() +
                                document.getName(), documentFilesNotNotifiedToUser.size(), link));

                        for (DocumentFile documentFile : documentFilesNotNotifiedToUser) {
                            documentFileNotifiedService.create(documentFile, user);
                        }
                    }

                }

                if (!documentEmailParamsList.isEmpty()) {

                    new Thread(new Runnable() {
                        
                        @Override
                        public void run() {
                            // TODO Auto-generated method stub
                            emailService.sendEmailWithSummaryOfAllFiles(
                                    "Arquvivos novos", user, documentEmailParamsList);
                        }
                    }).start();

                    new Thread(new Runnable() {
                        
                        @Override
                        public void run() {
                            // TODO Auto-generated method stub
                            String content = emailContentService
                                    .createEmailWithSummaryOfAllFiles(documentEmailParamsList);
                            notificationService.createFromScheduler(
                                    new NotificationParams(
                                            "Arquvivos novos", content, NotificationType.UPLOADED,user.getId()));
                        }
                    }).start();
                }
            }

            if (allNotified) {
                List<DocumentFile> documentsListAllNotified = documentFilesForClients.stream()
                        .filter(dfFilter -> dfFilter.getDocument().getClient().equals(client))
                        .collect(Collectors.toList());

                for (DocumentFile documentFile : documentsListAllNotified) {
                    documentFile.setNotifiedAt(LocalDateTime.now());
                    documentFileService.merge(documentFile);
                }
            }

        }
    }

    private List<Client> extractedClients(List<DocumentFile> documentFilesForClients) {
        List<Client> clients = documentFilesForClients
                .stream()
                .filter(dfFilter -> dfFilter.getDocument().getClient().getActive() 
                    && !dfFilter.getDocument().getClient().getUsers().isEmpty())
                .map(dfMap -> dfMap.getDocument().getClient())
                .collect(Collectors.toSet())
                .stream()
                .collect(Collectors.toList());
        return clients;
    }

    private List<User> extractedUsersClientList(Client client) {
        List<User> usersClientList = client.getUsers().stream()
                .filter(userMap -> userMap.getUser().getType() == UserType.CLIENT
                    && userMap.getUser().getActive())
                .map(userMap -> userMap.getUser())
                .collect(Collectors.toList());
        return usersClientList;
    }

    private List<Document> extractedDocumentsClientList(List<DocumentFile> documentFilesForClients, Client client) {
        List<Document> documentsClientList = documentFilesForClients.stream()
                .filter(dfFilter -> dfFilter.getDocument().getClient().getId().equals(client.getId()))
                .map(dfMap -> dfMap.getDocument())
                .collect(Collectors.toSet())
                .stream()
                .collect(Collectors.toList());
        return documentsClientList;
    }

}
