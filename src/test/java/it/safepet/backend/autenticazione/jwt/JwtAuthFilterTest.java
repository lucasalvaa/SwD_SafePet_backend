package it.safepet.backend.autenticazione.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

class JwtAuthFilterTest {

    private final JwtUtil jwtUtil = new JwtUtil();
    private final JwtAuthFilter filter = new JwtAuthFilter(jwtUtil);

    @AfterEach
    void tearDown() {
        AuthContext.clear();
    }

    @Test
    @DisplayName("Token valido: popola AuthContext con i claim estratti, prosegue la chain e ripulisce il contesto")
    void validTokenPopulatesAuthContextAndClearsAfterChain() throws Exception {
        String token = jwtUtil.generateToken(42L, "maria.rossi@example.com", Role.VETERINARIO);

        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/test");
        req.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse res = new MockHttpServletResponse();

        AtomicBoolean chainCalled = new AtomicBoolean(false);
        AtomicReference<AuthenticatedUser> userInChain = new AtomicReference<>();
        FilterChain chain = (r, s) -> {
            chainCalled.set(true);
            userInChain.set(AuthContext.getCurrentUser());
        };

        filter.doFilter(req, res, chain);

        assertThat(chainCalled.get()).isTrue();
        assertThat(res.getStatus()).isEqualTo(HttpServletResponse.SC_OK);
        assertThat(userInChain.get()).isNotNull();
        assertThat(userInChain.get().getId()).isEqualTo(42L);
        assertThat(userInChain.get().getEmail()).isEqualTo("maria.rossi@example.com");
        assertThat(userInChain.get().getRole()).isEqualTo(Role.VETERINARIO);
        assertThat(AuthContext.getCurrentUser()).isNull();
    }

    @Test
    @DisplayName("Eccezione nella chain: AuthContext viene comunque ripulito nel blocco finally")
    void clearsAuthContextEvenWhenChainThrows() {
        String token = jwtUtil.generateToken(42L, "maria.rossi@example.com", Role.VETERINARIO);

        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/test");
        req.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse res = new MockHttpServletResponse();

        FilterChain failingChain = (r, s) -> {
            assertThat(AuthContext.getCurrentUser()).isNotNull();
            throw new ServletException("Errore simulato downstream");
        };

        assertThrows(ServletException.class, () -> filter.doFilter(req, res, failingChain));
        assertThat(AuthContext.getCurrentUser()).isNull();
    }

    @Test
    @DisplayName("Header Authorization assente: risponde 401 e blocca la chain")
    void missingAuthorizationHeaderReturns401() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/test");
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean(false);

        filter.doFilter(req, res, (r, s) -> chainCalled.set(true));

        assertThat(chainCalled.get()).isFalse();
        assertThat(res.getStatus()).isEqualTo(HttpServletResponse.SC_UNAUTHORIZED);
        assertThat(res.getErrorMessage()).isEqualTo("Missing or invalid Authorization header");
    }

    @Test
    @DisplayName("Header Authorization senza prefisso Bearer: risponde 401 e blocca la chain")
    void nonBearerAuthorizationHeaderReturns401() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/test");
        req.addHeader("Authorization", "Basic dXNlcjpwYXNz");
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean(false);

        filter.doFilter(req, res, (r, s) -> chainCalled.set(true));

        assertThat(chainCalled.get()).isFalse();
        assertThat(res.getStatus()).isEqualTo(HttpServletResponse.SC_UNAUTHORIZED);
        assertThat(res.getErrorMessage()).isEqualTo("Missing or invalid Authorization header");
    }

    @Test
    @DisplayName("Token manomesso o non valido: risponde 401 e blocca la chain")
    void tamperedTokenReturns401() throws Exception {
        String token = jwtUtil.generateToken(42L, "maria.rossi@example.com", Role.VETERINARIO) + "X";
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/test");
        req.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean(false);

        filter.doFilter(req, res, (r, s) -> chainCalled.set(true));

        assertThat(chainCalled.get()).isFalse();
        assertThat(res.getStatus()).isEqualTo(HttpServletResponse.SC_UNAUTHORIZED);
        assertThat(res.getErrorMessage()).isEqualTo("Invalid or expired token");
    }

    @Test
    @DisplayName("Token con claim obbligatori mancanti o ruolo invalido: risponde 401")
    void tokenWithMissingClaimsOrInvalidRoleReturns401() throws Exception {
        JwtUtil mockedJwtUtil = Mockito.mock(JwtUtil.class);
        JwtAuthFilter filterWithMock = new JwtAuthFilter(mockedJwtUtil);

        Claims incompleteClaims = Jwts.claims()
                .add("id", 42L)
                .add("email", "maria.rossi@example.com")
                .build();
        when(mockedJwtUtil.extractAllClaims("missing-role")).thenReturn(incompleteClaims);

        Claims invalidRoleClaims = Jwts.claims()
                .add("id", 42L)
                .add("email", "maria.rossi@example.com")
                .add("role", "RUOLO_INESISTENTE")
                .build();
        when(mockedJwtUtil.extractAllClaims("bad-role")).thenReturn(invalidRoleClaims);

        for (String token : new String[]{"missing-role", "bad-role"}) {
            MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/test");
            req.addHeader("Authorization", "Bearer " + token);
            MockHttpServletResponse res = new MockHttpServletResponse();
            AtomicBoolean chainCalled = new AtomicBoolean(false);

            filterWithMock.doFilter(req, res, (r, s) -> chainCalled.set(true));

            assertThat(chainCalled.get()).isFalse();
            assertThat(res.getStatus()).isEqualTo(HttpServletResponse.SC_UNAUTHORIZED);
            assertThat(res.getErrorMessage()).isEqualTo("Invalid or expired token");
        }
    }

    @Test
    @DisplayName("Richiesta CORS preflight OPTIONS: risponde 200 senza richiedere token")
    void optionsPreflightBypassesAuthentication() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("OPTIONS", "/api/test");
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean(false);

        filter.doFilter(req, res, (r, s) -> chainCalled.set(true));

        assertThat(chainCalled.get()).isTrue();
        assertThat(res.getStatus()).isEqualTo(HttpServletResponse.SC_OK);
    }
}