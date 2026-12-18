package app.foka.model.foka.model;

import java.net.IDN;
import java.util.Locale;
import java.util.regex.Pattern;

public final class Dominios {


    private static final Pattern VALIDO = Pattern.compile("^(?=.{1,253}$)([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\\.)+([a-z]{2,63}|xn--[a-z0-9-]{2,59})$");

    private Dominios() {}

    public static boolean valido(String dominio){
        return VALIDO.matcher(dominio).matches();
    }

    //metodo que resume URL
    public static String normalizar(String entrada){
        String d = entrada.trim().toLowerCase(Locale.ROOT)
                .replaceFirst("^[a-z]+://", "")
                .split("[/?#:]", 2)[0]
                .replaceFirst("^www\\.", "");
        d = IDN.toASCII(d); // trata acentos

        if (!valido(d)) throw new IllegalArgumentException("Domíni Inválido");
        return d;

    }

}
