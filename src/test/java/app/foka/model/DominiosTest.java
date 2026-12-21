package app.foka.model;

import app.foka.model.foka.model.Dominios;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DominiosTest {

    @Test
    void limpaEndereco() {
        assertEquals("youtube.com", Dominios.normalizar(" https://www.YouTube.com/watch?v=1 "));
    }

    @Test
    void removeWwwEPorta() {
        assertEquals("exemplo.com", Dominios.normalizar("www.exemplo.com:8080/a"));
    }

    @Test
    void mantemSubdominio() {
        assertEquals("mail.google.com", Dominios.normalizar("mail.google.com"));
    }

    @Test
    void converteAcentos() {
        assertEquals("xn--caf-dma.com", Dominios.normalizar("café.com"));
    }

    @Test
    void recusaVazio() {
        assertThrows(IllegalArgumentException.class, () -> Dominios.normalizar(""));
    }

    @Test
    void recusaSemPonto() {
        assertThrows(IllegalArgumentException.class, () -> Dominios.normalizar("localhost"));
    }

    @Test
    void recusaInjecaoDeLinha() {
        assertThrows(IllegalArgumentException.class,
                () -> Dominios.normalizar("a.com\n1.2.3.4 banco.com"));
    }

    @Test
    void recusaEspaco() {
        assertThrows(IllegalArgumentException.class, () -> Dominios.normalizar("a b.com"));
    }

    @Test
    void validoConfereOFormato() {
        assertTrue(Dominios.valido("a.com"));
        assertFalse(Dominios.valido("-a.com"));
    }
}