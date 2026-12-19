package pl.zpo.library.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import pl.zpo.library.TestcontainersConfiguration;
import pl.zpo.library.model.Librarian;
import pl.zpo.library.model.User;
import pl.zpo.library.repository.UserRepository;
import pl.zpo.library.security.JwtService;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// test calego przeplywu katalogu na prawdziwym postgresie (testcontainers):
// migracje flyway, mapowanie jpa, wyszukiwanie i reguly biznesowe
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CatalogApiIntegrationTest {

    private static final String LIBRARIAN_EMAIL = "librarian@catalog-test.local";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private String librarianToken;

    // zmiany w katalogu wymagaja teraz roli bibliotekarza, wiec zakladamy jedno konto na wszystkie testy
    @BeforeEach
    void seedLibrarian() {
        User librarian = userRepository.findByEmailIgnoreCase(LIBRARIAN_EMAIL)
                .orElseGet(() -> userRepository.save(new Librarian(LIBRARIAN_EMAIL,
                        passwordEncoder.encode("librarian1234"), "Jan", "Bibliotekarz", "EMP-001")));
        librarianToken = jwtService.generateToken(librarian.getId(), librarian.getEmail(), librarian.getRole());
    }

    @Test
    void fullCatalogFlow() throws Exception {
        long categoryId = createCategory("Fantastyka");

        // dodanie ksiazki z dwoma autorami
        long bookId = id(mvc.perform(asLibrarian(post("/api/items")).contentType(MediaType.APPLICATION_JSON).content("""
                        {"type": "BOOK", "title": "Dobry omen", "publicationYear": 1990,
                         "categoryId": %d, "isbn": "978-83-7578-063-5", "publisher": "Prószyński",
                         "pageCount": 400,
                         "authors": [{"firstName": "Terry", "lastName": "Pratchett"},
                                     {"firstName": "Neil", "lastName": "Gaiman"}]}
                        """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/items/")))
                .andExpect(jsonPath("$.type").value("BOOK"))
                .andExpect(jsonPath("$.loanPeriodDays").value(30))
                .andExpect(jsonPath("$.book.isbn").value("9788375780635"))
                .andExpect(jsonPath("$.book.authors", hasSize(2)))
                .andExpect(jsonPath("$.magazine").doesNotExist())
                .andReturn());

        // dodanie czasopisma
        long magazineId = id(mvc.perform(asLibrarian(post("/api/items")).contentType(MediaType.APPLICATION_JSON).content("""
                        {"type": "MAGAZINE", "title": "Nowa Fantastyka", "publicationYear": 2026,
                         "categoryId": %d, "issn": "0867-132X", "issueNumber": "2026/12"}
                        """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loanPeriodDays").value(14))
                .andExpect(jsonPath("$.magazine.issn").value("0867-132X"))
                .andReturn());

        // ten sam ISBN drugi raz: 409
        mvc.perform(asLibrarian(post("/api/items")).contentType(MediaType.APPLICATION_JSON).content("""
                        {"type": "BOOK", "title": "Duplikat", "categoryId": %d, "isbn": "9788375780635",
                         "authors": [{"firstName": "Terry", "lastName": "Pratchett"}]}
                        """.formatted(categoryId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ISBN_ALREADY_EXISTS"));

        // egzemplarze
        long copyId = id(addCopy(bookId, "INV-001").andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("AVAILABLE")).andReturn());
        addCopy(bookId, "INV-002").andExpect(status().isCreated());
        addCopy(magazineId, "INV-001").andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVENTORY_NUMBER_TAKEN"));

        mvc.perform(get("/api/items/{id}", bookId))
                .andExpect(jsonPath("$.totalCopies").value(2))
                .andExpect(jsonPath("$.availableCopies").value(2));

        // wyszukiwanie po tytule, autorze i ISBN
        mvc.perform(get("/api/items").param("query", "omen"))
                .andExpect(jsonPath("$.content[*].title", containsInAnyOrder("Dobry omen")));
        mvc.perform(get("/api/items").param("query", "gaiman"))
                .andExpect(jsonPath("$.content[0].id").value(bookId))
                .andExpect(jsonPath("$.content[0].authors", containsInAnyOrder("Terry Pratchett", "Neil Gaiman")));
        mvc.perform(get("/api/items").param("query", "9788375780635"))
                .andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/items").param("type", "MAGAZINE"))
                .andExpect(jsonPath("$.content[*].id", containsInAnyOrder((int) magazineId)));
        mvc.perform(get("/api/items").param("categoryId", String.valueOf(categoryId)).param("availableOnly", "true"))
                .andExpect(jsonPath("$.content[*].id", containsInAnyOrder((int) bookId)));

        // wycofanie egzemplarza: nie liczy sie juz do egzemplarzy w obiegu
        mvc.perform(asLibrarian(patch("/api/copies/{id}/withdraw", copyId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WITHDRAWN"));
        mvc.perform(asLibrarian(patch("/api/copies/{id}/withdraw", copyId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ILLEGAL_STATE_TRANSITION"));
        mvc.perform(get("/api/items/{id}", bookId))
                .andExpect(jsonPath("$.totalCopies").value(1))
                .andExpect(jsonPath("$.availableCopies").value(1));

        // edycja: zmiana tytulu i autorow
        mvc.perform(asLibrarian(put("/api/items/{id}", bookId)).contentType(MediaType.APPLICATION_JSON).content("""
                        {"type": "BOOK", "title": "Dobry omen (wyd. II)", "publicationYear": 2019,
                         "categoryId": %d, "isbn": "9788375780635",
                         "authors": [{"firstName": "Terry", "lastName": "Pratchett"}]}
                        """.formatted(categoryId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Dobry omen (wyd. II)"))
                .andExpect(jsonPath("$.book.authors", hasSize(1)));

        // zmiana typu pozycji jest zabroniona
        mvc.perform(asLibrarian(put("/api/items/{id}", magazineId)).contentType(MediaType.APPLICATION_JSON).content("""
                        {"type": "BOOK", "title": "X", "categoryId": %d, "isbn": "9780306406157",
                         "authors": [{"firstName": "A", "lastName": "B"}]}
                        """.formatted(categoryId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ITEM_TYPE_MISMATCH"));

        // usuniecie
        mvc.perform(asLibrarian(delete("/api/items/{id}", bookId))).andExpect(status().isNoContent());
        mvc.perform(get("/api/items/{id}", bookId)).andExpect(status().isNotFound());
        mvc.perform(get("/api/items/{id}/copies", bookId)).andExpect(status().isNotFound());
    }

    @Test
    void invalidIsbnChecksumIsRejected() throws Exception {
        long categoryId = createCategory("Informatyka");
        mvc.perform(asLibrarian(post("/api/items")).contentType(MediaType.APPLICATION_JSON).content("""
                        {"type": "BOOK", "title": "Zły ISBN", "categoryId": %d, "isbn": "9780306406158",
                         "authors": [{"firstName": "Jan", "lastName": "Kowalski"}]}
                        """.formatted(categoryId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ISBN"));
    }

    @Test
    void unknownCategoryAndDuplicateCategory() throws Exception {
        createCategory("Historia");
        mvc.perform(asLibrarian(post("/api/categories")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"historia\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CATEGORY_ALREADY_EXISTS"));

        mvc.perform(asLibrarian(post("/api/items")).contentType(MediaType.APPLICATION_JSON).content("""
                        {"type": "MAGAZINE", "title": "X", "categoryId": 999999, "issn": "0867-132X",
                         "issueNumber": "1"}
                        """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CATEGORY_NOT_FOUND"));
    }

    @Test
    void sortingByUnknownFieldIsRejected() throws Exception {
        mvc.perform(get("/api/items").param("sort", "password"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_SORT"));
    }

    @Test
    void creatingItemWithoutTokenIsUnauthorized() throws Exception {
        mvc.perform(post("/api/items").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    private long createCategory(String name) throws Exception {
        return id(mvc.perform(asLibrarian(post("/api/categories")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"%s\"}".formatted(name)))
                .andExpect(status().isCreated())
                .andReturn());
    }

    private org.springframework.test.web.servlet.ResultActions addCopy(long itemId, String inventoryNumber)
            throws Exception {
        return mvc.perform(asLibrarian(post("/api/items/{id}/copies", itemId)).contentType(MediaType.APPLICATION_JSON)
                .content("{\"inventoryNumber\": \"%s\", \"shelfLocation\": \"F-12\"}".formatted(inventoryNumber)));
    }

    private MockHttpServletRequestBuilder asLibrarian(MockHttpServletRequestBuilder builder) {
        return builder.header("Authorization", "Bearer " + librarianToken);
    }

    private static long id(MvcResult result) throws Exception {
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
