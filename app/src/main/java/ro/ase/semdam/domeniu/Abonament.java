package ro.ase.semdam.domeniu;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.google.firebase.database.DataSnapshot;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Entity(tableName = "abonamente")
public class Abonament implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String nume;
    private String observatii;
    private double cost;
    private int nrPersoane;
    private Frecventa frecventa;
    private boolean activ;
    private LocalDate dataReinnoire;

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getObservatii() {
        return observatii;
    }

    public void setObservatii(String observatii) {
        this.observatii = observatii;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public int getNrPersoane() {
        return nrPersoane;
    }

    public void setNrPersoane(int nrPersoane) {
        this.nrPersoane = nrPersoane;
    }

    public Frecventa getFrecventa() {
        return frecventa;
    }

    public void setFrecventa(Frecventa frecventa) {
        this.frecventa = frecventa;
    }

    public boolean isActiv() {
        return activ;
    }

    public void setActiv(boolean activ) {
        this.activ = activ;
    }

    public LocalDate getDataReinnoire() {
        return dataReinnoire;
    }

    public void setDataReinnoire(LocalDate dataReinnoire) {
        this.dataReinnoire = dataReinnoire;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @Ignore
    public Abonament(String nume, String observatii, double cost, int nrPersoane, Frecventa frecventa, boolean activ, LocalDate dataReinnoire) {
        this.nume = nume;
        this.observatii = observatii;
        this.cost = cost;
        this.nrPersoane = nrPersoane;
        this.frecventa = frecventa;
        this.activ = activ;
        this.dataReinnoire = dataReinnoire;
    }

    public Abonament(long id, String nume, String observatii, double cost, int nrPersoane, Frecventa frecventa, boolean activ, LocalDate dataReinnoire) {
        this.id = id;
        this.nume = nume;
        this.observatii = observatii;
        this.cost = cost;
        this.nrPersoane = nrPersoane;
        this.frecventa = frecventa;
        this.activ = activ;
        this.dataReinnoire = dataReinnoire;
    }

    @Override
    public String toString() {
        return "Abonament{" +
                "nume='" + nume + '\'' +
                ", observatii='" + observatii + '\'' +
                ", cost=" + cost +
                ", nrPersoane=" + nrPersoane +
                ", frecventa=" + frecventa +
                ", activ=" + activ +
                ", dataReinnoire=" + dataReinnoire +
                '}';
    }

    public Map<String, Object> pentruFirebase() {
        Map<String, Object> m = new HashMap<>();
        m.put("nume", nume);
        m.put("observatii", observatii);
        m.put("cost", cost);
        m.put("nrPersoane", nrPersoane);
        m.put("frecventa", Frecventa.etichetaDin(frecventa));
        m.put("activ", activ);
        m.put("dataReinnoire", dataReinnoire.toString());
        return m;
    }
    public static Abonament dinFirebase(DataSnapshot copil) {
        if(copil == null) {
            return null;
        }
        String nume = copil.child("nume").getValue(String.class);
        String observatii = copil.child("observatii").getValue(String.class);
        Double cost = copil.child("cost").getValue(Double.class);
        Integer nrPersoane = copil.child("nrPersoane").getValue(Integer.class);
        String frecventa = copil.child("frecventa").getValue(String.class);
        Boolean activ = copil.child("activ").getValue(Boolean.class);
        String dataReinnoire = copil.child("dataReinnoire").getValue(String.class);
        if(nume == null || observatii == null || cost == null || nrPersoane == null || frecventa == null || activ == null || dataReinnoire == null) {
            return null;
        }
        return new Abonament(nume, observatii, cost, nrPersoane, Frecventa.dinEticheta(frecventa), activ, LocalDate.parse(dataReinnoire));
    }
}
