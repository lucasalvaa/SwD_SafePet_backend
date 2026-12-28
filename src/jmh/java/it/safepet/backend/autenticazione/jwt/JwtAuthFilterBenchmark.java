package it.safepet.backend.autenticazione.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.DynamicHalt;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Microbenchmark JMH + AMBER del filtro reale JwtAuthFilter.doFilter(...).
 * Confronta warm-up statico standard di JMH e warm-up dinamico tramite AMBER (oscnn).
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(2)
@State(Scope.Thread)
public class JwtAuthFilterBenchmark {

    private static final String TEST_EMAIL = "mario.rossi@safepet.it";

    private JwtAuthFilter jwtAuthFilter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private FilterChain chain;
    private AuthenticatedUser capturedUser;

    @Setup(Level.Trial)
    public void setup() {
        final JwtUtil jwtUtil = new JwtUtil();
        jwtAuthFilter = new JwtAuthFilter(jwtUtil);

        final String token = jwtUtil.generateToken(1L, TEST_EMAIL, Role.PROPRIETARIO);

        request = new MockHttpServletRequest("GET", "/gestionePet/visualizzaElencoPet");
        request.addHeader("Authorization", "Bearer " + token);
        response = new MockHttpServletResponse();
        chain = (req, res) -> capturedUser = AuthContext.getCurrentUser();
    }

    @Benchmark
    @DynamicHalt(model = "oscnn")
    public void doFilterAuthenticatedRequest(final Blackhole bh) throws ServletException, IOException {
        jwtAuthFilter.doFilter(request, response, chain);
        bh.consume(capturedUser);
    }

    @Benchmark
    public void doFilterAuthenticatedRequestStatic(final Blackhole bh) throws ServletException, IOException {
        jwtAuthFilter.doFilter(request, response, chain);
        bh.consume(capturedUser);
    }
}