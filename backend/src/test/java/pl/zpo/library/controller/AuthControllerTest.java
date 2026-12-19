package pl.zpo.library.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.zpo.library.exception.BusinessRuleViolationException;
import pl.zpo.library.security.JwtAuthenticationFilter;
import pl.zpo.library.service.AuthService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// walidacja requestow do /api/auth, serwis zamockowany, jwt filter wylaczony (tak samo jak w ItemControllerTest)
@WebMvcTest(controllers = AuthController.class,
        excludeFilters = @Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class))
class AuthControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AuthService authService;

    @Test
    void registerWithTooShortPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "a@example.com", "password": "krotkie", "firstName": "Jan",
                         "lastName": "Kowalski", "cardNumber": "C-1"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[?(@.field == 'password')]").exists());
    }

    @Test
    void registerWithBadEmailIsRejected() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "nie-email", "password": "wystarczajaco-dlugie", "firstName": "Jan",
                         "lastName": "Kowalski", "cardNumber": "C-1"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[?(@.field == 'email')]").exists());
    }

    @Test
    void duplicateEmailFromServiceBecomes409() throws Exception {
        when(authService.register(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new BusinessRuleViolationException("EMAIL_ALREADY_EXISTS", "już istnieje"));

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"email": "a@example.com", "password": "wystarczajaco-dlugie", "firstName": "Jan",
                         "lastName": "Kowalski", "cardNumber": "C-1"}
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));
    }
}
