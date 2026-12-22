package com.george.progreso;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.UUID;

/** Medallas de gimnasio guardadas con el mundo. */
public class Guardado extends SavedData {
    private CompoundTag jugadores = new CompoundTag();

    private static final Factory<Guardado> FACTORY = new Factory<>(Guardado::new, Guardado::cargar, null);

    public static Guardado de(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, "progreso_medallas");
    }

    private static Guardado cargar(CompoundTag tag, HolderLookup.Provider registros) {
        Guardado g = new Guardado();
        g.jugadores = tag.getCompound("jugadores").copy();
        return g;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registros) {
        tag.put("jugadores", jugadores.copy());
        return tag;
    }

    public boolean tiene(UUID jugador, String medalla) {
        return jugadores.getCompound(jugador.toString()).getBoolean(medalla);
    }

    public void poner(UUID jugador, String medalla, boolean valor) {
        CompoundTag t = jugadores.getCompound(jugador.toString());
        t.putBoolean(medalla, valor);
        jugadores.put(jugador.toString(), t);
        setDirty();
    }
}
