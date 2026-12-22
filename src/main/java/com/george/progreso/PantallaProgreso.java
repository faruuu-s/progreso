package com.george.progreso;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;

public class PantallaProgreso extends Screen {
    private static final int ANCHO = 300, ALTO = 200, FILA = 14;
    private final CompoundTag datos;
    private final ListTag pokemon;
    private int pestana = 0, desplazamiento = 0;
    private int x, y;

    public PantallaProgreso(CompoundTag datos) {
        super(Component.literal("Mi progreso"));
        this.datos = datos;
        this.pokemon = datos.getList("pokemon", Tag.TAG_COMPOUND);
    }

    @Override
    protected void init() {
        x = (width - ANCHO) / 2;
        y = (height - ALTO) / 2;
        String[] nombres = {"Resumen", "Medallas", "Capturados"};
        for (int i = 0; i < nombres.length; i++) {
            final int n = i;
            addRenderableWidget(Button.builder(Component.literal(nombres[i]), b -> {
                pestana = n;
                desplazamiento = 0;
            }).bounds(x + 8 + i * 96, y + 22, 92, 18).build());
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        g.fill(x - 3, y - 3, x + ANCHO + 3, y + ALTO + 3, 0xFFB3261E);
        g.fill(x, y, x + ANCHO, y + ALTO, 0xFF123D2A);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, y + 8, 0xFFFFD700);
        switch (pestana) {
            case 0 -> resumen(g);
            case 1 -> medallas(g);
            default -> capturados(g);
        }
    }

    private void resumen(GuiGraphics g) {
        int total = pokemon.size();
        int shinies = datos.getInt("shinies");
        float pShiny = total == 0 ? 0 : shinies * 100f / total;
        float pNormal = total == 0 ? 0 : 100f - pShiny;
        g.drawString(font, "Pokemon en equipo y PC: " + total, x + 14, y + 52, 0xFFFFFFFF);
        barra(g, "Shiny: " + shinies, pShiny, y + 70, 0xFF7FFFD4);
        barra(g, "Normales: " + (total - shinies), pNormal, y + 100, 0xFF8BC34A);
        barra(g, "Pokedex: " + datos.getInt("especies") + " especies", datos.getFloat("dex"), y + 130, 0xFFFFB300);
    }

    private void barra(GuiGraphics g, String texto, float porcentaje, int fy, int color) {
        g.drawString(font, texto + "  (" + String.format("%.1f", porcentaje) + "%)", x + 14, fy, 0xFFFFFFFF);
        int largo = ANCHO - 28;
        g.fill(x + 14, fy + 12, x + 14 + largo, fy + 20, 0xFF06180F);
        int lleno = (int) (largo * Math.min(porcentaje, 100f) / 100f);
        g.fill(x + 14, fy + 12, x + 14 + lleno, fy + 20, color);
    }

    private void medallas(GuiGraphics g) {
        CompoundTag ganadas = datos.getCompound("medallas");
        for (int i = 0; i < Medallas.TODAS.size(); i++) {
            Medallas.Medalla m = Medallas.TODAS.get(i);
            int cx = x + 14 + (i % 2) * 140;
            int cy = y + 52 + (i / 2) * 22;
            boolean si = ganadas.getBoolean(m.id());
            g.fill(cx, cy, cx + 12, cy + 12, si ? m.color() : 0xFF3A3A3A);
            g.drawString(font, m.nombre(), cx + 17, cy + 2, si ? 0xFFFFFFFF : 0xFF777777);
        }
    }

    private int visibles() { return (ALTO - 66) / FILA; }

    private void capturados(GuiGraphics g) {
        if (pokemon.isEmpty()) {
            g.drawCenteredString(font, "Aun no tienes Pokemon", width / 2, y + 90, 0xFFFFFFFF);
            return;
        }
        for (int i = 0; i < visibles() && i + desplazamiento < pokemon.size(); i++) {
            CompoundTag p = pokemon.getCompound(i + desplazamiento);
            boolean shiny = p.getBoolean("shiny");
            int fy = y + 48 + i * FILA;
            Component nombre = Component.translatable("cobblemon.species." + p.getString("especie") + ".name");
            g.drawString(font, nombre, x + 14, fy, shiny ? 0xFFFFD700 : 0xFFFFFFFF);
            g.drawString(font, "Nv. " + p.getInt("nivel"), x + 170, fy, 0xFFCCCCCC);
            if (shiny) g.drawString(font, "SHINY", x + 240, fy, 0xFFFFD700);
        }
        g.drawCenteredString(font, "Rueda del raton para bajar (" + pokemon.size() + " en total)",
                width / 2, y + ALTO - 12, 0xFF999999);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (pestana == 2) {
            int max = Math.max(0, pokemon.size() - visibles());
            desplazamiento = Math.max(0, Math.min(max, desplazamiento - (int) Math.signum(scrollY) * 3));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
