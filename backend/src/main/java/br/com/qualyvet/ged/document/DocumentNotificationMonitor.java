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

    @Scheduled(cron = "0 */15 * ? * *")
    void notifyByEmailWithSummaryOfAllFiles() {
        List<Client> clients = clientService.filter(new ClientFilter());
        for (Client client : clients) {
            List<User> users = userService.filterByClient(client.getId());
            for (User user : users) {
                List<Document> documentsList = documentService.filterByClient(client.getId());
                List<DocumentEmailParams> documentEmailParamsList = new ArrayList<>();

                for (Document document : documentsList) {
                    CategoryBasicDTO categoryDTO = new CategoryBasicDTO(document.getCategory());
                    List<DocumentFile> documentFiles = documentFileService
                        .filterByDocumentAndNotifiedNullAndUploadAfterCreated(document.getId(), user.getCreatedAt())
                        .stream()
                        .filter(df -> !df.getNotifiedList().stream().map(n -> n.getUserId())
                            .collect(Collectors.toList()).contains(user.getId()))
                        .collect(Collectors.toList());

                    if (!documentFiles.isEmpty()) {
                        String token = tokenIssuer.issueForLogin(user, true);
                        String link = String.format("%s/collection?token=%s&documentId=%s",
                            painelUrl, token, document.getId());

                        documentEmailParamsList.add(
                            new DocumentEmailParams(categoryDTO.getDirectoryHierarchy() +
                                document.getName(), documentFiles.size(), link));

                        for (DocumentFile documentFile : documentFiles) {
                            documentFileNotifiedService.create(documentFile, user);
                        }
                    }
                }

                if (!documentEmailParamsList.isEmpty()) {
                    LOG.info("Notificando arquivos para o email: " + user.getEmail());
                    emailService.sendEmailWithSummaryOfAllFiles(user.getEmail(), documentEmailParamsList);
                }
            }
        }
    }

    @Scheduled(cron = "0 */15 * ? * *")
    void markAsNotifiedFiles() {
        List<DocumentFile> documentFiles = documentFileService.filterByNotNotified();

        for (DocumentFile documentFile : documentFiles) {
            if (!documentFile.getDocument().getClient().getUsers().isEmpty()
                && !documentFile.getNotifiedList().isEmpty()) {

                List<Long> usersNotified = documentFile.getNotifiedList()
                    .stream().map(u -> u.getUserId()).collect(Collectors.toList());
                List<Long> allUsersDocument = documentFile.getDocument().getClient()
                    .getUsers().stream()
                    .filter(uc -> uc.getUser().getCreatedAt().isBefore(documentFile.getUploadedAt()))
                    .map(uc -> uc.getUser().getId()).collect(Collectors.toList());
                Boolean allNotified = true;

                for (Long userDocument : allUsersDocument) {
                    if (!usersNotified.contains(userDocument)) {
                        allNotified = false;
                    }
                }

                if (allNotified) {
                    documentFile.setNotifiedAt(LocalDateTime.now());
                }

            } else if (documentFile.getDocument().getClient().getUsers().isEmpty()) {
                documentFile.setNotifiedAt(LocalDateTime.now());
            }

            documentFileService.persist(documentFile);
        }
    }

    @Scheduled(cron = "0 0 8 ? * *")
    void notifyByEmailWithSummaryOfDocumentsThatHaveNotBeenViewed() {
        List<Client> clients = clientService.filter(new ClientFilter());
        for (Client client : clients) {
            List<User> users = userService.filterByClient(client.getId());
            for (User user : users) {
                List<Document> documentsList = documentService.filterByClient(client.getId());
                List<DocumentEmailParams> documentEmailParamsList = new ArrayList<>();

                for (Document document : documentsList) {
                    CategoryBasicDTO categoryDTO = new CategoryBasicDTO(document.getCategory());
                    List<DocumentFile> documentFiles = documentFileService
                        .filterByDocumentAndNotClicked(document.getId(), user.getCreatedAt());

                    if (!documentFiles.isEmpty()) {
                        String token = tokenIssuer.issueForLogin(user, true);
                        String link = String.format("%s/collection?token=%s&documentId=%s",
                            painelUrl, token, document.getId());

                        documentEmailParamsList.add(
                            new DocumentEmailParams(categoryDTO.getDirectoryHierarchy() +
                                document.getName(), documentFiles.size(), link));
                    }
                }

                if (!documentEmailParamsList.isEmpty()) {
                    LOG.info("Notificando arquivos não visualizados para o email: " + user.getEmail());
                    emailService.sendEmailWithSummaryOfAllFiles(user.getEmail(), documentEmailParamsList);
                }
            }
        }
    }

}
