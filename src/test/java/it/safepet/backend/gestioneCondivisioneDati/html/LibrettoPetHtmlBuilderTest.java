package it.safepet.backend.gestioneCondivisioneDati.html;

import it.safepet.backend.gestioneCartellaClinica.dto.CartellaClinicaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.PatologiaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.TerapiaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.VaccinazioneResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.VisitaMedicaResponseDTO;
import it.safepet.backend.gestioneCondivisioneDati.dto.CondivisioneDatiPetResponseDTO;
import it.safepet.backend.gestionePet.dto.PetResponseDTO;
import it.safepet.backend.gestioneUtente.dto.ProprietarioResponseDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

class LibrettoPetHtmlBuilderTest {

    private static final Pattern LOGO_SRC_PATTERN =
            Pattern.compile("<img src=\"([^\"]*)\" alt=\"SafePet Logo\" />");

    private final LibrettoPetHtmlBuilder builder = new LibrettoPetHtmlBuilder();

    @Test
    @DisplayName("Happy path (1 record per categoria, sterilizzato=true): renderizza anagrafica, CSS e tutte le tabelle")
    void buildHtmlCssRendersCompleteDocumentWithSingleRecordPerCategory() {
        LocalDate birthDate = LocalDate.of(2020, 5, 10);
        LocalDate recordDate = LocalDate.of(2025, 3, 15);
        LocalDate boosterDate = LocalDate.of(2026, 3, 15);

        CondivisioneDatiPetResponseDTO dto = buildDto(
                Boolean.TRUE,
                List.of(new VisitaMedicaResponseDTO(
                        1L, "Visita annuale", 1L, 10L, "Controllo", "Dr. Rossi", "Rocky", recordDate)),
                List.of(new PatologiaResponseDTO(
                        1L, "Dermatite", recordDate, "Prurito", "Allergia", "Antistaminico", 1L, 10L, "Dr. Rossi")),
                List.of(new TerapiaResponseDTO(
                        1L, "Cortisone", 1L, 10L, "Compresse", "50mg", "1/die",
                        "Orale", "7 giorni", "Ogni 24h", "Infiammazione", "Dr. Rossi")),
                List.of(new VaccinazioneResponseDTO(
                        1L, "Polivalente", 1L, 10L, "Base", recordDate, 1.5f,
                        "Sottocutanea", "Nessuno", boosterDate, "Dr. Rossi")),
                birthDate
        );

        String html = builder.buildHtmlCSS(dto);

        assertThat(html)
                .contains("width: 100%;")
                .contains("width: 25%;")
                .contains("<h1> Scheda Anagrafica Pet: Rocky </h1>")
                .contains("<tr><th>Specie</th><td>Cane</td></tr>")
                .contains("<tr><th>Razza</th><td>Golden Retriever</td></tr>")
                .contains("<tr><th>Sesso</th><td>Maschio</td></tr>")
                .contains("<tr><th>Data Nascita</th><td>2020-05-10</td></tr>")
                .contains("<tr><th>Peso</th><td>28.5 kg</td></tr>")
                .contains("<tr><th>Colore Mantello</th><td>Dorato</td></tr>")
                .contains("<tr><th>Microchip</th><td>985112000123456</td></tr>")
                .contains("<tr><th>Sterilizzato</th><td>Sì</td></tr>")
                .contains("<span class=\"label\">Nome Completo:</span> Mario Rossi<br/>")
                .contains("<span class=\"label\">Email:</span> mario.rossi@safepet.it<br/>")
                .contains("<span class=\"label\">Telefono:</span> 3331234567<br/>")
                .contains("<span class=\"label\">Indirizzo:</span> Via Roma 10, Salerno")
                .contains("<tr><td>Polivalente</td><td>2025-03-15</td><td>2026-03-15</td><td>Base</td></tr>")
                .contains("<tr><td>Dermatite</td><td>2025-03-15</td><td>Prurito</td></tr>")
                .contains("<tr><td>Cortisone</td><td>7 giorni</td><td>Compresse</td><td>Orale</td><td>Ogni 24h</td></tr>")
                .contains("<tr><td>Visita annuale</td><td>2025-03-15</td></tr>");
    }

    @Test
    @DisplayName("Liste cliniche vuote (0 record) e sterilizzato=false: nessuna riga clinica e valore 'No'")
    void buildHtmlCssHandlesEmptyClinicalListsAndNotSterilized() {
        CondivisioneDatiPetResponseDTO dto = buildDto(
                Boolean.FALSE,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                LocalDate.of(2020, 5, 10)
        );

        String html = builder.buildHtmlCSS(dto);
        int clinicalSectionIndex = html.indexOf("Storico Clinico Completo");
        assertThat(clinicalSectionIndex).isGreaterThan(0);
        String clinicalSection = html.substring(clinicalSectionIndex);

        assertThat(html).contains("<tr><th>Sterilizzato</th><td>No</td></tr>");
        assertThat(clinicalSection)
                .contains("<h2>Vaccinazioni</h2>")
                .contains("<h2>Patologie</h2>")
                .contains("<h2>Terapie</h2>")
                .contains("<h2>Visite Mediche</h2>")
                .doesNotContain("<td>");
    }

    @Test
    @DisplayName("Liste multiple (N record) con testi lunghi: preserva l'ordine senza troncamenti nello StringBuilder")
    void buildHtmlCssPreservesOrderAndHandlesBufferGrowthOnMultipleLongRecords() {
        LocalDate recordDate = LocalDate.of(2025, 3, 15);
        LocalDate boosterDate = recordDate.plusYears(1);
        String longText = "DescrizioneClinicaEstesa_".repeat(8); // > 190 caratteri

        List<VisitaMedicaResponseDTO> visite = new ArrayList<>();
        List<PatologiaResponseDTO> patologie = new ArrayList<>();
        List<TerapiaResponseDTO> terapie = new ArrayList<>();
        List<VaccinazioneResponseDTO> vaccini = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            visite.add(new VisitaMedicaResponseDTO(
                    (long) i, "Visita-" + i + "-" + longText, 1L, 10L, "Note", "Dr. Rossi", "Rocky", recordDate));
            patologie.add(new PatologiaResponseDTO(
                    (long) i, "Patologia-" + i, recordDate, longText, "Diagnosi", "Cura", 1L, 10L, "Dr. Rossi"));
            terapie.add(new TerapiaResponseDTO(
                    (long) i, "Terapia-" + i, 1L, 10L, "Compresse", "50mg", "1/die",
                    "Orale", "10 giorni", longText, "Motivo", "Dr. Rossi"));
            vaccini.add(new VaccinazioneResponseDTO(
                    (long) i, "Vaccino-" + i + "-" + longText, 1L, 10L, "Richiamo", recordDate, 1.0f,
                    "Sottocutanea", "Nessuno", boosterDate, "Dr. Rossi"));
        }

        CondivisioneDatiPetResponseDTO dto = buildDto(
                Boolean.TRUE, visite, patologie, terapie, vaccini, LocalDate.of(2020, 5, 10));

        String html = builder.buildHtmlCSS(dto);

        assertThat(html).containsSubsequence(
                "Vaccino-0-" + longText, "Vaccino-1-" + longText, "Vaccino-4-" + longText,
                "Patologia-0", "Patologia-1", "Patologia-4",
                "Terapia-0", "Terapia-1", "Terapia-4",
                "Visita-0-" + longText, "Visita-1-" + longText, "Visita-4-" + longText
        );
    }

    @Test
    @DisplayName("Campo sterilizzato null: evita NullPointerException e renderizza 'No'")
    void buildHtmlCssHandlesNullSterilizedSafely() {
        CondivisioneDatiPetResponseDTO dto = buildDto(
                null,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                LocalDate.of(2020, 5, 10)
        );

        String html = builder.buildHtmlCSS(dto);

        assertThat(html).contains("<tr><th>Sterilizzato</th><td>No</td></tr>");
    }

    @Test
    @DisplayName("Logo Base64 cachato staticamente: produce una Data URL PNG valida e identica tra invocazioni")
    void buildHtmlCssEmbedsValidCachedPngLogoConsistently() {
        CondivisioneDatiPetResponseDTO dto = buildDto(
                Boolean.TRUE,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                LocalDate.of(2020, 5, 10)
        );

        String firstHtml = builder.buildHtmlCSS(dto);
        String secondHtml = new LibrettoPetHtmlBuilder().buildHtmlCSS(dto);

        assertThat(secondHtml).isEqualTo(firstHtml);

        Matcher matcher = LOGO_SRC_PATTERN.matcher(firstHtml);
        assertThat(matcher.find()).isTrue();
        String logoSrc = matcher.group(1);
        assertThat(logoSrc).startsWith("data:image/png;base64,");

        byte[] decodedPng = Base64.getDecoder().decode(logoSrc.substring("data:image/png;base64,".length()));
        assertThat(decodedPng.length).isGreaterThan(8);
        assertThat(decodedPng[0]).isEqualTo((byte) 0x89);
        assertThat(decodedPng[1]).isEqualTo((byte) 'P');
        assertThat(decodedPng[2]).isEqualTo((byte) 'N');
        assertThat(decodedPng[3]).isEqualTo((byte) 'G');
    }

    private static CondivisioneDatiPetResponseDTO buildDto(
            Boolean sterilizzato,
            List<VisitaMedicaResponseDTO> visite,
            List<PatologiaResponseDTO> patologie,
            List<TerapiaResponseDTO> terapie,
            List<VaccinazioneResponseDTO> vaccini,
            LocalDate birthDate
    ) {
        ProprietarioResponseDTO prop = new ProprietarioResponseDTO(
                "Mario", "Rossi", "mario.rossi@safepet.it", "3331234567", "Via Roma 10, Salerno"
        );
        PetResponseDTO pet = new PetResponseDTO(
                1L, "Rocky", "Cane", birthDate, 28.5, "Dorato", sterilizzato,
                "Golden Retriever", "985112000123456", "Maschio", null
        );
        CartellaClinicaResponseDTO cartella = new CartellaClinicaResponseDTO(
                visite, patologie, terapie, vaccini
        );
        return new CondivisioneDatiPetResponseDTO(prop, pet, cartella);
    }
}