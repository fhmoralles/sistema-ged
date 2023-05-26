package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.auth.TokenIssuer;
import br.com.qualyvet.ged.category.CategoryBasicDTO;
import br.com.qualyvet.ged.client.Client;
import br.com.qualyvet.ged.client.ClientFilter;
import br.com.qualyvet.ged.client.ClientService;
import br.com.qualyvet.ged.document.file.DocumentFile;
import br.com.qualyvet.ged.document.file.DocumentFileService;
import br.com.qualyvet.ged.document.file.notified.DocumentFileNotifiedService;
import br.com.qualyvet.ged.infra.mail.EmailService;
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
public class DocumentNotificationMonitor {

    private static final Logger LOG = Logger.getLogger(DocumentNotificationMonitor.class);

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

    @Scheduled(cron = "{cron.expr.uploaded}")
    void notifyUploaed() {

        List<DocumentFile> documentFilesForClients = documentFileService.filterUploadedAndNotNotifiedwithClient();
        LOG.info("documentFilesForClients: " + documentFilesForClients.size());
        List<Client> clients = documentFilesForClients
                .stream()
                .filter(dfFilter -> !dfFilter.getDocument().getClient().getUsers().isEmpty())
                .map(dfMap -> dfMap.getDocument().getClient())
                .collect(Collectors.toSet())
                .stream()
                .collect(Collectors.toList());

        for (Client client : clients) {
            LOG.info("client.getId(): " + client.getId());
            Boolean allNotified = true;
            
            List<Document> documentsClientList = documentFilesForClients.stream()
                    .filter(dfFilter -> dfFilter.getDocument().getClient().equals(client))
                    .map(dfMap -> dfMap.getDocument())
                    .collect(Collectors.toSet())
                    .stream()
                    .collect(Collectors.toList());
            
            List<User> usersClientList = client.getUsers().stream()
                    .filter(userMap -> userMap.getUser().getType() == UserType.CLIENT)
                    .map(userMap -> userMap.getUser())
                    .collect(Collectors.toList());
            
            for (User user : usersClientList) {
                LOG.info("user.getId(): " + user.getId());

                List<DocumentEmailParams> documentEmailParamsList = new ArrayList<>();
                for (Document document : documentsClientList) {
                    LOG.info("document.getId(): " + document.getId());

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
                    LOG.info("Notificando arquivos para o email: " + user.getEmail());
                    emailService.sendEmailWithSummaryOfAllFiles(
                            "Arquvivos novos", user.getEmail(), documentEmailParamsList);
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

    @Scheduled(cron = "{cron.expr.summary}")
    void notifySummary() {
        LOG.info("notifySummary");

        List<Client> clients = clientService.filter(new ClientFilter());
        for (Client client : clients) {
            List<User> users = client.getUsers().stream()
                    .filter(userMap -> userMap.getUser().getType() == UserType.CLIENT)
                    .map(userMap -> userMap.getUser())
                    .collect(Collectors.toList());
            
            List<Document> documentsList = documentService.filterByClient(client.getId());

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
                    emailService.sendEmailWithSummaryOfAllFiles(
                            "Arquivos não visualizados", user.getEmail(), documentEmailParamsList);
                }
            }
        }

    }

}
