package br.com.programandofodacci.hazescontrapomberos.controllers;

import java.util.HashMap;
import java.util.Map;
import br.com.programandofodacci.hazescontrapomberos.utils.CLADAP;
import com.google.gson.Gson;

public class OpcoesDeJogo {
    private static final String DIR = System.getProperty("user.dir") + "/";
    private static CLADAP cladap;
    private static final String CONFIG_CAMINHO = cladap.formatarCaminho("");
    private static Map<String, Integer> tamanho = null;

    public OpcoesDeJogo() {
//        String configs = cladap.lerArquivosGrandes(local);
        tamanho = new HashMap<>();
    }
    
    
}
