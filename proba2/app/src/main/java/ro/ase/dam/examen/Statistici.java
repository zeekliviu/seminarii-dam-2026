package ro.ase.dam.examen;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Statistici {
    private Statistici() {}

    public static Map<String, Integer> totaluri(List<Comanda> lista) {
        Map<String, Integer> rezultat = new LinkedHashMap<>();
        // R7
        for (Comanda element : lista) {
            if (element.isFinalizata()) {
                String eticheta = TipPrintare.etichetaDin(element.getTipPrintare());
                rezultat.merge(eticheta, element.getNrPagini(), Integer::sum);
            }
        }
        return rezultat;
    }
}
