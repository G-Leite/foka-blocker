package app.foka.model.foka.system;

import java.io.IOException;
import java.lang.ProcessBuilder.Redirect;


public final class Comandos {
    private Comandos() {
    }

    public static int executar(String... comando) throws IOException {
        Process p = new ProcessBuilder(comando)
                .redirectOutput(Redirect.DISCARD)
                .redirectError(Redirect.DISCARD)
                .start();
        try {
            return p.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Comando interrompido", e);
        }
    }

    public static int powershell(String script) throws IOException {
        return executar("powershell.exe", "-NoProfile", "-NonInteractive", "-Command", script);
    }

    public static boolean administrador() throws IOException {
        return powershell("if (([Security.Principal.WindowsPrincipal]"
                + "[Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole("
                + "[Security.Principal.WindowsBuiltInRole]::Administrator)) "
                + "{ exit 0 } else { exit 1 }") == 0;
    }

    // texto seguro entre aspas simples no PowerShell
    public static String aspas(String texto) {
        return "'" + texto.replace("'", "''") + "'";
    }
}
