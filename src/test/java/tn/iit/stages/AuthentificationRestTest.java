package tn.iit.stages;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.repository.CompteRepository;
import tn.iit.stages.repository.EtudiantRepository;

@SpringBootTest
@Transactional
class AuthentificationRestTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private EtudiantRepository etudiants;

    @Autowired
    private CompteRepository comptes;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void inscriptionPuisConnexionRetourneLeRoleDetermineParLeProfil() throws Exception {
        Etudiant etudiant = creerEtudiant("auth-etudiant@test.tn");
        Cookie cookie = csrfCookie();

        mockMvc.perform(post("/api/auth/register")
                        .cookie(cookie)
                        .header("X-XSRF-TOKEN", cookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"auth-etudiant@test.tn","motDePasse":"MotDePasseTest2026"}
                                """))
                .andExpect(status().isCreated());

        var compte = comptes.findByEmailIgnoreCase(etudiant.getEmail()).orElseThrow();
        org.junit.jupiter.api.Assertions.assertNotEquals("MotDePasseTest2026", compte.getMotDePasse());

        MockHttpSession session = connecter(etudiant.getEmail(), "MotDePasseTest2026");
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ETUDIANT"))
                .andExpect(jsonPath("$.profilId").value(etudiant.getId()));
    }

    @Test
    void refuseUnMotDePasseIncorrect() throws Exception {
        Etudiant etudiant = creerEtudiant("bad-password@test.tn");
        inscrire(etudiant.getEmail(), "MotDePasseTest2026");
        Cookie cookie = csrfCookie();
        mockMvc.perform(post("/api/auth/login")
                        .cookie(cookie)
                        .header("X-XSRF-TOKEN", cookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"bad-password@test.tn","motDePasse":"mauvais-mot-de-passe"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void apiPriveeSansSessionRetourne401AvecMessage() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void unEtudiantNePeutPasAccederAuxFonctionsAdmin() throws Exception {
        Etudiant etudiant = creerEtudiant("forbidden-admin@test.tn");
        inscrire(etudiant.getEmail(), "MotDePasseTest2026");
        MockHttpSession session = connecter(etudiant.getEmail(), "MotDePasseTest2026");

        mockMvc.perform(get("/api/admin/etudiants").session(session))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void refuseLInscriptionSansProfilPrealablementCree() throws Exception {
        Cookie cookie = csrfCookie();
        mockMvc.perform(post("/api/auth/register")
                        .cookie(cookie)
                        .header("X-XSRF-TOKEN", cookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"absent@test.tn","motDePasse":"MotDePasseTest2026"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    private Etudiant creerEtudiant(String email) {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom("Profil étudiant");
        etudiant.setEmail(email);
        etudiant.setClasse("GL3");
        return etudiants.save(etudiant);
    }

    private void inscrire(String email, String password) throws Exception {
        Cookie cookie = csrfCookie();
        mockMvc.perform(post("/api/auth/register")
                        .cookie(cookie)
                        .header("X-XSRF-TOKEN", cookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"motDePasse\":\"" + password + "\"}"))
                .andExpect(status().isCreated());
    }

    private MockHttpSession connecter(String email, String password) throws Exception {
        Cookie cookie = csrfCookie();
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .cookie(cookie)
                        .header("X-XSRF-TOKEN", cookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"motDePasse\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private Cookie csrfCookie() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        Cookie cookie = result.getResponse().getCookie("XSRF-TOKEN");
        if (cookie == null) {
            throw new AssertionError("Le endpoint CSRF doit renvoyer le cookie XSRF-TOKEN");
        }
        return cookie;
    }
}
