package ro.ase.dam.examen;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Entity(tableName = "comenzi")
public class Comanda {
    @PrimaryKey
    private long id;
    private String numeClient;
    private String denumireDocument;
    private int nrPagini;
    private double cost;
    private TipPrintare tipPrintare;
    private boolean finalizata;
    private LocalDate dataComanda;

    public Comanda(long id, String numeClient, String denumireDocument, int nrPagini,
                    double cost, TipPrintare tipPrintare, boolean finalizata, LocalDate dataComanda) {
        this.id = id;
        this.numeClient = numeClient;
        this.denumireDocument = denumireDocument;
        this.nrPagini = nrPagini;
        this.cost = cost;
        this.tipPrintare = tipPrintare;
        this.finalizata = finalizata;
        this.dataComanda = dataComanda;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNumeClient() { return numeClient; }
    public void setNumeClient(String numeClient) { this.numeClient = numeClient; }
    public String getDenumireDocument() { return denumireDocument; }
    public void setDenumireDocument(String denumireDocument) { this.denumireDocument = denumireDocument; }
    public int getNrPagini() { return nrPagini; }
    public void setNrPagini(int nrPagini) { this.nrPagini = nrPagini; }
    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }
    public TipPrintare getTipPrintare() { return tipPrintare; }
    public void setTipPrintare(TipPrintare tipPrintare) { this.tipPrintare = tipPrintare; }
    public boolean isFinalizata() { return finalizata; }
    public void setFinalizata(boolean finalizata) { this.finalizata = finalizata; }
    public LocalDate getDataComanda() { return dataComanda; }
    public void setDataComanda(LocalDate dataComanda) { this.dataComanda = dataComanda; }

    public Map<String, Object> pentruFirebase() {
        Map<String, Object> date = new HashMap<>();
        // R2
        date.put("numeClient", numeClient);
        date.put("denumireDocument", denumireDocument);
        date.put("nrPagini", nrPagini);
        date.put("cost", cost);
        date.put("tipPrintare", TipPrintare.etichetaDin(tipPrintare));
        date.put("finalizata", finalizata);
        date.put("dataComanda", dataComanda.toString());
        return date;
    }

    @NonNull
    @Override
    public String toString() {
        return denumireDocument + " · " + numeClient + "\n" + TipPrintare.etichetaDin(tipPrintare)
                + " · Pagini: " + nrPagini + (finalizata ? " · Finalizată" : " · Nefinalizată");
    }
}
