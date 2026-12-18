package app.foka.model.foka.system;

import java.io.IOException;
import java.lang.ProcessBuilder.Redirect;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Vigia {
    private static Process processo;

    private Vigia() {}

    public static synchronized void iniciar() throws IOException {
        if (processo != null && processo.isAlive()) return;

        List<String> comando = new ArrayList<>();
        String exe = System.getProperty("jpackage.app-path");
        if (exe != null) {
            comando.add(exe);
        } else { // rodando pela IDE
            comando.add(Path.of(System.getProperty("java.home"), "bin", "javaw.exe").toString());
            comando.add("-cp");
            comando.add(System.getProperty("java.class.path"));
            comando.add("app.foka.Launcher");
        }
        comando.add("--vigia");
        comando.add(Long.toString(ProcessHandle.current().pid()));

        processo = new ProcessBuilder(comando)
                .redirectOutput(Redirect.DISCARD)
                .redirectError(Redirect.DISCARD)
                .start();
    }
}
