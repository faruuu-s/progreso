package com.george.progreso;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.pokedex.CaughtCount;
import com.cobblemon.mod.common.api.pokedex.CaughtPercent;
import com.cobblemon.mod.common.api.pokedex.PokedexManager;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ProgresoMod implements ModInitializer {
    @Override
    public void onInitialize() {
        Armadura.registrar();
        PayloadTypeRegistry.playC2S().register(Red.Pedir.TYPE, Red.Pedir.CODEC);
        PayloadTypeRegistry.playS2C().register(Red.Datos.TYPE, Red.Datos.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(Red.Pedir.TYPE, (payload, context) ->
                context.server().execute(() -> enviar(context.player())));

        CommandRegistrationCallback.EVENT.register((dispatcher, registros, entorno) -> dispatcher.register(
                Commands.literal("progreso")
                        .executes(c -> { enviar(c.getSource().getPlayerOrException()); return 1; })
                        .then(Commands.literal("medalla").requires(s -> s.hasPermission(2))
                                .then(accion("dar", true))
                                .then(accion("quitar", false)))));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack> accion(String nombre, boolean valor) {
        return Commands.literal(nombre)
                .then(Commands.argument("jugador", EntityArgument.player())
                        .then(Commands.argument("medalla", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(
                                        Medallas.TODAS.stream()
                                                .filter(m -> m.tipo() == Medallas.Tipo.MANUAL)
                                                .map(Medallas.Medalla::id), b))
                                .executes(c -> {
                                    ServerPlayer jugador = EntityArgument.getPlayer(c, "jugador");
                                    String id = StringArgumentType.getString(c, "medalla");
                                    if (!Medallas.existeManual(id)) {
                                        c.getSource().sendFailure(Component.literal("No existe la medalla de gimnasio: " + id));
                                        return 0;
                                    }
                                    Guardado.de(c.getSource().getServer()).poner(jugador.getUUID(), id, valor);
                                    c.getSource().sendSuccess(() -> Component.literal(
                                            "Medalla " + id + (valor ? " entregada a " : " quitada a ")
                                                    + jugador.getGameProfile().getName()), true);
                                    return 1;
                                })));
    }

    private static void enviar(ServerPlayer jugador) {
        ListTag lista = new ListTag();
        int shinies = 0;
        for (Pokemon p : Cobblemon.INSTANCE.getStorage().getParty(jugador)) {
            shinies += agregar(lista, p);
        }
        for (Pokemon p : Cobblemon.INSTANCE.getStorage().getPC(jugador)) {
            shinies += agregar(lista, p);
        }

        PokedexManager dex = Cobblemon.INSTANCE.getPlayerDataManager().getPokedexData(jugador);
        int especies = dex.getGlobalCalculatedValue(CaughtCount.INSTANCE);
        float porcentajeDex = dex.getGlobalCalculatedValue(CaughtPercent.INSTANCE);

        Guardado guardado = Guardado.de(jugador.server);
        CompoundTag medallas = new CompoundTag();
        for (Medallas.Medalla m : Medallas.TODAS) {
            int valor = switch (m.tipo()) {
                case MANUAL -> guardado.tiene(jugador.getUUID(), m.id()) ? 1 : 0;
                case ESPECIES -> especies;
                case SHINIES -> shinies;
            };
            // Una medalla automatica ganada no se pierde si luego liberas Pokemon
            if (valor >= m.meta() && m.tipo() != Medallas.Tipo.MANUAL) {
                guardado.poner(jugador.getUUID(), m.id(), true);
            }
            medallas.putBoolean(m.id(), valor >= m.meta() || guardado.tiene(jugador.getUUID(), m.id()));
        }

        CompoundTag datos = new CompoundTag();
        datos.put("pokemon", lista);
        datos.put("medallas", medallas);
        datos.putInt("shinies", shinies);
        datos.putInt("especies", especies);
        datos.putFloat("dex", porcentajeDex);
        ServerPlayNetworking.send(jugador, new Red.Datos(datos));
    }

    private static int agregar(ListTag lista, Pokemon p) {
        if (p == null) return 0;
        CompoundTag t = new CompoundTag();
        t.putString("especie", p.getSpecies().getResourceIdentifier().getPath());
        t.putInt("nivel", p.getLevel());
        t.putBoolean("shiny", p.getShiny());
        lista.add(t);
        return p.getShiny() ? 1 : 0;
    }
}
