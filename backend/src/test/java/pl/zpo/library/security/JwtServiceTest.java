package pl.zpo.library.security;

import org.junit.jupiter.api.Test;
import pl.zpo.library.model.Role;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            new JwtProperties("test-secret-at-least-32-characters-long-for-hs256", 60));

    @Test
    void generatesTokenThatParsesBackToSameData() {
        String token = jwtService.generateToken(7L, "jan@example.com", Role.READER);

        var parsed = jwtService.parse(token).orElseThrow();

        assertThat(parsed.userId()).isEqualTo(7L);
        assertThat(parsed.email()).isEqualTo("jan@example.com");
        assertThat(parsed.role()).isEqualTo(Role.READER);
    }

    @Test
    void garbageTokenDoesNotParse() {
        assertThat(jwtService.parse("not-a-real-token")).isEmpty();
    }

    @Test
    void tokenSignedWithDifferentSecretDoesNotParse() {
        String token = jwtService.generateToken(1L, "x@example.com", Role.LIBRARIAN);
        JwtService otherService = new JwtService(new JwtProperties("completely-different-secret-value-32-chars", 60));

        assertThat(otherService.parse(token)).isEmpty();
    }

    @Test
    void alreadyExpiredTokenDoesNotParse() {
        // -1 minuta: token wygasl juz w momencie wygenerowania
        JwtService expiredService = new JwtService(
                new JwtProperties("test-secret-at-least-32-characters-long-for-hs256", -1));

        String token = expiredService.generateToken(1L, "x@example.com", Role.ADMIN);

        assertThat(jwtService.parse(token)).isEmpty();
    }
}
