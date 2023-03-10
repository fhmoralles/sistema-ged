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

    @Scheduled(every = "60s")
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
                        String link = String.format("%s/collection?token=%s&documentId=%s", painelUrl, token, document.getId());

                        System.out.println(categoryDTO.getDirectoryHierarchy() + document.getName());
                        System.out.println(documentFiles.size() + " Arquivos");
                        System.out.println(link + " link");

                        documentEmailParamsList.add(
                            new DocumentEmailParams(categoryDTO.getDirectoryHierarchy() +
                                document.getName(), documentFiles.size(), link));

                        for (DocumentFile documentFile : documentFiles) {
                            System.out.println(documentFile.getFile().getName());
                            documentFileNotifiedService.create(documentFile, user);
                        }
                    }
                }

                if (!documentEmailParamsList.isEmpty()) {
                    emailService.sendEmailWithSummaryOfAllFiles(user.getEmail(), documentEmailParamsList);
                }
            }
        }

    }

}
