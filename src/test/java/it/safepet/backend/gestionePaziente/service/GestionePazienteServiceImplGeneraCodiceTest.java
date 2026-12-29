package it.safepet.backend.gestionePaziente.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

class GestionePazienteServiceImplGeneraCodiceTest {

    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z]{3}[0-9]{5}$");
    private final GestionePazienteServiceImpl service = new GestionePazienteServiceImpl();

    @Test
    @DisplayName("Singola generazione: produce un codice di 8 caratteri nel formato [A-Z]{3}[0-9]{5}")
    void generaCodiceMatchesExpectedFormat() {
        String code = service.generaCodice();

        assertThat(code)
                .isNotNull()
                .hasSize(8)
                .matches(CODE_PATTERN);
    }

    @Test
    @DisplayName("Generazioni ripetute (N=200): tutti i codici rispettano il formato e risultano variabili")
    void generaCodiceProducesValidAndDistinctCodesAcrossCalls() {
        int sampleSize = 200;
        Set<String> generated = new HashSet<>(sampleSize);

        for (int i = 0; i < sampleSize; i++) {
            String code = service.generaCodice();
            assertThat(code).matches(CODE_PATTERN);
            generated.add(code);
        }

        // Su ~1,75 miliardi di combinazioni possibili (26^3 * 10^5), 200 chiamate devono produrre valori distinti
        assertThat(generated.size()).isGreaterThan(sampleSize - 2);
    }
}