package br.com.qualyvet.ged.document;

import br.com.qualyvet.ged.client.Client;
import br.com.qualyvet.ged.client.ClientFilter;
import br.com.qualyvet.ged.client.ClientService;
import br.com.qualyvet.ged.document.file.DocumentFile;
import br.com.qualyvet.ged.document.file.DocumentFileService;
import br.com.qualyvet.ged.document.file.clicked.DocumentFileClicked;
import br.com.qualyvet.ged.document.file.clicked.DocumentFileClickedService;
import br.com.qualyvet.ged.document.file.notified.DocumentFileNotified;
import br.com.qualyvet.ged.document.file.notified.DocumentFileNotifiedService;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserFilter;
import br.com.qualyvet.ged.user.UserService;
import io.quarkus.scheduler.Scheduled;
import java.util.List;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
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

    @Scheduled(every = "60s")
    void notifyByEmailWithSummaryOfAllFiles() {
        List<Client> clients = clientService.filter(new ClientFilter());

        for (Client client : clients) {
            System.out.println("Cliente: " + client.getSocialName());
            List<Document> documentsList = documentService.filterByClient(client.getId());
            System.out.println(documentsList.size() + " documentos do cliente");

            for (Document document : documentsList) {
                System.out.println("id client" + document.getClient().getId());
                List<User> users = userService.filterByClient(document.getClient().getId());
                System.out.println(users.size() + " Usuarios");
                for (User user : users) {
                    System.out.println("User: " + user.getName());

                    List<DocumentFile> documentFiles = documentFileService
                        .filterByDocumentAndNotifiedNullAndUploadAfterCreated(document.getId(), user.getCreatedAt())
                        .stream()
                        .filter(df -> !df.getNotifiedList().stream().map(n -> n.getUserId())
                            .collect(Collectors.toList()).contains(user.getId()))
                        .collect(Collectors.toList());

                    System.out.println(documentFiles.size() + " Arquivos");
                    for (DocumentFile documentFile : documentFiles) {
                        System.out.println(documentFile.getFile().getName());
                         documentFileNotifiedService.create(documentFile, user);
                    }
                }
            }
        }

    }

}
