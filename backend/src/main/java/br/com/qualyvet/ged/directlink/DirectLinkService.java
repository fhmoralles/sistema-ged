package br.com.qualyvet.ged.directlink;

import br.com.qualyvet.ged.auth.TokenIssuer;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import java.util.ArrayList;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
@Transactional
public class DirectLinkService {

    public static List<String> links = new ArrayList<String>();

    @ConfigProperty(name = "painel.url")
    String painelUrl;
    
    @Inject
    TokenIssuer tokenIssuer;

    public DirectLinkDTO tokenValidate(String token) {
        String dados = tokenIssuer.validateAndGetSubjectEmail(token);
        System.out.println(dados);
        if (links.contains(token)) {
            //links.remove(token);
            return new DirectLinkDTO(dados.split("&")[0], dados.split("&")[1]);
        } else {
            throw new BusinessException("Token Inválido!!!");
        }
    }

    public DirectLinkDTO tokenGenerate(String tipo, String id) {
        String token = tokenIssuer.issueForDirectLink(tipo, id);
        links.add(token);
        return new DirectLinkDTO(painelUrl + "/direct-link?token=" + token);
    }
    
}
