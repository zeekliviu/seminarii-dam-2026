package ro.ase.dam.examen;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Entity(tableName = "imprumuturi")
public class Imprumut {
    @PrimaryKey
    private long id;
    private String numeStudent;
    private String titluCarte;
    private int nrExemplare;
    private double valoareGarantie;
    private Sectiune sectiune;
    private boolean returnat;
    private LocalDate dataImprumut;

    public Imprumut(long id, String numeStudent, String titluCarte, int nrExemplare,
                    double valoareGarantie, Sectiune sectiune, boolean returnat, LocalDate dataImprumut) {
        this.id = id;
        this.numeStudent = numeStudent;
        this.titluCarte = titluCarte;
        this.nrExemplare = nrExemplare;
        this.valoareGarantie = valoareGarantie;
        this.sectiune = sectiune;
        this.returnat = returnat;
        this.dataImprumut = dataImprumut;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNumeStudent() { return numeStudent; }
    public void setNumeStudent(String numeStudent) { this.numeStudent = numeStudent; }
    public String getTitluCarte() { return titluCarte; }
    public void setTitluCarte(String titluCarte) { this.titluCarte = titluCarte; }
    public int getNrExemplare() { return nrExemplare; }
    public void setNrExemplare(int nrExemplare) { this.nrExemplare = nrExemplare; }
    public double getValoareGarantie() { return valoareGarantie; }
    public void setValoareGarantie(double valoareGarantie) { this.valoareGarantie = valoareGarantie; }
    public Sectiune getSectiune() { return sectiune; }
    public void setSectiune(Sectiune sectiune) { this.sectiune = sectiune; }
    public boolean isReturnat() { return returnat; }
    public void setReturnat(boolean returnat) { this.returnat = returnat; }
    public LocalDate getDataImprumut() { return dataImprumut; }
    public void setDataImprumut(LocalDate dataImprumut) { this.dataImprumut = dataImprumut; }

    public Map<String, Object> pentruFirebase() {
        Map<String, Object> date = new HashMap<>();
        // R2
        date.put("numeStudent", numeStudent);
        date.put("titluCarte", titluCarte);
        date.put("nrExemplare", nrExemplare);
        date.put("valoareGarantie", valoareGarantie);
        date.put("sectiune", Sectiune.etichetaDin(sectiune));
        date.put("returnat", returnat);
        date.put("dataImprumut", dataImprumut.toString());
        return date;
    }

    @NonNull
    @Override
    public String toString() {
        return titluCarte + " · " + numeStudent + "\n" + Sectiune.etichetaDin(sectiune)
                + " · Exemplare: " + nrExemplare + (returnat ? " · Returnat" : " · Nereturnat");
    }
}
