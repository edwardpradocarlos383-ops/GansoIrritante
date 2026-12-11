package com.ganso;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;

public final class Comandos {
    /** Tag do jogador que não quer gansos. */
    private static final String RECUSA = "ganso_recusa";

    public static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
        var evento = Commands.literal("evento")
                .executes(c -> evento(c, null));
        for (Minievento.Tipo tipo : Minievento.Tipo.values()) {
            evento.then(Commands.literal(tipo.comando).executes(c -> evento(c, tipo)));
        }
        dispatcher.register(Commands.literal("ganso")
                .then(Commands.literal("invocar")
                        .executes(c -> invocar(c, "Ganso"))
                        .then(Commands.argument("nome", StringArgumentType.greedyString())
                                .executes(c -> invocar(c, StringArgumentType.getString(c, "nome")))))
                .then(Commands.literal("nome")
                        .then(Commands.argument("nome", StringArgumentType.greedyString())
                                .executes(c -> renomear(c, StringArgumentType.getString(c, "nome")))))
                .then(Commands.literal("remover").executes(Comandos::remover))
                .then(Commands.literal("paz").executes(Comandos::paz))
                .then(Commands.literal("recusar").executes(Comandos::recusar))
                .then(Commands.literal("enviar")
                        .then(Commands.argument("jogador", EntityArgument.player())
                                .executes(Comandos::enviar)))
                .then(evento));
    }

    private static List<Ganso> todos(CommandSourceStack source) {
        List<Ganso> lista = new ArrayList<>();
        for (ServerLevel level : source.getServer().getAllLevels()) {
            lista.addAll(level.getEntities(GansoMod.GANSO, g -> true));
        }
        return lista;
    }

    /** Gansos que o jogador invocou. */
    private static List<Ganso> meus(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        return todos(c.getSource()).stream().filter(g -> g.ehMeu(player)).toList();
    }

    private static int invocar(CommandContext<CommandSourceStack> c, String nome) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        if (player.getTags().contains(RECUSA)) {
            c.getSource().sendFailure(Component.literal("Você recusou gansos. Use /ganso recusar de novo para aceitar."));
            return 0;
        }
        List<Ganso> todos = todos(c.getSource());
        if (todos.stream().filter(g -> g.ehMeu(player)).count() >= Config.get().maxPorJogador) {
            c.getSource().sendFailure(Component.literal("Você já invocou gansos demais."));
            return 0;
        }
        if (todos.size() >= Config.get().maxNoMundo) {
            c.getSource().sendFailure(Component.literal("Já tem ganso demais no mundo."));
            return 0;
        }
        ServerLevel level = (ServerLevel) player.level();
        Ganso ganso = GansoMod.GANSO.create(level, EntitySpawnReason.COMMAND);
        if (ganso == null) {
            return 0;
        }
        ganso.snapTo(player.getX() + 1.5, player.getY(), player.getZ() + 1.5, player.getYRot(), 0.0F);
        ganso.setDono(player);
        ganso.setCriador(player);
        ganso.setNome(nome);
        level.addFreshEntity(ganso);
        ganso.falar("Cheguei. Pode comemorar");
        return 1;
    }

    private static int renomear(CommandContext<CommandSourceStack> c, String nome) throws CommandSyntaxException {
        List<Ganso> gansos = meus(c);
        if (gansos.isEmpty()) {
            c.getSource().sendFailure(Component.literal("Você não tem nenhum ganso."));
            return 0;
        }
        gansos.forEach(g -> g.setNome(nome));
        gansos.get(0).falar("Nome novo, mesma falta de educação");
        return gansos.size();
    }

    private static int remover(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        List<Ganso> gansos = meus(c);
        gansos.forEach(Ganso::irEmbora);
        c.getSource().sendSuccess(() -> Component.literal("Gansos removidos: " + gansos.size()), false);
        return gansos.size();
    }

    /** Trégua de 1 minuto para quem está sendo azucrinado (recarga de 5 minutos). */
    private static int paz(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        int calmos = 0;
        for (Ganso g : todos(c.getSource())) {
            if (g.ehDono(player) && g.pedirPaz()) {
                calmos++;
            }
        }
        if (calmos == 0) {
            c.getSource().sendFailure(Component.literal("Sem ganso para acalmar agora (ou a trégua está em recarga)."));
        }
        return calmos;
    }

    /** Liga/desliga: nenhum ganso azucrina você. Quem tem a tag também não recebe ganso enviado. */
    private static int recusar(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        if (player.getTags().contains(RECUSA)) {
            player.removeTag(RECUSA);
            c.getSource().sendSuccess(() -> Component.literal("Gansos liberados de novo. Boa sorte."), false);
        } else {
            player.addTag(RECUSA);
            for (Ganso g : todos(c.getSource())) {
                if (g.ehMeu(player)) {
                    g.irEmbora();
                } else if (g.ehDono(player)) {
                    g.trocarAlvo(); // o ganso de outro jogador procura outra vítima
                }
            }
            c.getSource().sendSuccess(() -> Component.literal("Gansos recusados. Eles foram embora."), false);
        }
        return 1;
    }

    /** Manda um dos seus gansos azucrinar outro jogador. */
    private static int enviar(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer eu = c.getSource().getPlayerOrException();
        ServerPlayer alvo = EntityArgument.getPlayer(c, "jogador");
        if (alvo == eu) {
            c.getSource().sendFailure(Component.literal("Esse é você mesmo. Use /ganso invocar."));
            return 0;
        }
        if (alvo.getTags().contains(RECUSA)) {
            c.getSource().sendFailure(Component.literal(alvo.getName().getString() + " recusou gansos."));
            return 0;
        }
        List<Ganso> todos = todos(c.getSource());
        Ganso ganso = todos.stream().filter(g -> g.ehMeu(eu) && !g.ehDono(alvo)).findFirst().orElse(null);
        if (ganso == null) {
            c.getSource().sendFailure(Component.literal("Você não tem um ganso livre para enviar."));
            return 0;
        }
        ganso.definirAlvo(alvo);
        alvo.sendSystemMessage(Component.literal(eu.getName().getString()
                + " mandou um ganso pra você. Use /ganso paz para uma trégua ou /ganso recusar para dispensar."));
        ganso.falar("Fui enviado por " + eu.getName().getString() + ". Nada pessoal");
        return 1;
    }

    private static int evento(CommandContext<CommandSourceStack> c, Minievento.Tipo tipo) throws CommandSyntaxException {
        List<Ganso> gansos = meus(c);
        for (Ganso g : gansos) {
            if (g.iniciarEvento(tipo)) {
                return 1;
            }
        }
        c.getSource().sendFailure(Component.literal("Sem ganso disponível (ou já tem um evento rolando)."));
        return 0;
    }
}
