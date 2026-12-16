package ro.ase.dam.examen;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ComandaDao {
    @Query("SELECT * FROM comenzi ORDER BY id")
    List<Comanda> toate();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void adaugaExemple(List<Comanda> exemple);

    @Update
    void update(Comanda element);

    // R4
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Comanda element);

    @Query("SELECT * FROM comenzi WHERE finalizata = 1")
    List<Comanda> finalizate();

    @Query("SELECT * FROM comenzi WHERE cost < :prag")
    List<Comanda> dupaCost(double prag);
}
