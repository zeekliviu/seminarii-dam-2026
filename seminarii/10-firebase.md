# 10 - Firebase Realtime Database

## Obiective

- să vedeți diferența dintre baza **de pe telefon** (Room) și un arbore JSON **în cloud**;
- să legați aplicația de un proiect Firebase (la oră pe tablă; acasă, dacă vreți, pe contul vostru);
- să convertiți modelul cu `pentruFirebase()` / `dinFirebase(...)` (`Map` și `DataSnapshot`);
- să comutați lista între Room și Firebase (același `ListView`, alt contract la salvare / ștergere);
- să știți unde se configurează regulile și autentificarea, și de ce la laborator e altfel decât într-o aplicație reală.

## De unde porniți

- Starea de la finalul Seminarului 9 (tag `Seminar_9-grupa1086` sau `Seminar_9-grupa1088`, ori branch-ul grupei: `git pull` sau **Clone Repository** din Android Studio - vezi [README](../README.md)).
- Lista citită din Room. Cloud-ul e o a doua sursă, pentru ora asta. Nu ștergeți Room ca să „treceți” pe Firebase.

## 1. Ce e Realtime Database

**Firebase Realtime Database** ține un arbore JSON pe serverele Google. Aplicația ia o referință (`DatabaseReference`) și:

- scrie cu `setValue`;
- se abonează cu `ValueEventListener` și primește din nou tot nodul când se schimbă ceva.

Room rămâne pe disc, în aplicație. Firebase e vizibil în [consolă](https://console.firebase.google.com/), de pe alt telefon, dacă are același proiect și aceleași reguli.

Fișierul `google-services.json` leagă `applicationId`-ul (`ro.ase.semdam`) de proiectul Firebase. Îl generează consola (sau Assistant-ul din Android Studio) pe mașina pe care creați proiectul. La oră lucrăm fiecare pe proiectul său - eu pe al meu, voi pe al vostru, dacă sunteți logați și vreți. Dacă nu, puteți lucra în ritmul vostru, acasă.

Documentație: [Add Firebase to your Android project](https://firebase.google.com/docs/android/setup), [Realtime Database - Get started](https://firebase.google.com/docs/database/android/start)

## 2. Proiectul Firebase

La oră urmăriți pe tablă. Dacă vreți să repetați pașii pe laptopul vostru (acasă sau în lab, pe cont Google):

1. În Android Studio: **Tools → Firebase** (sau căutați „Firebase” în Assistant).
2. **Realtime Database → Get started with Realtime Database**.
3. **Connect your app to Firebase** - creați sau alegeți un proiect, acceptați; la final trebuie să scrie **Connected**. Package name-ul trebuie să fie același cu `applicationId` din `app/build.gradle.kts` (la noi: `ro.ase.semdam`).
4. Creați baza Realtime Database în consolă, dacă Assistant-ul nu a deschis-o deja:

   **4.1.** În [consola Firebase](https://console.firebase.google.com/), pe proiectul vostru, în meniul din stânga deschideți **Databases & Storage**, apoi **Realtime Database** (sub NoSQL):

   ![Meniu Databases & Storage → Realtime Database](imagini/06-rtdb-meniu.png)

   **4.2.** Se deschide pagina produsului. Apăsați **Create Database**. Porneste un wizard; la primul pas alegeți locația. Selectați **Belgium (europe-west1)**: suntem mai aproape de server și vrem o latență cât mai mică (nu lăsați Statele Unite dacă nu trebuie).

   ![Pagina Realtime Database, butonul Create Database](imagini/07-rtdb-create.png)

   ![Alegerea locației: Belgium (europe-west1)](imagini/08-rtdb-location.png)

   Apăsați **Next**.

   **4.3.** La al doilea pas al wizard-ului alegeți **Start in test mode** (citire și scriere deschise temporar) și apăsați **Enable**. Pe un proiect de laborator e ok pentru ora de lucru; pe date reale nu lăsați așa - detaliile despre reguli și autentificare sunt la secțiunea 4.

   **4.4.** Ajungeți pe tab-ul **Data**. Rădăcina e încă goală (`null`), iar jos ar trebui să vedeți **Database location: Belgium (europe-west1)**. URL-ul bazei e de forma `…-default-rtdb.europe-west1.firebasedatabase.app`. De aici veți vedea nodurile pe care le scrie aplicația.

   ![Realtime Database creată, goală, în Belgia](imagini/09-rtdb-gata.png)

## 3. SDK-ul din Assistant

La pasul **Add the Realtime Database to your app**, apăsați butonul **Add the Realtime Database SDK to your app** și acceptați modificările. Sync.

Atât. Assistant-ul scrie el în Gradle ce trebuie (plugin Google Services și dependența de Realtime Database). Nu e nevoie să adăugați dependențele manual: pentru laborator, click-ul pe buton e calea scurtă.

Dacă după Sync tot nu găsiți clasele `FirebaseDatabase` / `DatabaseReference`, verificați în `app/build.gradle.kts` că există ceva de forma:

```kotlin
implementation("com.google.firebase:firebase-database:…")
```

Dacă aplicația nu pornește pe Firebase: JSON-ul nu e în `app/`, package name-ul diferă de cel din consolă, sau Sync-ul a eșuat.

## 4. Reguli de securitate și autentificare

### Unde le găsiți în consolă

În [Firebase Console](https://console.firebase.google.com/), pe proiectul vostru:

- regulile bazei: **Build → Realtime Database →** tab **Rules**;
- autentificarea: **Build → Authentication → Get started**, apoi tab **Sign-in method**.

Documentație: [Structure security rules](https://firebase.google.com/docs/database/security/securing-data), [Secure user data](https://firebase.google.com/docs/database/security/user-security), [Firebase Auth pe Android](https://firebase.google.com/docs/auth/android/start)

### La laborator

Când creați baza, consola vă propune **test mode** (acces deschis o perioadă) sau **locked mode** (clienții nu citesc / nu scriu până nu schimbați regulile).

Pentru demo, pe un proiect de exercițiu, puteți avea temporar:

```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```

Asta înseamnă: oricine știe adresa bazei poate citi și scrie. E ok **doar** pe proiect de laborator, pe termen scurt. Pe un proiect cu date reale nu lăsați așa.

Dacă ați rămas pe locked mode și în `onCancelled` vedeți `Permission denied`, fie deschideți regulile de mai sus pentru ora de lucru, fie treceți pe autentificare (mai jos).

### Într-o aplicație reală

Implicit, fără reguli care să permită ceva, accesul e refuzat. Fluxul serios arată așa:

1. Activați **Authentication** în consolă (**Sign-in method**: Email/Password, Google, Anonymous etc., după nevoie).
2. În aplicație, utilizatorul se autentifică **înainte** de operațiile pe date. Exemplu scurt cu Anonymous (prototip; în consolă trebuie activat **Anonymous**):

```java
FirebaseAuth.getInstance().signInAnonymously()
        .addOnCompleteListener(this, task -> {
            if (!task.isSuccessful()) {
                Toast.makeText(this, "Auth: " + task.getException(), Toast.LENGTH_LONG).show();
            }
        });
```

Pentru email/parolă: activați **Email/Password** în consolă, apoi `createUserWithEmailAndPassword` / `signInWithEmailAndPassword` ([documentație](https://firebase.google.com/docs/auth/android/password-auth)). Dependența: `implementation("com.google.firebase:firebase-auth")` (tot din Assistant, sau lângă celelalte linii Firebase).

3. Reguli legate de utilizatorul logat, de exemplu date doar sub uid-ul lui:

```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "auth != null && auth.uid == $uid",
        ".write": "auth != null && auth.uid == $uid"
      }
    }
  }
}
```

4. Pe lângă `.read` / `.write`, puteți adăuga `.validate` (formă, tipuri, lungimi). `google-services.json` identifică proiectul; **regulile** sunt ce protejează datele, nu un secret ascuns în APK.

La seminarul acesta **nu** construim ecran de login. Trebuie însă să știți unde se configurează Auth în consolă, cum arată o regulă cu `auth`, și de ce test mode nu e pentru producție.

## 5. Conversie pe model: `Map` și `DataSnapshot`

`setValue` acceptă tipuri simple și un `Map<String, Object>`. Dacă îi dați direct obiectul de domeniu, `LocalDate` nu trece curat prin mapper-ul Firebase. Convertim deci pe **clasa de domeniu**: la scriere → `Map`, la citire ← din `DataSnapshot`.

**`DataSnapshot`** e o fotografie a unui nod (sau a unui copil) din arbore, la un moment dat. Îl primiți în listener (secțiunea 6); pe model doar îl citiți cu `child("…").getValue(...)`.

Importuri pe `Abonament` / `Anunt`: `java.util.HashMap`, `java.util.Map`, `com.google.firebase.database.DataSnapshot`.

### 5.1. `pentruFirebase()` (scriere)

Pe `Abonament` (1088), lângă getters / constructori:

```java
public Map<String, Object> pentruFirebase() {
    Map<String, Object> m = new HashMap<>();
    m.put("nume", nume);
    m.put("observatii", observatii != null ? observatii : "");
    m.put("cost", cost);
    m.put("nrPersoane", nrPersoane);
    m.put("frecventa", frecventa != null ? Frecventa.etichetaDin(frecventa) : "");
    m.put("activ", activ);
    m.put("dataReinnoire", dataReinnoire != null ? dataReinnoire.toString() : "");
    return m;
}
```

Pe 1086: aceeași idee pe `Anunt` (`titlu`, `descriere`, `pret`, `cantitate`, `Categorie.etichetaDin`, `nou`, `dataPublicare`).

Apelul: `abonament.pentruFirebase()`. Dacă **referința** `abonament` e `null`, Java aruncă `NullPointerException` **înainte** să intre în metodă - verificările din corp nu vă salvează. Verificați la apel (`if (abonamentPrimit == null) return;`), cum faceți deja în callback-ul Activity Result. Verificările din metodă acoperă **câmpurile** (`dataReinnoire`, enum, șiruri) ca `toString()` / `etichetaDin` să nu crape pe `null`.

### 5.2. `dinFirebase` (citire)

Metodă **statică** pe același model:

```java
public static Abonament dinFirebase(DataSnapshot copil) {
    if (copil == null) {
        return null;
    }
    String nume = copil.child("nume").getValue(String.class);
    String observatii = copil.child("observatii").getValue(String.class);
    Double cost = copil.child("cost").getValue(Double.class);
    Integer nrPersoane = copil.child("nrPersoane").getValue(Integer.class);
    String frecventa = copil.child("frecventa").getValue(String.class);
    Boolean activ = copil.child("activ").getValue(Boolean.class);
    String data = copil.child("dataReinnoire").getValue(String.class);
    if (nume == null || cost == null || nrPersoane == null
            || frecventa == null || activ == null || data == null || data.isEmpty()) {
        return null;
    }
    return new Abonament(
            nume,
            observatii,
            cost,
            nrPersoane,
            Frecventa.dinEticheta(frecventa),
            activ,
            LocalDate.parse(data));
}
```

Pe 1086: `Anunt.dinFirebase(...)` cu câmpurile grupei. Dacă lipsește un câmp obligatoriu, întoarceți `null`; în listener veți sări peste acel copil.

## 6. Toggle Local / Cloud pe `MainActivity`

Păstrăm **același** `ListView` și același adapter. Un switch alege sursa: Room sau Firebase. Mai jos: layout → câmpuri → `onCreate` → CRUD.

### 6.1. Switch în layout

În `activity_main.xml`, sub toolbar (deasupra `ListView`):

```xml
<Switch
    android:id="@+id/swCloud"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:layout_margin="8dp"
    android:text="Cloud"
    app:layout_constraintTop_toBottomOf="@id/toolbar"
    app:layout_constraintStart_toStartOf="parent" />
```

Mutati constrângerea de sus a `ListView` de pe toolbar pe switch: `app:layout_constraintTop_toBottomOf="@id/swCloud"`. Rebuild ca View Binding să vadă `binding.swCloud`.

### 6.2. Câmpuri pe `MainActivity`

Lângă listă și `adapter`, declarați tot ce ține de cloud:

```java
private boolean modCloud = false;
private final List<String> cheiCloud = new ArrayList<>();
private DatabaseReference refCloud;

private final ValueEventListener cloudListener = new ValueEventListener() {
    @Override
    public void onDataChange(@NonNull DataSnapshot snapshot) {
        abonamente.clear();
        cheiCloud.clear();
        for (DataSnapshot copil : snapshot.getChildren()) {
            Abonament a = Abonament.dinFirebase(copil);
            if (a == null) {
                continue;
            }
            abonamente.add(a);
            cheiCloud.add(copil.getKey());
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onCancelled(@NonNull DatabaseError error) {
        Toast.makeText(MainActivity.this, error.getMessage(), Toast.LENGTH_LONG).show();
    }
};
```

Pe 1086: `Anunt.dinFirebase` și lista `anunturi`.

Ce e fiecare:

- **`modCloud`** - `true` când switch-ul e pe Cloud;
- **`cheiCloud`** - listă **paralelă** cu rândurile din `ListView` pe cloud: la indexul `position` țineți cheia Firebase a copilului. La edit / ștergere folosiți `cheiCloud.get(position)`, nu `id`-ul Room;
- **`refCloud`** - referința la nodul din arbore; o **declarați** aici și o **inițializați** în `onCreate` (pasul următor);
- **`cloudListener`** - **`ValueEventListener`**: `onDataChange` când sosesc date, `onCancelled` la eroare (ex. `Permission denied`).

**De ce fără `executor` în `onDataChange`:** clientul Firebase face rețeaua și I/O pe fire interne. Callback-urile vi le apelează pe **main thread**, ca să puteți umple lista / arăta Toast fără `Handler`. Room e altfel: **voi** apelați DAO-ul pe thread-ul curent, deci l-ați mutat pe `executor`. La Firebase, pe UI ajunge doar notificarea.

Importuri pe Activity: `DatabaseReference`, `FirebaseDatabase`, `DataSnapshot`, `DatabaseError`, `ValueEventListener`.

### 6.3. `onCreate`: referința și comutarea

**`DatabaseReference`** e un pointer pe o cale din JSON (la noi nodul `abonamente` / `anunturi`). După `binding`, în `onCreate`:

```java
refCloud = FirebaseDatabase.getInstance().getReference("abonamente"); // 1086: "anunturi"
```

După ce aveți adapterul, legați switch-ul:

```java
binding.swCloud.setOnCheckedChangeListener((buttonView, isChecked) -> {
    modCloud = isChecked;
    if (modCloud) {
        // scoatem datele locale de pe ecran; remote umple lista în onDataChange
        abonamente.clear();
        cheiCloud.clear();
        adapter.notifyDataSetChanged();
        refCloud.addValueEventListener(cloudListener);
    } else {
        refCloud.removeEventListener(cloudListener);
        cheiCloud.clear();
        executor.execute(() -> {
            List<Abonament> dinDb = AppDatabase.getInstance(this).abonamentDao().getAll();
            mainHandler.post(() -> {
                abonamente.clear();
                abonamente.addAll(dinDb);
                adapter.notifyDataSetChanged();
            });
        });
    }
});
```

Pe 1086: `anuntDao()` / `anunturi`. La pornire lăsați switch-ul nebifat (local): rămâne încărcarea Room din Seminarul 9. Când bifați Cloud, **goliți mai întâi** lista din memorie (și `cheiCloud`) și notificați adapterul - altfel `ListView` arată în continuare rândurile din Room până vine răspunsul de pe rețea, iar pozițiile n-ar mai potrivi cu cheile Firebase. Apoi atașați listener-ul; `onDataChange` umple lista cu ce e pe remote (poate fi și goală). Când reveniți pe local, **scoateți** listener-ul, ca să nu vă rescrie lista pe la spate, și reîncărcați din Room.

### 6.4. Insert / update / delete pe ramuri

În cloud, scrierea folosește `setValue` pe un copil:

- **`push().getKey()`** - cere o cheie unică nouă (gen `-Nabc…`), pentru element **nou**;
- **`child(cheie).setValue(map)`** - scrie (sau rescrie) sub cheia respectivă;
- **`child(cheie).removeValue()`** - șterge.

În callback-ul `registerForActivityResult` aveți deja ramurile Room. Le înlocuiți cu un `if (modCloud)`:

```java
addLauncher = registerForActivityResult(
        new ActivityResultContracts.StartActivityForResult(),
        result -> {
            if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                return;
            }
            Abonament abonamentPrimit = IntentCompat.getSerializableExtra(
                    result.getData(), "abonament", Abonament.class);
            int pozSelectie = result.getData().getIntExtra("pozitie", -1);
            if (abonamentPrimit == null) {
                return;
            }

            if (modCloud) {
                if (pozSelectie >= 0) {
                    String cheie = cheiCloud.get(pozSelectie);
                    refCloud.child(cheie).setValue(abonamentPrimit.pentruFirebase());
                } else {
                    String cheie = refCloud.push().getKey();
                    if (cheie != null) {
                        refCloud.child(cheie).setValue(abonamentPrimit.pentruFirebase());
                    }
                }
                // lista se reîncarcă din onDataChange; fără executor
            } else {
                if (pozSelectie >= 0) {
                    executor.execute(() -> {
                        AbonamentDao dao = AppDatabase.getInstance(this).abonamentDao();
                        dao.update(abonamentPrimit);
                        List<Abonament> dinDb = dao.getAll();
                        mainHandler.post(() -> {
                            abonamente.clear();
                            abonamente.addAll(dinDb);
                            adapter.notifyDataSetChanged();
                        });
                    });
                } else {
                    executor.execute(() -> {
                        AbonamentDao dao = AppDatabase.getInstance(this).abonamentDao();
                        long id = dao.insert(abonamentPrimit);
                        abonamentPrimit.setId(id);
                        List<Abonament> dinDb = dao.getAll();
                        mainHandler.post(() -> {
                            abonamente.clear();
                            abonamente.addAll(dinDb);
                            adapter.notifyDataSetChanged();
                        });
                    });
                }
            }
        });
```

Pe 1086: aceleași ramuri pe `Anunt` / `anuntDao()` / `anunturi`, cu `anuntPrimit.pentruFirebase()`.

La long-press, corpul butonului „Da”:

```java
.setPositiveButton("Da", (d, w) -> {
    if (modCloud) {
        String cheie = cheiCloud.get(position);
        refCloud.child(cheie).removeValue();
        // onDataChange golește și reumple lista
    } else {
        executor.execute(() -> {
            Abonament deSters = abonamente.get(position);
            AbonamentDao dao = AppDatabase.getInstance(this).abonamentDao();
            dao.delete(deSters);
            List<Abonament> dinDb = dao.getAll();
            mainHandler.post(() -> {
                abonamente.clear();
                abonamente.addAll(dinDb);
                adapter.notifyDataSetChanged();
            });
        });
    }
})
```

Toggle-ul alege **o** sursă pentru lista de pe ecran: un insert Room nu scrie și în cloud (decât dacă adăugați voi un al doilea apel, explicit).

## Verificare

- [ ] Assistant: aplicația e **Connected**; SDK Realtime Database e adăugat; Sync OK.
- [ ] După o scriere, în consolă apare nodul `anunturi` / `abonamente` cu copii.
- [ ] Scrierea e pe `Map` (data ca `String`); citirea reconstruiește `Anunt` / `Abonament`.
- [ ] Toggle-ul Local / Cloud folosește același `ListView`, fără să amestece cele două surse; listener-ul cloud e scos când sunteți pe Room.
- [ ] Știți unde sunt **Rules** și **Authentication** în consolă; înțelegeți de ce test mode nu e pentru producție.

## Bibliografie

- [Add Firebase to Android](https://firebase.google.com/docs/android/setup)
- [Realtime Database - Get started](https://firebase.google.com/docs/database/android/start)
- [Read and write data](https://firebase.google.com/docs/database/android/read-and-write)
- [Structure security rules](https://firebase.google.com/docs/database/security/securing-data)
- [Secure user data](https://firebase.google.com/docs/database/security/user-security)
- [Firebase Authentication (Android)](https://firebase.google.com/docs/auth/android/start)
- [Password authentication](https://firebase.google.com/docs/auth/android/password-auth)
- [google-services plugin](https://developers.google.com/android/guides/google-services-plugin)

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
