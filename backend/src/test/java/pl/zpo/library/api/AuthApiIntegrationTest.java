package pl.zpo.library.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import pl.zpo.library.TestcontainersConfiguration;
import pl.zpo.library.model.Librarian;
import pl.zpo.library.repository.UserRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// caly przeplyw rejestracja -> logowanie -> dostep do zasobow wg roli, na prawdziwym postgresie
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registerThenLoginThenAccessOwnProfile() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "nowy@example.com", "password": "sekret123", "firstName": "Jan",
                         "lastName": "Kowalski", "cardNumber": "CARD-100"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("READER"))
                .andExpect(jsonPath("$.cardNumber").value("CARD-100"))
                .andExpect(jsonPath("$.employeeId").doesNotExist());

        String token = login("nowy@example.com", "sekret123");

        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nowy@example.com"))
                .andExpect(jsonPath("$.firstName").value("Jan"));
    }

    @Test
    void sameEmailTwiceIsRejected() throws Exception {
        register("jan2@example.com", "CARD-200");
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "jan2@example.com", "password": "innehaslo", "firstName": "Adam",
                         "lastName": "Nowak", "cardNumber": "CARD-201"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));
    }

    @Test
    void sameCardNumberTwiceIsRejected() throws Exception {
        register("jan3@example.com", "CARD-300");
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "inny@example.com", "password": "innehaslo", "firstName": "Adam",
                         "lastName": "Nowak", "cardNumber": "CARD-300"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CARD_NUMBER_TAKEN"));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        register("jan4@example.com", "CARD-400");
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "jan4@example.com", "password": "zlehaslo"}
                        """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void unknownEmailGivesSameErrorAsWrongPassword() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "nikt-taki@example.com", "password": "cokolwiek"}
                        """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void blockedAccountCannotLogIn() throws Exception {
        register("zablokowany@example.com", "CARD-500");
        var user = userRepository.findByEmailIgnoreCase("zablokowany@example.com").orElseThrow();
        user.block();
        userRepository.save(user);

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "zablokowany@example.com", "password": "sekret123"}
                        """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCOUNT_BLOCKED"));
    }

    @Test
    void readerCannotManageCatalogButLibrarianCan() throws Exception {
        register("czytelnik@example.com", "CARD-600");
        String readerToken = login("czytelnik@example.com", "sekret123");

        mvc.perform(post("/api/categories").header("Authorization", "Bearer " + readerToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\": \"Testowa\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCESS_DENIED"))
                // polskie znaki w bledach z security filter chain tez musza wyjsc w utf-8
                .andExpect(jsonPath("$.message").value("Nie masz uprawnień do wykonania tej operacji."));

        var librarian = userRepository.save(new Librarian("bibliotekarz-auth@example.com",
                passwordEncoder.encode("bibliotekarz1"), "Ewa", "Nowak", "EMP-900"));
        String librarianToken = login(librarian.getEmail(), "bibliotekarz1");

        mvc.perform(post("/api/categories").header("Authorization", "Bearer " + librarianToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\": \"Testowa\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void catalogIsPublicWithoutAnyToken() throws Exception {
        mvc.perform(get("/api/items")).andExpect(status().isOk());
    }

    @Test
    void protectedEndpointWithoutTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void garbageTokenIsTreatedAsUnauthenticated() throws Exception {
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer to-nie-jest-token"))
                .andExpect(status().isUnauthorized());
    }

    private void register(String email, String cardNumber) throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "%s", "password": "sekret123", "firstName": "Jan",
                         "lastName": "Kowalski", "cardNumber": "%s"}
                        """.formatted(email, cardNumber)))
                .andExpect(status().isCreated());
    }

    private String login(String email, String password) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "%s", "password": "%s"}
                        """.formatted(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }
}
