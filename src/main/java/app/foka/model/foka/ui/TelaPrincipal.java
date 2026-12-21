package app.foka.model.foka.ui;

import app.foka.model.foka.model.Dominios;
import app.foka.model.foka.model.Site;
import app.foka.model.foka.repository.SiteRepository;
import app.foka.model.foka.service.BloqueioService;
import app.foka.model.foka.system.Inicializacao;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;

public class TelaPrincipal extends VBox {
    private final ObservableList<Site> sites = FXCollections.observableArrayList();
    private final ToggleButton ligar = new ToggleButton("Desligado");
    private final SiteRepository repositorio;
    private final BloqueioService bloqueio;

    public TelaPrincipal(SiteRepository repositorio, BloqueioService bloqueio,
                         Runnable abrirContato) throws SQLException, IOException {
        super(12);
        this.repositorio = repositorio;
        this.bloqueio = bloqueio;
        sites.setAll(repositorio.listar());

        setPadding(new Insets(16));
        setAlignment(Pos.TOP_CENTER);

        TableView<Site> tabela = criarTabela();
        VBox.setVgrow(tabela, Priority.ALWAYS);

        getChildren().addAll(criarCabecalho(), criarDescricao(), criarControles(),
                criarBarraAdicionar(), tabela, criarRodape(abrirContato));
    }

    public void marcarDesligado() {
        ligar.setSelected(false);
    }

    private StackPane criarCabecalho() {
        Label nome = new Label("Foka Blocker");
        nome.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        CheckBox escuro = new CheckBox("Tema escuro");
        escuro.setOnAction(e -> setStyle(escuro.isSelected() ? "-fx-base: #2b2b2b;" : ""));
        StackPane.setAlignment(escuro, Pos.CENTER_RIGHT);

        return new StackPane(nome, escuro);
    }

    private Label criarDescricao() {
        Label texto = new Label("Bloqueia os sites da lista enquanto estiver ligado. "
                + "Ao fechar o app, o bloqueio é desligado. Reinicie o navegador se preciso.");
        texto.setWrapText(true);
        texto.setTextAlignment(TextAlignment.CENTER);
        return texto;
    }

    private VBox criarControles() throws IOException {
        ligar.setPrefWidth(140);
        ligar.selectedProperty().addListener((obs, antes, ligado) ->
                ligar.setText(ligado ? "Ligado" : "Desligado"));
        ligar.setOnAction(e -> alternar());

        CheckBox iniciar = new CheckBox("Iniciar com o Windows");
        iniciar.setSelected(Inicializacao.ativa());
        iniciar.setOnAction(e -> {
            try {
                if (iniciar.isSelected()) Inicializacao.ativar();
                else Inicializacao.desativar();
            } catch (IOException erro) {
                iniciar.setSelected(!iniciar.isSelected()); // desfaz a marcação
                Alertas.erro("Não foi possível alterar a inicialização.", erro);
            }
        });

        VBox caixa = new VBox(8, ligar, iniciar);
        caixa.setAlignment(Pos.CENTER);
        return caixa;
    }

    private void alternar() {
        try {
            if (!ligar.isSelected()) {
                bloqueio.desligar();
            } else if (sites.isEmpty()) {
                marcarDesligado();
                Alertas.info("Adicione um site antes de ligar.");
            } else {
                bloqueio.ligar(dominios());
            }
        } catch (IOException e) {
            // cai no tratamento geral, que desliga e mostra o erro
            throw new IllegalStateException("Execute como administrador.", e);
        }
    }

    private List<String> dominios() {
        return sites.stream().map(Site::dominio).toList();
    }

    private HBox criarBarraAdicionar() {
        TextField campo = new TextField();
        campo.setPromptText("exemplo.com");
        HBox.setHgrow(campo, Priority.ALWAYS);

        Button adicionar = new Button("Adicionar");
        adicionar.setDefaultButton(true);
        adicionar.setOnAction(e -> adicionar(campo));

        HBox barra = new HBox(8, new Label("Lista"), campo, adicionar);
        barra.setAlignment(Pos.CENTER_LEFT);
        return barra;
    }

    private void adicionar(TextField campo) {
        String dominio;
        try {
            dominio = Dominios.normalizar(campo.getText());
        } catch (IllegalArgumentException e) {
            Alertas.info("Digite um domínio válido, como exemplo.com");
            return;
        }
        if (dominios().contains(dominio)) {
            Alertas.info("Esse site já está na lista.");
            return;
        }
        try {
            Site site = new Site(dominio, LocalDate.now());
            repositorio.adicionar(site);
            sites.add(site);
            if (ligar.isSelected()) bloqueio.ligar(dominios());
            campo.clear();
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Falha ao salvar o site", e);
        }
    }

    private void remover(Site site) {
        try {
            repositorio.remover(site.dominio());
            sites.remove(site);
        } catch (SQLException e) {
            throw new IllegalStateException("Falha ao remover o site", e);
        }
    }

    private TableView<Site> criarTabela() {
        TableView<Site> tabela = new TableView<>(sites);
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Nenhum site adicionado"));

        TableColumn<Site, String> dominio = new TableColumn<>("Domínio");
        dominio.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().dominio()));

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        TableColumn<Site, String> data = new TableColumn<>("Data");
        data.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().adicionadoEm().format(formato)));

        TableColumn<Site, Void> acao = new TableColumn<>("Ação");
        acao.setCellFactory(coluna -> new TableCell<>() {
            private final Button botao = new Button("Remover");
            {
                botao.setOnAction(e -> remover(getTableRow().getItem()));
                botao.disableProperty().bind(ligar.selectedProperty());
            }

            @Override
            protected void updateItem(Void item, boolean vazio) {
                super.updateItem(item, vazio);
                setGraphic(vazio ? null : botao);
            }
        });

        tabela.getColumns().add(dominio);
        tabela.getColumns().add(data);
        tabela.getColumns().add(acao);
        return tabela;
    }

    private HBox criarRodape(Runnable abrirContato) {
        Hyperlink contato = new Hyperlink("Contato");
        contato.setOnAction(e -> abrirContato.run());

        HBox rodape = new HBox(8, new Label("v0.1.0-beta.1 |"), new Label("Créditos: Guilherme F. Leite |"), contato);
        rodape.setAlignment(Pos.CENTER);
        return rodape;
    }
}