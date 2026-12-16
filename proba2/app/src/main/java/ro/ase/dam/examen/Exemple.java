package ro.ase.dam.examen;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static ro.ase.dam.examen.TipPrintare.*;

public final class Exemple {
    private Exemple() {}

    public static List<Comanda> initiale() {
        return Arrays.asList(
                new Comanda(1, "Ana", "Proiect de semestru", 21, 9.0, ALB_NEGRU, true, LocalDate.of(2026, 11, 18)),
                new Comanda(2, "Matei", "Portofoliu", 14, 12.0, COLOR, false, LocalDate.of(2026, 11, 24)),
                new Comanda(3, "Radu", "Album", 42, 18.0, FOTO, true, LocalDate.of(2026, 11, 25)),
                new Comanda(4, "Daria", "Raport", 7, 6.0, ALB_NEGRU, false, LocalDate.of(2026, 12, 2)),
                new Comanda(5, "Ioana", "Conferință", 28, 16.0, AFIS, false, LocalDate.of(2026, 12, 7)),
                new Comanda(6, "Luca", "Planșe", 7, 10.0, COLOR, true, LocalDate.of(2026, 12, 9)));
    }

    public static List<Comanda> lot() {
        return Arrays.asList(
                new Comanda(7, "Mara", "Portrete", 35, 17.0, FOTO, false, LocalDate.of(2026, 12, 10)),
                new Comanda(8, "Victor", "Broșură", 14, 13.0, COLOR, true, LocalDate.of(2026, 12, 11)),
                new Comanda(9, "Andrei", "Suport de curs", 14, 8.0, ALB_NEGRU, false, LocalDate.of(2026, 12, 12)),
                new Comanda(10, "Irina", "Festival", 7, 5.0, AFIS, true, LocalDate.of(2026, 12, 13)));
    }
}
