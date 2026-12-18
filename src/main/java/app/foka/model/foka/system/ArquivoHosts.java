package app.foka.model.foka.system;

import app.foka.model.foka.model.Dominios;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class ArquivoHosts {
    private static final String INICIO = "# FOKA-INICIO";
    private static final String FIM = "# FOKA-FIM";

    private final Path hosts = Path.of(System.getenv("SystemRoot"),
            "System32", "drivers", "etc", "hosts");
    private final Path backup;

    public ArquivoHosts(Path backup) {
        this.backup = backup;
    }

    public boolean temBloqueio() throws IOException {
        return ler().contains(INICIO);
    }

    public void aplicar(List<String> dominios) throws IOException {
        List<String> linhas = semBloco(ler());
        Files.write(backup, linhas, StandardCharsets.ISO_8859_1);

        linhas.add(INICIO);
        for (String d : dominios) {
            if (!Dominios.valido(d)) continue; // o banco pode ter sido alterado
            for (String nome : List.of(d, "www." + d)) {
                linhas.add("0.0.0.0 " + nome); // IPv4
                linhas.add(":: " + nome);      // IPv6
            }
        }
        linhas.add(FIM);
        gravar(linhas);
    }

    public void remover() throws IOException {
        gravar(semBloco(ler()));
    }

    private List<String> ler() throws IOException {
        // ISO_8859_1 preserva os bytes originais do arquivo
        return new ArrayList<>(Files.readAllLines(hosts, StandardCharsets.ISO_8859_1));
    }

    private void gravar(List<String> linhas) throws IOException {
        Files.write(hosts, linhas, StandardCharsets.ISO_8859_1);
    }

    private static List<String> semBloco(List<String> linhas) {
        int inicio;
        int fim;
        while ((inicio = linhas.indexOf(INICIO)) >= 0 && (fim = linhas.indexOf(FIM)) > inicio) {
            linhas.subList(inicio, fim + 1).clear();
        }
        return linhas;
    }


}
