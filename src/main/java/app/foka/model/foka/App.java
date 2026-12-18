package app.foka.model.foka;

import app.foka.model.foka.repository.SiteRepository;
import app.foka.model.foka.service.BloqueioService;
import app.foka.model.foka.system.ArquivoHosts;
import app.foka.model.foka.system.Pastas;
import app.foka.model.foka.ui.Alertas;
import app.foka.model.foka.ui.TelaPrincipal;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.logging.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    private static final Logger LOG = Logger.getLogger("foka");

    private FileChannel trava;
    private BloqueioService bloqueio;
    private TelaPrincipal tela;

    @Override
    public void start(Stage stage) {
        try {
            iniciar(stage);
        } catch (Exception e) {
            tratarErro(e, true); // mostra o erro e fecha
        }
    }

    private void iniciar(Stage stage) throws Exception {
        Path pasta = Pastas.dados();

        // só uma instância, para uma não desligar o bloqueio da outra
        trava = FileChannel.open(pasta.resolve("foka.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        if (trava.tryLock() == null) {
            Alertas.info("O Foka já está aberto.");
            Platform.exit();
            return;
        }

        FileHandler arquivo = new FileHandler(pasta.resolve("foka.log").toString(),
                1_000_000, 1, true);
        arquivo.setFormatter(new SimpleFormatter());
        LOG.addHandler(arquivo);

        bloqueio = new BloqueioService(new ArquivoHosts(pasta.resolve("hosts.bak")));
        Thread.setDefaultUncaughtExceptionHandler((thread, erro) -> tratarErro(erro, false));
        Runtime.getRuntime().addShutdownHook(new Thread(this::desligarNaSaida));

        if (bloqueio.desligar()) Alertas.info("Um bloqueio antigo foi encontrado e removido.");

        tela = new TelaPrincipal(new SiteRepository(pasta.resolve("foka.db")), bloqueio,
                () -> getHostServices().showDocument("https://github.com/G-Leite"));

        stage.setTitle("Foka Blocker");
        stage.setScene(new Scene(tela, 640, 560));
        stage.setMinWidth(560);
        stage.setMinHeight(480);
        stage.setOnCloseRequest(e -> {
            try {
                if (bloqueio.desligar()) Alertas.info("Foka fechado. O bloqueio foi desligado.");
            } catch (IOException erro) {
                Alertas.erro("Não foi possível desligar o bloqueio.", erro);
            }
        });
        stage.show();
    }

    private void tratarErro(Throwable erro, boolean encerrar) {
        LOG.log(Level.SEVERE, "Erro no Foka", erro);
        boolean desligado = desligarNaSaida();
        Platform.runLater(() -> {
            if (desligado && tela != null) tela.marcarDesligado();
            Alertas.erro(desligado
                            ? "Ocorreu um erro. O bloqueio foi desligado."
                            : "Ocorreu um erro e o bloqueio não foi desligado. Execute como administrador.",
                    erro);
            if (encerrar) Platform.exit();
        });
    }

    private boolean desligarNaSaida() {
        if (bloqueio == null) return true;
        try {
            bloqueio.desligar();
            return true;
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Falha ao desligar", e);
            return false;
        }
    }
}