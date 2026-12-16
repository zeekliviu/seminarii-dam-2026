package ro.ase.dam.examen;

public enum Sectiune {
    INFORMATICA("Informatică"),
    ECONOMIE("Economie"),
    STATISTICA("Statistică"),
    MARKETING("Marketing");

    private final String eticheta;

    Sectiune(String eticheta) {
        this.eticheta = eticheta;
    }

    public static String etichetaDin(Sectiune valoare) {
        return valoare.eticheta;
    }
}
