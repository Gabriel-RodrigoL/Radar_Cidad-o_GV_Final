package br.com.radarcidadaogv.denuncia;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CsvDenunciaExporterTest {
    private final CsvDenunciaExporter exporter = new CsvDenunciaExporter();
    @Test void preservaVirgulasEAspas() {
        assertThat(exporter.quote("Rua A, bloco \"B\"" )).isEqualTo("\"Rua A, bloco \"\"B\"\"\"");
    }
    @Test void neutralizaFormulaEmPlanilha() {
        assertThat(exporter.quote("=HYPERLINK(1)")).isEqualTo("\"'=HYPERLINK(1)\"");
        assertThat(exporter.quote("  +123")).startsWith("\"'");
    }
    @Test void permiteEnderecoAusente() { assertThat(exporter.quote(null)).isEqualTo("\"\""); }
}
