package tn.iit.stages.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tn.iit.stages.service.CompteService;

@Configuration
public class AdminAccountInitializer {

    @Bean
    ApplicationRunner createAdminAccount(
            CompteService comptes,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.password:}") String password) {
        return args -> comptes.provisionnerAdministrateur(email, password);
    }
}
