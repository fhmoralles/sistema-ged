package br.com.thinkproject.ged.infra.mail;

import javax.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class EmailContentService {

    @ConfigProperty(name = "painel.url")
    String painelUrl;

}
