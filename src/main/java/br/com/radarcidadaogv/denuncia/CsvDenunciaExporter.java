package br.com.radarcidadaogv.denuncia;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

/** Serializes the public export independently of HTTP and persistence. */
@Component
public class CsvDenunciaExporter {
    public String export(List<Denuncia> reports) {
        return "protocolo,categoria,prioridade,situacao,endereco,criada_em\n" + reports.stream().map(item -> String.join(",", quote(item.getProtocolo()), item.getCategoriaSugerida().name(), item.getPrioridadeSugerida().name(), item.getSituacao().name(), quote(item.getEndereco()), item.getCriadaEm().toString())).collect(Collectors.joining("\n"));
    }
    String quote(String value) {
        String text = value == null ? "" : value;
        if (text.stripLeading().matches("^[=+@\\-\\t\\r\\n].*")) text = "'" + text;
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
