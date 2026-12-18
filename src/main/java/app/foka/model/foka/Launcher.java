package app.foka.model.foka;

import app.foka.model.foka.service.BloqueioService;
import app.foka.model.foka.system.ArquivoHosts;
import app.foka.model.foka.system.Comandos;
import app.foka.model.foka.system.Pastas;
import java.io.IOException;
import javafx.application.Application;
import javax.swing.JOptionPane;

public class Launcher {
    public static void main(String[] args) throws IOException {
        if (args.length == 2 && args[0].equals("--vigia")) {
            vigiar(Long.parseLong(args[1]));
            return;
        }
        String exe = System.getProperty("jpackage.app-path");
        if (exe != null && !Comandos.administrador()
                && Comandos.powershell("$ErrorActionPreference='Stop'; Start-Process -FilePath "
                + Comandos.aspas(exe) + " -Verb RunAs") == 0) {
            return; // a cópia elevada assume
        }
        Application.launch(App.class, args);
    }

    private static void vigiar(long pid) {
        ProcessHandle.of(pid).ifPresent(p -> p.onExit().join()); // espera o app morrer
        String mensagem;
        try {
            ArquivoHosts hosts = new ArquivoHosts(Pastas.dados().resolve("hosts.bak"));
            if (!new BloqueioService(hosts).desligar()) return; // fechou normalmente
            mensagem = "O Foka parou de funcionar. O bloqueio foi desligado.";
        } catch (IOException e) {
            mensagem = "O Foka parou e o bloqueio continua. Abra o app como administrador.";
        }
        JOptionPane.showMessageDialog(null, mensagem, "Foka", JOptionPane.WARNING_MESSAGE);
    }
}