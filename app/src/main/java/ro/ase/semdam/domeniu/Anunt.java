package ro.ase.semdam.domeniu;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.google.firebase.database.DataSnapshot;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Entity(tableName = "anunturi")
public class Anunt implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String titlu;
    private String descriere;
    private double pret;
    private int cantitate;
    private Categorie categorie;
    private boolean nou;
    private LocalDate dataPublicare;

    public String getTitlu() {
        return titlu;
    }

    public void setTitlu(String titlu) {
        this.titlu = titlu;
    }

    public String getDescriere() {
        return descriere;
    }

    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    public double getPret() {
        return pret;
    }

    public void setPret(double pret) {
        this.pret = pret;
    }

    public int getCantitate() {
        return cantitate;
    }

    public void setCantitate(int cantitate) {
        this.cantitate = cantitate;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public boolean isNou() {
        return nou;
    }

    public void setNou(boolean nou) {
        this.nou = nou;
    }

    public LocalDate getDataPublicare() {
        return dataPublicare;
    }

    public void setDataPublicare(LocalDate dataPublicare) {
        this.dataPublicare = dataPublicare;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @Ignore
    public Anunt(String titlu, String descriere, double pret, int cantitate, Categorie categorie, boolean nou, LocalDate dataPublicare) {
        this.titlu = titlu;
        this.descriere = descriere;
        this.pret = pret;
        this.cantitate = cantitate;
        this.categorie = categorie;
        this.nou = nou;
        this.dataPublicare = dataPublicare;
    }

    public Anunt(long id, String titlu, String descriere, double pret, int cantitate, Categorie categorie, boolean nou, LocalDate dataPublicare) {
        this.id = id;
        this.titlu = titlu;
        this.descriere = descriere;
        this.pret = pret;
        this.cantitate = cantitate;
        this.categorie = categorie;
        this.nou = nou;
        this.dataPublicare = dataPublicare;
    }

    @Override
    public String toString() {
        return "Anunt{" +
                "titlu='" + titlu + '\'' +
                ", descriere='" + descriere + '\'' +
                ", pret=" + pret +
                ", cantitate=" + cantitate +
                ", categorie=" + categorie +
                ", nou=" + nou +
                ", dataPublicare=" + dataPublicare +
                '}';
    }


    public Map<String, Object> pentruFirebase() {
        Map<String, Object> m = new HashMap<>();
        m.put("titlu", titlu);
        m.put("descriere", descriere);
        m.put("pret", pret);
        m.put("cantitate", cantitate);
        m.put("categorie", Categorie.etichetaDin(categorie));
        m.put("nou", nou);
        m.put("dataPublicare", dataPublicare.toString());
        return m;
    }

    public static Anunt dinFirebase(DataSnapshot copil) {
        if(copil == null) {
            return null;
        }
        String titlu = copil.child("titlu").getValue(String.class);
        String descriere = copil.child("descriere").getValue(String.class);
        Double pret = copil.child("pret").getValue(Double.class);
        Integer cantitate = copil.child("cantitate").getValue(Integer.class);
        String categorie = copil.child("categorie").getValue(String.class);
        Boolean nou = copil.child("nou").getValue(Boolean.class);
        String dataPublicare = copil.child("dataPublicare").getValue(String.class);
        if(titlu == null || descriere == null || pret == null || cantitate == null || categorie == null || nou == null || dataPublicare == null)
        {
            return null;
        }
        return new Anunt(titlu, descriere, pret, cantitate, Categorie.dinEticheta(categorie), nou, LocalDate.parse(dataPublicare));
    }
}
