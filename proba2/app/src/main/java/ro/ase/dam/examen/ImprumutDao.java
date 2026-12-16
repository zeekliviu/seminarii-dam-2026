package ro.ase.dam.examen;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ImprumutDao {
    @Query("SELECT * FROM imprumuturi ORDER BY id")
    List<Imprumut> toate();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void adaugaExemple(List<Imprumut> exemple);

    @Update
    void update(Imprumut element);

    // R4
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Imprumut element);

    @Query("SELECT * FROM imprumuturi WHERE returnat = 0")
    List<Imprumut> nereturnate();

    @Query("SELECT * FROM imprumuturi WHERE valoareGarantie > :prag")
    List<Imprumut> dupaGarantie(double prag);
}
