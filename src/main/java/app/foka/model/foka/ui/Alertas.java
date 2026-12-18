package app.foka.model.foka.ui;

import javafx.scene.control.Alert;

public final class Alertas {
    private Alertas(){}

        public static void info (String mensagem){
            mostrar(Alert.AlertType.INFORMATION, mensagem);
        }

        public static void erro (String mensagem, Throwable causa){
            mostrar(Alert.AlertType.ERROR, mensagem + "\n\nDetalhe: " + causa);
        }

        private static void mostrar (Alert.AlertType tipo, String mensagem){
            Alert alerta = new Alert(tipo, mensagem);
            alerta.setTitle("Foka");
            alerta.setHeaderText(null);
            alerta.showAndWait();
        }





}
