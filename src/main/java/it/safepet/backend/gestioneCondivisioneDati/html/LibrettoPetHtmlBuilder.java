package it.safepet.backend.gestioneCondivisioneDati.html;

import it.safepet.backend.gestioneCartellaClinica.dto.CartellaClinicaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.PatologiaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.TerapiaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.VaccinazioneResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.VisitaMedicaResponseDTO;
import it.safepet.backend.gestioneCondivisioneDati.dto.CondivisioneDatiPetResponseDTO;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.List;

public class LibrettoPetHtmlBuilder {

    // Logo codificato una sola volta in memoria (evita I/O su disco e Base64 ad ogni chiamata)
    private static final String LOGO_DATA_URL = loadLogoAsDataUrl();

    /**
     * Carica il logo del progetto come Data URL Base64 una sola volta all'avvio.
     *
     * <p>Prova prima il caricamento dal classpath (funziona anche da JAR) e, in fallback,
     * dal percorso su filesystem. Se il file non viene trovato restituisce "".</p>
     *
     * @return una stringa Data URL contenente l'immagine in Base64,
     *         oppure "" se il caricamento fallisce
     */
    private static String loadLogoAsDataUrl() {
        try {
            final byte[] bytes;
            try (InputStream is = LibrettoPetHtmlBuilder.class.getResourceAsStream("/images/logo1.png")) {
                if (is != null) {
                    bytes = is.readAllBytes();
                } else {
                    bytes = Files.readAllBytes(Paths.get("src/main/resources/images/logo1.png"));
                }
            }
            final String base64 = Base64.getEncoder().encodeToString(bytes);
            return "data:image/png;base64," + base64;
        } catch (final Exception e) {
            return ""; // niente logo se fallisce
        }
    }

    // Costruzione lineare delle righe HTML con StringBuilder al posto di Stream.reduce/String::concat
    private String buildVaccinazioniRows(final List<VaccinazioneResponseDTO> list) {
        final StringBuilder sb = new StringBuilder(list.size() * 96);
        for (final VaccinazioneResponseDTO v : list) {
            sb.append("<tr><td>").append(v.getNomeVaccino())
                    .append("</td><td>").append(v.getDataDiSomministrazione())
                    .append("</td><td>").append(v.getRichiamoPrevisto())
                    .append("</td><td>").append(v.getTipologia())
                    .append("</td></tr>");
        }
        return sb.toString();
    }

    private String buildPatologieRows(final List<PatologiaResponseDTO> list) {
        final StringBuilder sb = new StringBuilder(list.size() * 80);
        for (final PatologiaResponseDTO p : list) {
            sb.append("<tr><td>").append(p.getNome())
                    .append("</td><td>").append(p.getDataDiDiagnosi())
                    .append("</td><td>").append(p.getSintomiOsservati())
                    .append("</td></tr>");
        }
        return sb.toString();
    }

    private String buildTerapieRows(final List<TerapiaResponseDTO> list) {
        final StringBuilder sb = new StringBuilder(list.size() * 110);
        for (final TerapiaResponseDTO t : list) {
            sb.append("<tr><td>").append(t.getNome())
                    .append("</td><td>").append(t.getDurata())
                    .append("</td><td>").append(t.getFormaFarmaceutica())
                    .append("</td><td>").append(t.getViaDiSomministrazione())
                    .append("</td><td>").append(t.getFrequenza())
                    .append("</td></tr>");
        }
        return sb.toString();
    }

    private String buildVisiteRows(final List<VisitaMedicaResponseDTO> list) {
        final StringBuilder sb = new StringBuilder(list.size() * 64);
        for (final VisitaMedicaResponseDTO v : list) {
            sb.append("<tr><td>").append(v.getNome())
                    .append("</td><td>").append(v.getData())
                    .append("</td></tr>");
        }
        return sb.toString();
    }

    // Creazione documento HTML e CSS
    @SuppressWarnings("checkstyle:MethodLength")
    public String buildHtmlCSS(final CondivisioneDatiPetResponseDTO dto) {
        final CartellaClinicaResponseDTO cartella = dto.getCartellaClinica();

        final String vaccinazioni = buildVaccinazioniRows(cartella.getVaccinazioni());
        final String patologie = buildPatologieRows(cartella.getPatologie());
        final String terapie = buildTerapieRows(cartella.getTerapie());
        final String visite = buildVisiteRows(cartella.getVisiteMediche());

        return """
        <html>
        <head>
            <meta charset="UTF-8"/>
            <style>
                body {
                    font-family: Arial, sans-serif;
                    padding: 30px;
                    color: #3a2c1a;
                }
                h1 {
                    text-align: center;
                    color: #7d4f21;
                    font-size: 34px;
                    margin-top: 0;
                    margin-bottom: 40px;
                    border-bottom: 3px solid #c5a982;
                    padding-bottom: 10px;
                }
                h2 {
                    color: #7d4f21;
                    font-size: 24px;
                    margin-top: 40px;
                    margin-bottom: 15px;
                }
                table {
                    width: 100%%;
                    border-collapse: collapse;
                    margin-bottom: 25px;
                }
                th {
                    background-color: #f7e7ce;
                    color: #3a2c1a;
                    font-weight: bold;
                    padding: 10px;
                    border: 1px solid #e0d3b8;
                    width: 25%%;
                }
                td {
                    background-color: #ffffff;
                    padding: 10px;
                    border: 1px solid #e0d3b8;
                }
                .box {
                    background-color: #f7e7ce;
                    border: 2px solid #d6b894;
                    padding: 20px;
                    border-radius: 8px;
                    margin-top: 20px;
                    margin-bottom: 30px;
                }
                .label {
                    font-weight: bold;
                }
                .header-logo{
                    text-align: center;
                    margin-bottom: 5px;
                }
                .header-logo img {
                    width: 70px;
                    height: 70px;
                    margin-bottom: 20px;
                }
                .page-break-before {
                     page-break-before: always;
                }
            </style>
        </head>
        <body>
            <div class="header-logo">
                <img src="%s" alt="SafePet Logo" />
            </div>
            <h1> Scheda Anagrafica Pet: %s </h1>
            <h2>Dati Anagrafici</h2>
            <table>
                <tr><th>Specie</th><td>%s</td></tr>
                <tr><th>Razza</th><td>%s</td></tr>
                <tr><th>Sesso</th><td>%s</td></tr>
                <tr><th>Data Nascita</th><td>%s</td></tr>
                <tr><th>Peso</th><td>%s kg</td></tr>
                <tr><th>Colore Mantello</th><td>%s</td></tr>
                <tr><th>Microchip</th><td>%s</td></tr>
                <tr><th>Sterilizzato</th><td>%s</td></tr>
            </table>
            <h2>Contatti Proprietario</h2>
            <div class="box">
                <p><span class="label">Nome Completo:</span> %s %s<br/>
                   <span class="label">Email:</span> %s<br/>
                   <span class="label">Telefono:</span> %s<br/>
                   <span class="label">Indirizzo:</span> %s
                </p>
            </div>
            <h1 class="page-break-before">Storico Clinico Completo</h1>
            <h2>Vaccinazioni</h2>
            <table>
                <tr><th>Vaccino</th><th>Data</th><th>Richiamo</th><th>Tipologia</th></tr>
                %s
            </table>
            <h2>Patologie</h2>
            <table>
                <tr><th>Patologia</th><th>Data Diagnosi</th><th> Sintomi Osservati</th></tr>
                %s
            </table>
            <h2>Terapie</h2>
            <table>
                <tr><th>Terapia</th><th>Durata</th><th>Forma Farmaceutica</th><th>Via di somministrazione</th><th>Frequenza</th></tr>
                %s
            </table>
            <h2>Visite Mediche</h2>
            <table>
                <tr><th>Visita</th><th>Data</th></tr>
                %s
            </table>
        </body>
        </html>
        """.formatted(
                LOGO_DATA_URL,
                dto.getPet().getNome(),
                dto.getPet().getSpecie(),
                dto.getPet().getRazza(),
                dto.getPet().getSesso(),
                dto.getPet().getDataNascita(),
                dto.getPet().getPeso(),
                dto.getPet().getColoreMantello(),
                dto.getPet().getMicrochip(),
                Boolean.TRUE.equals(dto.getPet().getSterilizzato()) ? "Sì" : "No",
                dto.getProprietario().getNome(),
                dto.getProprietario().getCognome(),
                dto.getProprietario().getEmail(),
                dto.getProprietario().getTelefono(),
                dto.getProprietario().getIndirizzo(),
                vaccinazioni,
                patologie,
                terapie,
                visite
        );
    }
}
