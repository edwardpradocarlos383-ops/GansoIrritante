package com.ganso;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Opções do servidor: config/ganso.json (criado sozinho na primeira vez). */
public final class Config {
    /** 1.0 = normal. 2.0 = o dobro de travessuras. 0.5 = metade. */
    public double intensidade = 1.0;
    /** O ganso troca de vítima sozinho entre os jogadores online. */
    public boolean variarAlvo = true;
    /** Tempo médio, em minutos, que ele fica com a mesma vítima. */
    public double trocarAlvoMinutos = 3.0;
    public int maxPorJogador = 2;
    public int maxNoMundo = 20;
    public boolean roubarArmadura = true;
    public boolean sequestro = true;
    public boolean minieventos = true;
    /** false = o ganso só fala no chat para o alvo e quem está perto. */
    public boolean chatParaTodos = false;
    public int raioChat = 48;

    private static Config atual = new Config();

    public static Config get() {
        return atual;
    }

    public static void carregar() {
        Path arquivo = FabricLoader.getInstance().getConfigDir().resolve("ganso.json");
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (Files.exists(arquivo)) {
                try (Reader leitor = Files.newBufferedReader(arquivo)) {
                    Config lida = gson.fromJson(leitor, Config.class);
                    if (lida != null) {
                        atual = lida;
                    }
                }
            }
            atual.intensidade = Math.max(0.2, Math.min(5.0, atual.intensidade));
            atual.trocarAlvoMinutos = Math.max(0.5, Math.min(60.0, atual.trocarAlvoMinutos));
            atual.maxPorJogador = Math.max(1, atual.maxPorJogador);
            atual.raioChat = Math.max(8, atual.raioChat);
            Files.writeString(arquivo, gson.toJson(atual));
        } catch (Exception e) {
            System.err.println("[ganso] Não consegui ler/gravar ganso.json: " + e);
        }
    }
}
