package ro.ase.dam.examen;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static ro.ase.dam.examen.Sectiune.*;

public final class Exemple {
    private Exemple() {}

    public static List<Imprumut> initiale() {
        return Arrays.asList(
                new Imprumut(1, "Ana", "Algoritmi", 3, 45, INFORMATICA, false, LocalDate.of(2026, 11, 18)),
                new Imprumut(2, "Matei", "Piețe", 2, 60, ECONOMIE, false, LocalDate.of(2026, 11, 24)),
                new Imprumut(3, "Radu", "Eșantionare", 6, 90, STATISTICA, true, LocalDate.of(2026, 11, 25)),
                new Imprumut(4, "Daria", "Baze de date", 1, 30, INFORMATICA, false, LocalDate.of(2026, 12, 2)),
                new Imprumut(5, "Ioana", "Branduri", 4, 80, MARKETING, false, LocalDate.of(2026, 12, 7)),
                new Imprumut(6, "Luca", "Macroeconomie", 1, 50, ECONOMIE, true, LocalDate.of(2026, 12, 9)));
    }

    public static List<Imprumut> lot() {
        return Arrays.asList(
                new Imprumut(7, "Mara", "Serii de timp", 5, 85, STATISTICA, false, LocalDate.of(2026, 12, 10)),
                new Imprumut(8, "Victor", "Microeconomie", 2, 65, ECONOMIE, true, LocalDate.of(2026, 12, 11)),
                new Imprumut(9, "Andrei", "Rețele", 2, 40, INFORMATICA, false, LocalDate.of(2026, 12, 12)),
                new Imprumut(10, "Irina", "Publicitate", 1, 25, MARKETING, true, LocalDate.of(2026, 12, 13)));
    }
}
