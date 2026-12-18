package app.foka.model.foka.service;

import app.foka.model.foka.system.ArquivoHosts;
import app.foka.model.foka.system.Comandos;
import app.foka.model.foka.system.Vigia;
import java.io.IOException;
import java.util.List;

public class BloqueioService {

    private final ArquivoHosts hosts;

    public BloqueioService(ArquivoHosts hosts){
        this.hosts = hosts;
    }

    public synchronized void ligar (List<String> dominios) throws IOException{
        Vigia.iniciar(); //antes do block
        hosts.aplicar(dominios);
        Comandos.executar("ipconfig", "/flushdns");
    }

    public synchronized boolean desligar() throws IOException{
        if (!hosts.temBloqueio()) return false;
        hosts.remover();
        Comandos.executar("ipconfig", "/flushdns");
        return true;
    }

}
