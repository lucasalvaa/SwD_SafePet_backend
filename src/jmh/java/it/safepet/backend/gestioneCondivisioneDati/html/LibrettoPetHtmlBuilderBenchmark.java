package it.safepet.backend.gestioneCondivisioneDati.html;

import it.safepet.backend.gestioneCartellaClinica.dto.CartellaClinicaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.PatologiaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.TerapiaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.VaccinazioneResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.VisitaMedicaResponseDTO;
import it.safepet.backend.gestioneCondivisioneDati.dto.CondivisioneDatiPetResponseDTO;
import it.safepet.backend.gestionePet.dto.PetResponseDTO;
import it.safepet.backend.gestioneUtente.dto.ProprietarioResponseDTO;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.DynamicHalt;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Microbenchmark JMH + AMBER del builder reale LibrettoPetHtmlBuilder.buildHtmlCSS(...).
 * Misura l'assemblaggio completo del documento HTML/CSS (caricamento logo Base64 e
 * costruzione delle 4 tabelle cliniche) al crescere del numero di record per categoria.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(2)
@State(Scope.Thread)
@DynamicHalt(model = "oscnn")
public class LibrettoPetHtmlBuilderBenchmark {

    @Param({"10", "50"})
    public int recordsCount;

    private LibrettoPetHtmlBuilder builder;
    private CondivisioneDatiPetResponseDTO dto;

    @Setup(Level.Trial)
    public void setup() {
        builder = new LibrettoPetHtmlBuilder();
        dto = buildDeterministicDto(recordsCount);
    }

    @Benchmark
    public void buildHtmlCss(final Blackhole bh) {
        final String html = builder.buildHtmlCSS(dto);
        bh.consume(html);
    }

    private static CondivisioneDatiPetResponseDTO buildDeterministicDto(final int count) {
        final LocalDate birthDate = LocalDate.of(2020, 5, 10);
        final LocalDate recordDate = LocalDate.of(2025, 3, 15);
        final LocalDate boosterDate = recordDate.plusYears(1);

        final ProprietarioResponseDTO prop = new ProprietarioResponseDTO(
                "Mario", "Rossi", "mario.rossi@safepet.it", "3331234567", "Via Roma 10, Salerno"
        );
        final PetResponseDTO pet = new PetResponseDTO(
                1L, "Rocky", "Cane", birthDate, 28.5, "Maschio", true, "Golden Retriever",
                "985112000123456", "Dorato", null
        );

        final List<VisitaMedicaResponseDTO> visite = new ArrayList<>(count);
        final List<PatologiaResponseDTO> patologie = new ArrayList<>(count);
        final List<TerapiaResponseDTO> terapie = new ArrayList<>(count);
        final List<VaccinazioneResponseDTO> vaccini = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            visite.add(new VisitaMedicaResponseDTO(
                    (long) i, "Visita di controllo " + i, 1L, 10L, "Controllo generale periodico",
                    "Dr. Simone Cimmino", "Rocky", recordDate
            ));
            patologie.add(new PatologiaResponseDTO(
                    (long) i, "Dermatite atopica " + i, recordDate, "Arrossamento e prurito diffuso",
                    "Dermatite allergica stagionale", "Antistaminico orale", 1L, 10L, "Dr. Simone Cimmino"
            ));
            terapie.add(new TerapiaResponseDTO(
                    (long) i, "Terapia antinfiammatoria " + i, 1L, 10L, "Compresse", "50mg",
                    "1 compressa al giorno", "Orale", "7 giorni", "Ogni 24h",
                    "Infiammazione cutanea", "Dr. Simone Cimmino"
            ));
            vaccini.add(new VaccinazioneResponseDTO(
                    (long) i, "Nobivac Polivalente " + i, 1L, 10L, "Polivalente", recordDate, 1.5f,
                    "Sottocutanea", "Nessuno", boosterDate, "Dr. Simone Cimmino"
            ));
        }

        final CartellaClinicaResponseDTO cartella = new CartellaClinicaResponseDTO(
                visite, patologie, terapie, vaccini
        );
        return new CondivisioneDatiPetResponseDTO(prop, pet, cartella);
    }
}
