# 09 - Room (persistență locală)

## Obiective

- să înțelegeți ce ține **SQLite** pe disc și ce adaugă **Room** peste el;
- să legați modelul de o tabelă (**Entity**), accesul de un **DAO** și punctul de intrare de o clasă **Database**;
- să citiți și să scrieți lista pe **executor**, fără `allowMainThreadQueries()`.

## De unde porniți

- Starea de la finalul Seminarului 7 (tag `Seminar_7-grupa1086` sau `Seminar_7-grupa1088`, ori branch-ul grupei: `git pull` sau **Clone Repository** din Android Studio - vezi [README](../README.md)). Seminarul 8 este proba practică: nu adaugă cod în proiect.
- CRUD în memorie (`List` + adapter + `AddActivity`). După acest seminar, baza e sursa care rămâne după ce închideți aplicația. SharedPreferences rămân pentru setări mici (`nr_incarcate` etc.).

## 1. De la memorie la disc

Lista din `MainActivity` trăiește în RAM. Dacă opriți procesul, dispare. **SQLite** e motorul relațional din Android: tabele, rânduri, SQL, fișier pe disc. **Room** (Jetpack) generează codul de acces:

- `@Entity` mapează o clasă la o tabelă;
- `@Dao` declară `insert` / `update` / `delete` / `query`, verificate în mare parte la compilare;
- `@Database` e punctul din care luați DAO-ul.

Fără Room ați scrie SQL și ați parcurge un `Cursor`. Room scrie tot în SQLite; prinde multe greșeli la build.

Citirea și scrierea pe disc pot dura. Le puneți pe **același executor** ca la BNR și la JSON. Metoda `allowMainThreadQueries()` există pentru demo-uri scurte și poate duce la ANR. În laborator **nu** o apelați.

Documentație: [Save data in a local database using Room](https://developer.android.com/training/data-storage/room)

## 2. Dependențe

Versiunea stabilă o luați de pe pagina [Room](https://developer.android.com/jetpack/androidx/releases/room) (sau pe cea anunțată la oră). În `app/build.gradle.kts` puteți scrie **direct** coordonatele Maven; nu e obligatoriu să editați mai întâi catalogul:

```kotlin
dependencies {
    val room = "2.8.4"
    implementation("androidx.room:room-runtime:$room")
    annotationProcessor("androidx.room:room-compiler:$room")
}
```

După Sync, Android Studio poate **actualiza singur** `gradle/libs.versions.toml` (și, de obicei, înlocuiește liniile de mai sus cu `libs.room.runtime` / `libs.room.compiler`). Dacă apare sugestia de adăugare în version catalog, acceptați-o. Runtime și compiler trebuie să rămână pe **aceeași** versiune.

Echivalentul din catalog, dacă îl scrieți voi:

```toml
room = "2.8.4"

room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
```

Pentru **Java** procesorul e `annotationProcessor`. KSP e pentru Kotlin. Sync, apoi **Build → Rebuild Project**. Dacă lipsește clasa `..._Impl`, procesorul nu a rulat: verificați linia `annotationProcessor` și rebuild.

## 3. Câmpul `id` pe model

Room are nevoie de o cheie primară. Adăugați pe `Anunt` (1088: `Abonament`) un `long id`, **înainte** de celelalte atribute, cu getter și setter.

Constructorul pe care îl folosiți deja în `AddActivity` rămâne (fără `id`: rămâne `0` până la insert). Marcați-l cu `@Ignore`, ca Room să nu îl confunde cu constructorul tabelei. Adăugați un constructor care include `id` (Room îl folosește la citire):

```java
@Ignore
public Anunt(String titlu, String descriere, double pret, int cantitate,
             Categorie categorie, boolean nou, LocalDate dataPublicare) {
    this(0, titlu, descriere, pret, cantitate, categorie, nou, dataPublicare);
}

public Anunt(long id, String titlu, String descriere, double pret, int cantitate,
             Categorie categorie, boolean nou, LocalDate dataPublicare) {
    this.id = id;
    this.titlu = titlu;
    // ... restul câmpurilor
}
```

Import: `androidx.room.Ignore`. Pe 1088, același tipar pe `Abonament` (`id` + constructorul vechi `@Ignore`).

Deasupra clasei:

```java
@Entity(tableName = "anunturi")
public class Anunt implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private long id;
    // titlu, descriere, pret, ...
}
```

1088: `@Entity(tableName = "abonamente")`.

`LocalDate` și enum-ul nu sunt tipuri SQLite. Le convertiți explicit.

## 4. Pachetul `date`

Room se sprijină pe **trei piese** (plus tipurile pe care le convertiți):

| Piesă        | La noi                                          | Rol                                                                 |
| ------------ | ----------------------------------------------- | ------------------------------------------------------------------- |
| **Entity**   | `Anunt` / `Abonament` (deja adnotat în pasul 3) | o clasă Java ↔ o **tabelă** SQLite                                  |
| **DAO**      | `AnuntDao` / `AbonamentDao`                     | metodele prin care **citiți/scrieți** în tabelă                     |
| **Database** | `AppDatabase`                                   | punctul de intrare: ține legătura cu fișierul `.db` și vă dă DAO-ul |

SQLite înțelege tipuri simple (texte, numere, …). `LocalDate` și enum-ul **nu** sunt tipuri SQLite, deci mai aveți nevoie de **converters**: metode adnotate cu `@TypeConverter` care traduc tipul vostru ↔ un tip pe care Room îl poate stoca (la noi, `String`).

Pe `ro.ase.semdam`: **New → Package** → `date`. Acolo puneți `Converters`, DAO-ul și `AppDatabase`. Enum-ul rămâne în `domeniu`, dar îi adăugați `@TypeConverter` pe metodele de etichetă.

Documentație de ansamblu: [Save data in a local database using Room](https://developer.android.com/training/data-storage/room).

### De ce `@TypeConverter`? Unde îl punem?

`@TypeConverter` marchează o metodă pe care Room o apelează automat când citește sau scrie o coloană al cărei tip Java nu e nativ SQLite. Lucrează cu metode pereche:

- tip complex → tip stocat (ex. `LocalDate` → `String`);
- tip stocat → tip complex (ex. `String` → `LocalDate`).

Metodele sunt de regulă `public static`. Room le descoperă doar dacă tipul care le conține e înregistrat cu **`@TypeConverters(...)`** pe clasa `@Database` (sau, mai rar, pe entity/DAO).

Documentație: [Referencing complex data using Room](https://developer.android.com/training/data-storage/room/referencing-data) (secțiunea despre type converters).

#### Enum: refolosim `etichetaDin` / `dinEticheta`

În baza de date păstrăm **aceeași reprezentare ca în Spinner** (ex. `"Electronice"`, nu `ELECTRONICE`). Nu mai scrieți o a doua pereche de metode de conversie, `name()` / `valueOf`, doar pentru Room: adăugați `@TypeConverter` pe metodele pe care le aveți deja și tratați `null` (Room îl poate trimite):

```java
import androidx.room.TypeConverter;

public enum Categorie {
    // ...

    @TypeConverter
    public static Categorie dinEticheta(String eticheta) {
        if (eticheta == null) {
            return null;
        }
        return switch (eticheta) {
            case "Electronice" -> ELECTRONICE;
            // ... restul cazurilor, ca până acum
        };
    }

    @TypeConverter
    public static String etichetaDin(Categorie categorie) {
        if (categorie == null) {
            return null;
        }
        return switch (categorie) {
            case ELECTRONICE -> "Electronice";
            // ... restul cazurilor, ca până acum
        };
    }
}
```

Șirurile trebuie să rămână **identice** cu cele din Spinner (și cu JSON-ul din Seminarul 7). Pe 1088: aceleași adnotări pe `Frecventa`.

#### Clasa `Converters`: de ce mai există?

Enum-ul acoperă doar `Categorie` / `Frecventa`. Pentru `LocalDate` nu aveți un loc „natural” pe model unde să puneți perechea de metode, deci o clasă dedicată (convențional `Converters`) le adună. Room nu cere acest nume; cere doar metode `@TypeConverter` și înregistrarea clasei la `@TypeConverters`.

```java
package ro.ase.semdam.date;

import androidx.room.TypeConverter;

import java.time.LocalDate;

public class Converters {

    @TypeConverter
    public static String dinLocalDate(LocalDate date) {
        return date == null ? null : date.toString();
    }

    @TypeConverter
    public static LocalDate inLocalDate(String value) {
        return value == null ? null : LocalDate.parse(value);
    }
}
```

`LocalDate.toString()` / `LocalDate.parse` folosesc formatul ISO (`yyyy-MM-dd`), același tipar ca la câmpurile din formular.

### DAO: ce este, de ce interfață, ce metode puteți scrie

**DAO** = _Data Access Object_: contractul prin care restul aplicației vorbește cu tabela, **fără** să scrieți voi `SQLiteOpenHelper` și `Cursor`. Voi declarați ce vreți (insert, update, query); **Room generează la compilare** clasa `…_Impl` care execută SQL-ul.

De aceea DAO-ul e **`interface`** (sau clasă abstractă): nu există implementare scrisă de mână. Adnotarea **`@Dao`** îi spune procesorului Room „generează implementarea pentru metodele de mai jos”.

Adnotările pe metode:

| Adnotare      | Rol                                                                        |
| ------------- | -------------------------------------------------------------------------- |
| `@Insert`     | `INSERT`; poate întoarce `long` (row id generat) sau `void`                |
| `@Update`     | `UPDATE` după cheia primară                                                |
| `@Delete`     | `DELETE` după cheia primară                                                |
| `@Query("…")` | orice SQL pe care îl scrieți voi (`SELECT`, `DELETE FROM … WHERE …`, etc.) |

Alte idei utile (nu toate le scriem azi, dar apar des):

- `@Query("SELECT * FROM anunturi WHERE nou = 1")` - filtrare;
- `@Query("SELECT * FROM anunturi WHERE id = :id") Anunt findById(long id);` - parametru legat cu `:id`;
- `@Insert(onConflict = OnConflictStrategy.REPLACE)` - ce se întâmplă la conflict pe cheie;
- `@Query("DELETE FROM anunturi") void deleteAll();` - golire tabelă.

Documentație: [Accessing data using Room DAOs](https://developer.android.com/training/data-storage/room/accessing-data).

```java
package ro.ase.semdam.date;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import ro.ase.semdam.domeniu.Anunt;

@Dao
public interface AnuntDao {
    @Query("SELECT * FROM anunturi")
    List<Anunt> getAll();

    @Insert
    long insert(Anunt anunt);

    @Update
    void update(Anunt anunt);

    @Delete
    void delete(Anunt anunt);
}
```

1088: `AbonamentDao`, tabel `abonamente`. `@Insert` întoarce `long`: id-ul generat. Puneți-l pe obiect (`setId`) dacă apoi faceți update/delete pe aceeași instanță.

### `AppDatabase`: punctul de intrare

`AppDatabase` e clasa pe care o cere Room ca **holder** al bazei: știe ce entități există, ce versiune are schema și cum obțineți DAO-ul. Condiții obligatorii (din documentația Room):

1. **`abstract class`** care **`extends RoomDatabase`** - voi nu implementați conexiunea; Room generează `AppDatabase_Impl`;
2. adnotarea **`@Database`**, cu `entities = { … }` (toate tabelele) și `version` (întreg pe care îl măriți când schimbați schema);
3. câte o metodă **`abstract`** fără parametri pentru fiecare DAO (ex. `anuntDao()`).

**`@TypeConverters({Converters.class, Categorie.class})`** înregistrează tipurile unde Room caută metodele `@TypeConverter`. Fără asta, build-ul eșuează pe `LocalDate` / enum („Cannot figure out how to save this field into database”).

Documentație: [RoomDatabase](https://developer.android.com/reference/androidx/room/RoomDatabase), [`@Database`](https://developer.android.com/reference/androidx/room/Database).

#### O singură instanță; `volatile`; `synchronized`

Crearea unei baze e **scumpă**. Într-un singur proces Android e suficientă **o** instanță pe toată aplicația (singleton). Google o recomandă explicit în ghidul Room.

Câmpul:

```java
private static volatile AppDatabase instanta;
```

**`volatile`** (cuvânt-cheie Java) spune mașinii virtuale: **nu ține o copie „în cache” pe fir** a acestei variabile; citirile și scrierile merg în memoria principală, vizibile celorlalte fire. Fără `volatile`, un fir ar putea vedea `instanta != null` dar obiectul încă incomplet inițializat (problema clasică la _double-checked locking_). Detaliu JLS: [The Java Language Specification - `volatile`](https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html#jls-8.3.1.4); explicație uzuală în tutorialele Room: [Persist data with Room (codelab)](https://developer.android.com/codelabs/basic-android-kotlin-compose-persisting-data-room#5).

`getInstance` folosește **double-checked locking**:

1. dacă `instanta` e deja setată, o întoarceți fără lock (rapid pe executor / UI);
2. dacă e `null`, intrați în `synchronized (AppDatabase.class)` - **un singur fir** construiește baza;
3. verificați din nou `instanta == null` înăuntru (alt fir poate fi trecut de primul `if` înainte de lock);
4. `Room.databaseBuilder(...).build()` creează fișierul / deschide `semdam.db`.

`context.getApplicationContext()` evită să „prindeți” un `Activity` în singleton (memory leak).

```java
package ro.ase.semdam.date;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import ro.ase.semdam.domeniu.Anunt;
import ro.ase.semdam.domeniu.Categorie;

@Database(entities = {Anunt.class}, version = 1, exportSchema = false)
@TypeConverters({Converters.class, Categorie.class})
public abstract class AppDatabase extends RoomDatabase {

    public abstract AnuntDao anuntDao();

    private static volatile AppDatabase instanta;

    public static AppDatabase getInstance(Context context) {
        if (instanta == null) {
            synchronized (AppDatabase.class) {
                if (instanta == null) {
                    instanta = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "semdam.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instanta;
    }
}
```

1088: `@TypeConverters({Converters.class, Frecventa.class})` și `Abonament` / `AbonamentDao` în loc de `Anunt`.

`exportSchema = false` oprește warning-ul de tip _Schema export directory is not provided…_: implicit Room ar vrea să exporte JSON-ul schemei (util la migrări automate / teste); la seminar nu configurăm `room.schemaLocation`, deci dezactivăm exportul. Migrările și `fallbackToDestructiveMigration()` sunt detaliate la pasul 5.

Documentație (recapitulare pas 4): [Entities](https://developer.android.com/training/data-storage/room/defining-data) · [Type converters](https://developer.android.com/training/data-storage/room/referencing-data) · [DAOs](https://developer.android.com/training/data-storage/room/accessing-data) · [Room overview](https://developer.android.com/training/data-storage/room)

## 5. Legătura cu lista

Regula rămâne cea de la BNR/JSON: **DAO pe executor**, actualizarea listei pe **main thread** (`mainHandler.post`). Nu apelați `insert` / `update` / `delete` / `getAll` din listener / din callback-ul Activity Result pe firul UI.

**Greșeala tipică (crash la Salvează):** puneți `insert`/`update` în `executor.execute`, dar lăsați `getAll()` **imediat după**, tot în callback, **în afara** runnable-ului. Callback-ul Activity Result rulează pe **main thread** → Room aruncă:

`IllegalStateException: Cannot access database on the main thread…`

În plus, chiar dacă ați avea voie pe UI, `getAll` din afara executorului ar putea rula **înainte** ca `insert` de pe alt fir să fi terminat. Tot lanțul `insert`/`update`/`delete` → `getAll` → pregătirea listei stă **înăuntrul** unui singur `executor.execute`; doar `clear` / `addAll` / `notifyDataSetChanged` trec pe `mainHandler.post`.

### Citire la pornire

În `MainActivity.onCreate`, după adapter:

```java
executor.execute(() -> {
    List<Anunt> dinDb = AppDatabase.getInstance(this).anuntDao().getAll();
    mainHandler.post(() -> {
        anunturi.clear();
        anunturi.addAll(dinDb);
        adapter.notifyDataSetChanged();
    });
});
```

`this` în `execute` e încă `MainActivity` (lambda). Dacă extrageți runnable-ul într-o clasă separată, pasați contextul de aplicație.

### Inserare (element nou)

În callback-ul de la `AddActivity`, după `RESULT_OK`, când **nu** e editare (nu există `POZ_SELECTIE` / poziție validă):

```java
executor.execute(() -> {
    AnuntDao dao = AppDatabase.getInstance(this).anuntDao();
    long id = dao.insert(anunt);
    anunt.setId(id);
    List<Anunt> dinDb = dao.getAll();
    mainHandler.post(() -> {
        anunturi.clear();
        anunturi.addAll(dinDb);
        adapter.notifyDataSetChanged();
    });
});
```

`insert` întoarce row id-ul generat. Îl puneți pe obiect ca update/delete ulterioare să găsească rândul după `@PrimaryKey`.

### Update (editare)

La click pe rând ați deschis `AddActivity` cu obiectul existent (care are deja `id` din DB). La întoarcere, dacă intenția aduce și poziția de editare, **nu** mai faceți `insert`: apelați `update`. Room potrivește rândul după `id`.

```java
executor.execute(() -> {
    AnuntDao dao = AppDatabase.getInstance(this).anuntDao();
    dao.update(anunt);
    List<Anunt> dinDb = dao.getAll();
    mainHandler.post(() -> {
        anunturi.clear();
        anunturi.addAll(dinDb);
        adapter.notifyDataSetChanged();
    });
});
```

În practică, în același `ActivityResultCallback` decideți pe ramură:

```java
if (result.getResultCode() == RESULT_OK && result.getData() != null) {
    Anunt anunt = (Anunt) result.getData().getSerializableExtra("element");
    int poz = result.getData().getIntExtra(POZ_SELECTIE, -1);
    executor.execute(() -> {
        AnuntDao dao = AppDatabase.getInstance(this).anuntDao();
        if (poz >= 0) {
            dao.update(anunt);
        } else {
            long id = dao.insert(anunt);
            anunt.setId(id);
        }
        List<Anunt> dinDb = dao.getAll();
        mainHandler.post(() -> {
            anunturi.clear();
            anunturi.addAll(dinDb);
            adapter.notifyDataSetChanged();
        });
    });
}
```

1088: `Abonament` / `AbonamentDao`, aceleași ramuri `update` vs `insert`.

#### Păstrarea lui `id` la editare

Constructorul fără `id` (cel marcat `@Ignore`) inițializează cheia cu `0`. `@Update` și `@Delete` identifică rândul după `@PrimaryKey`. Dacă la Salvează construiți un obiect nou și lăsați `id = 0`, `update` nu modifică niciun rând din tabelă.

În `AddActivity`, după ce citiți câmpurile din formular, dacă există un element de editat, transferați cheia:

```java
Anunt anuntNou = new Anunt(titlu, descriere, pret, cantitate, categorie, nou, dataPublicare);
if (existent != null) {
    anuntNou.setId(existent.getId());
}
```

Aceeași idee pe 1088, pe `Abonament`.

Dacă modelul este transmis prin Intent cu **`Parcelable`**, câmpul `id` trebuie inclus în serializare - altfel se pierde pe traseul listă → `AddActivity`, iar `existent.getId()` este tot `0`. Ordinea la scriere și la citire trebuie să coincidă:

```java
@Override
public void writeToParcel(Parcel dest, int flags) {
    dest.writeLong(id);
    dest.writeString(titlu);
    // ... restul câmpurilor, ca până acum
}

protected Anunt(Parcel in) {
    id = in.readLong();
    titlu = in.readString();
    // ... restul câmpurilor, în aceeași ordine
}
```

La **`Serializable`**, câmpurile ne-`transient` (inclusiv `id`) sunt serializate automat; nu e nevoie de metode dedicate, dar `id` trebuie să existe pe clasă înainte de a trece obiectul prin Intent.

Dacă ați lăsat în listă logica veche (`anunturi.set(poz, …)` / `add` **fără** DAO), după Kill lista revine la ce e în DB - deci UI-ul și discul diverg. Sursele de adevăr după acest seminar: **baza**, apoi reîncărcarea în `List`.

### Delete (long-click)

În listener-ul de long-click (după confirmarea din `AlertDialog`), ștergeți **obiectul** (are `id`), nu doar indexul din listă:

```java
binding.lvElemente.setOnItemLongClickListener((parent, view, position, id) -> {
    Anunt deSters = anunturi.get(position);
    new AlertDialog.Builder(this)
            .setTitle("Ștergere")
            .setMessage("Ștergeți elementul selectat?")
            .setPositiveButton("Da", (d, w) -> {
                executor.execute(() -> {
                    AppDatabase.getInstance(this).anuntDao().delete(deSters);
                    List<Anunt> dinDb =
                            AppDatabase.getInstance(this).anuntDao().getAll();
                    mainHandler.post(() -> {
                        anunturi.clear();
                        anunturi.addAll(dinDb);
                        adapter.notifyDataSetChanged();
                    });
                });
            })
            .setNegativeButton("Nu", null)
            .show();
    return true;
});
```

`@Delete` folosește cheia primară din obiect. Dacă `id` e încă `0` (element doar în memorie, niciodată inserat), Room nu șterge un rând real - de aceea insert-ul trebuie să apeleze `setId`.

### Unde e fișierul `semdam.db` pe dispozitiv?

Room creează baza în directorul de date al aplicației (privat):

`/data/data/<applicationId>/databases/semdam.db`

`<applicationId>` e cel din `app/build.gradle.kts` (`ro.ase.semdam`). Pe telefonul fizic, fără root, **nu** răsfoiți liber `/data/data/...` dintr-un file manager obișnuit; pe emulator sau prin Android Studio aveți instrumente.

Lângă `semdam.db` apar frecvent **`semdam.db-wal`** și **`semdam.db-shm`**. Nu constituie baze de date distincte pe care le gestionați în aplicație; sunt create de SQLite atunci când motorul operează în modul **WAL** (_Write-Ahead Logging_).

#### Jurnalul WAL (_Write-Ahead Logging_)

În modul clasic (_rollback journal_), o tranzacție de scriere modifică paginile din fișierul principal `.db`. Dacă operația este întreruptă, SQLite folosește jurnalul de rollback pentru a restaura starea anterioară.

În modul **WAL**, scrierile sunt înregistrate **înainte** de a fi integrate în fișierul principal:

1. Citirile pot folosi imaginea stabilă din `semdam.db` (conținutul deja transferat prin _checkpoint_).
2. Modificările noi sunt **anexate** în `semdam.db-wal`, nu sunt aplicate imediat asupra paginilor din `.db`. Denumirea _write-ahead_ reflectă această ordine: mai întâi jurnalul, apoi baza principală.
3. Un fir de execuție poate scrie în WAL în timp ce un altul citește din `.db`, cu un grad mai redus de blocare reciprocă decât în jurnalul clasic.
4. Periodic, SQLite execută un **checkpoint**: transferă paginile din `.db-wal` în `semdam.db` și poate trunchia fișierul WAL.

**`semdam.db-shm`** (_shared memory_) este un fișier auxiliar de coordonare între conexiunile care partajează același WAL (indexarea pozițiilor din jurnal, mecanisme de lock). Nu stochează rândurile entităților; asigură sincronizarea corectă a accesului concurrent la WAL.

În Device Explorer este normal să apară cele trei fișiere. Copierea izolată a lui `.db`, în timp ce `.db-wal` conține încă modificări neintegrate prin checkpoint, poate produce pe PC o imagine **incompletă** a datelor. Database Inspector interoghează procesul aflat în execuție și reflectă starea combinată `.db` + WAL.

Documentație: [SQLite Write-Ahead Logging](https://www.sqlite.org/wal.html).

#### Device Explorer

1. Rulați aplicația pe emulator sau pe un dispozitiv accesibil din Android Studio.
2. **View → Tool Windows → Device Explorer** (în versiuni mai vechi: _Device File Explorer_).
3. Navigați la `data/data/ro.ase.semdam/databases/`.
4. Localizați `semdam.db` (și, după caz, `-wal` / `-shm`); opțional, extrageți fișierele pe PC (_Save As_ / pull).

#### Database Inspector

Database Inspector funcționează pe dispozitive/emulatoare cu **API level ≥ 26** (cerință a instrumentului, independentă de valoarea `minSdk` a proiectului).

1. Aplicația rulează pe un țintă cu API ≥ 26.
2. Deschideți **App Inspection**, apoi tab-ul **Database Inspector**.
3. Selectați procesul aplicației; extindeți `semdam.db` și tabela `anunturi` / `abonamente`.
4. Deschideți tabela (dublu-click) pentru a inspeta rândurile; opțional activați _Live updates_.

Documentație: [Debug your database with the Database Inspector](https://developer.android.com/studio/inspect/database).

### Migrări: ce înseamnă `version` și de ce crește

Schema = forma tabelelor (coloane, tipuri, chei). Când schimbați `@Entity` (câmp nou, tip schimbat, redenumire), SQLite de pe telefon **nu** se aliniază singură la noul model Java. Room compară `version` din `@Database` cu versiunea scrisă în fișierul `.db`:

- dacă pe disc e o versiune **mai mică** decât în cod și **nu** ați definit o cale de migrare, aplicația crapă la runtime (`IllegalStateException: Migration didn't properly handle…` / missing migration);
- dacă măriți `version` (2, 3, …) și apelați **`fallbackToDestructiveMigration()`** în `databaseBuilder` (cum avem la pasul 4), Room **șterge** baza veche și o recreează goală - ok la laborator, **nu** e ok când utilizatorii au date reale;
- într-un produs real scrieți migrări: SQL manual (`Migration`) sau `@AutoMigration` (cere scheme exportate, deci `exportSchema = true` + `room.schemaLocation`). La seminar **nu** facem asta: creștem `version` + acceptăm că datele de test dispar prin destructive migration.

`exportSchema = false` (pasul 4) e legat de același subiect: fără director de export, Room ar avertiza la build; cum schema nu e versionată în git la seminar, dezactivați exportul. Dacă mai târziu vreți migrări automate, reactivați exportul și configurați locația schemei.

Documentație: [Migrate your Room database](https://developer.android.com/training/data-storage/room/migrating-db-versions).

Dacă după Kill și redeschidere lista e goală, insert-ul nu a ajuns în DAO sau citirea din `onCreate` lipsește - verificați Logcat și, vizual, tabela din Database Inspector.

## Verificare

- [ ] `AnuntDao` / `AbonamentDao`, `Converters` și `AppDatabase` sunt în pachetul `date`; pe enum, `etichetaDin` / `dinEticheta` au `@TypeConverter`.
- [ ] `@Database` are `exportSchema = false`; insert/update/delete rulează pe executor, apoi reîncărcați lista din DB.
- [ ] La editare, `id` e păstrat (`setId` în `AddActivity`; în `Parcelable`, `id` e scris/citit în `Parcel`).
- [ ] După închiderea forțată și redeschidere, elementele sunt încă în listă.
- [ ] În App Inspection → Database Inspector vedeți rândurile din `semdam.db`.
- [ ] Proiectul nu conține `allowMainThreadQueries()`.
- [ ] Rebuild-ul reușește (există clasa generată `..._Impl`).
- [ ] Constructorul folosit în `AddActivity` e `@Ignore`; Room folosește constructorul cu `id`.

## Bibliografie

- [Room](https://developer.android.com/training/data-storage/room)
- [Entity](https://developer.android.com/training/data-storage/room/defining-data)
- [DAO](https://developer.android.com/training/data-storage/room/accessing-data)
- [Migrate Room databases](https://developer.android.com/training/data-storage/room/migrating-db-versions)
- [Database Inspector](https://developer.android.com/studio/inspect/database)
- [SQLite WAL](https://www.sqlite.org/wal.html)
- [androidx.room releases](https://developer.android.com/jetpack/androidx/releases/room)

## Indexul ghidurilor

| Fișier                                                                     | Temă                                    |
| -------------------------------------------------------------------------- | --------------------------------------- |
| [01-proiect-activity-view-binding.md](01-proiect-activity-view-binding.md) | Proiect, Activity, View Binding, Intent |
| [02-formular-si-model.md](02-formular-si-model.md)                         | Formular, controale, model (POJO)       |
| [03-validare-activity-result.md](03-validare-activity-result.md)           | Validare, Activity Result API           |
| [04-lista-crud-memorie.md](04-lista-crud-memorie.md)                       | ListView, CRUD în memorie               |
| [05-adapter-meniu-fragmente.md](05-adapter-meniu-fragmente.md)             | Adapter personalizat, meniu, fragmente  |
| [06-retea-xml-bnr.md](06-retea-xml-bnr.md)                                 | Rețea asincronă, XML BNR                |
| [07-json-sharedpreferences.md](07-json-sharedpreferences.md)               | JSON, SharedPreferences                 |
| [08-proba1.md](08-proba1.md)                                               | Proba practică 1                        |
| [09-room.md](09-room.md)                                                   | Room (SQLite)                           |
| [10-firebase.md](10-firebase.md)                                           | Firebase Realtime Database              |
| [11-grafica-canvas.md](11-grafica-canvas.md)                               | Grafică 2D pe Canvas                    |
| [12-proba2.md](12-proba2.md)                                               | Proba practică 2                        |
| [13-recapitulare-publicare.md](13-recapitulare-publicare.md)               | Recapitulare, hărți (demo), publicare   |
