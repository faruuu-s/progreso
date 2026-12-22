package com.george.progreso;

import java.util.List;

/** Edita esta lista para cambiar las medallas. */
public final class Medallas {
    public enum Tipo { MANUAL, ESPECIES, SHINIES }
    public record Medalla(String id, String nombre, Tipo tipo, int meta, int color) {}

    public static final List<Medalla> TODAS = List.of(
            // De gimnasio: se entregan con /progreso medalla dar
            new Medalla("roca", "Medalla Roca", Tipo.MANUAL, 1, 0xFFB8A16B),
            new Medalla("agua", "Medalla Agua", Tipo.MANUAL, 1, 0xFF4F9DF7),
            new Medalla("electrica", "Medalla Electrica", Tipo.MANUAL, 1, 0xFFF7D02C),
            new Medalla("planta", "Medalla Planta", Tipo.MANUAL, 1, 0xFF6FCF5A),
            new Medalla("veneno", "Medalla Veneno", Tipo.MANUAL, 1, 0xFFB05AC0),
            new Medalla("psiquica", "Medalla Psiquica", Tipo.MANUAL, 1, 0xFFF95587),
            new Medalla("fuego", "Medalla Fuego", Tipo.MANUAL, 1, 0xFFEE8130),
            new Medalla("tierra", "Medalla Tierra", Tipo.MANUAL, 1, 0xFFC9A04A),
            // Automaticas
            new Medalla("novato", "Novato: 10 especies", Tipo.ESPECIES, 10, 0xFFCD7F32),
            new Medalla("experto", "Experto: 50 especies", Tipo.ESPECIES, 50, 0xFFC0C0C0),
            new Medalla("maestro", "Maestro: 150 especies", Tipo.ESPECIES, 150, 0xFFFFD700),
            new Medalla("brillante", "Primer shiny", Tipo.SHINIES, 1, 0xFF7FFFD4));

    public static boolean existeManual(String id) {
        return TODAS.stream().anyMatch(m -> m.tipo() == Tipo.MANUAL && m.id().equals(id));
    }

    private Medallas() {}
}
