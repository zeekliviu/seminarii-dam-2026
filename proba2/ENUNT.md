# Proba practică 2 · Grupa 1088

**Centrul de printare · 60 de minute · 10 puncte**

## Despre aplicație

Aplicația gestionează comenzile de printare ale studenților. Lista afișează comenzile din baza de date, iar butonul „Salvează comenzi” importă un lot suplimentar.

Clasa `Comanda` corespunde tabelei `comenzi` din Room:

- `id` (`long`): cheia primară locală;
- `numeClient` (`String`): numele clientului;
- `denumireDocument` (`String`): denumirea documentului;
- `nrPagini` (`int`): numărul de pagini;
- `cost` (`double`): costul în lei;
- `tipPrintare` (`TipPrintare`): Alb-negru, Color, Foto sau Afiș;
- `finalizata` (`boolean`): `true` dacă a fost finalizată comanda;
- `dataComanda` (`LocalDate`): data comenzii.

## Rularea testelor

În Android Studio, apăsați ▶ lângă numele clasei `Proba2Test` din `app/src/test`. Citiți `PUNCTAJ ESTIMAT` în consolă sau în `app/build/reports/punctaj.txt`. Punctajul este orientativ. Păstrați semnăturile metodelor și nu modificați testele.

## R1. Conversii Room (1p)

În `Converters`, convertiți `LocalDate` în text de forma `yyyy-MM-dd` (0,5p) și textul în `LocalDate` (0,5p). În ambele sensuri, pentru `null` returnați `null`.

## R2. Pregătirea datelor pentru Firebase (1p)

În `Comanda.pentruFirebase()`, returnați un `Map<String, Object>` cu toate câmpurile în afară de `id`. Folosiți numele câmpurilor drept chei. Păstrați textele, numerele și valoarea booleană în tipurile originale (0,5p). Pentru `tipPrintare` folosiți eticheta afișată (0,25p), iar pentru `dataComanda` formatul `yyyy-MM-dd` (0,25p). Câmpurile sunt completate. Nu trimiteți date în rețea.

## R3. Ultima selecție (1p)

În `MainActivity`, folosiți `SharedPreferences` cu numele `preferinte` și cheia `ultimul_document`.

- La apăsarea unui rând, salvați denumirea documentului selectat (0,5p).
- La deschiderea aplicației, afișați denumirea salvată în `tvUltima` sau `Nicio selecție` dacă nu există o valoare salvată (0,5p).

## R4. Operații Room (1,5p)

În `ComandaDao`, înlocuiți cele trei metode `default` cu declarații Room adnotate, fără corp:

- `insert` inserează o comandă. La același `id`, înlocuiți înregistrarea existentă (0,5p).
- `finalizate` returnează numai comenzile finalizate (0,5p).
- `dupaCost` returnează toate comenzile cu costul **strict mai mic** decât pragul primit (0,5p).

## R5. Salvare asincronă (1,5p)

În `MainActivity.salveaza(...)`, la apăsarea butonului „Salvează comenzi”:

- Executați operațiile Room în fundal, folosind `executor` (0,5p).
- Apelați `dao.insert` pentru fiecare comandă din lotul primit (0,5p).
- După salvare, afișați pe firul principal un `Toast` cu numărul de comenzi salvate, în formatul `Salvate: 4`. Pentru un lot gol afișați `Salvate: 0` (0,5p).

## R6. Actualizarea unei comenzi (1,5p)

În `MainActivity.marcheaza(...)`, la apăsarea lungă a unui rând:

- Marcați doar comanda selectată ca finalizată, chiar dacă era deja finalizată (0,5p).
- Actualizați înregistrarea prin `dao.update`, în fundal, folosind `executor` (0,5p).
- După actualizare, notificați adaptorul pe firul principal (0,5p).

## R7. Totaluri pe tipuri de printare (1p)

În `Statistici.totaluri(...)`, luați în calcul doar comenzile finalizate (0,5p). Însumați numărul de pagini pentru fiecare tip de printare, folosind eticheta drept cheie (0,5p). Includeți doar tipurile cu comenzi eligibile. Pentru o listă goală returnați un `Map` gol.

## R8. Grafic cu bare orizontale (1,5p)

În `GraficView.onDraw(...)`, folosiți coordonatele date și valorile pozitive din `date`:

- Desenați bare orizontale de la `stanga`, cu lungimi proporționale cu valorile. Valoarea maximă ocupă toată lățimea utilă (0,5p).
- Colorați toate barele de valoare maximă cu `Color.GREEN` și celelalte cu `Color.MAGENTA` (0,5p).
- Cu `canvas.drawText`, scrieți valoarea fiecărei bare la dreapta ei, pe același rând (0,5p).

## Arhivarea soluției

1. În `app/build.gradle.kts`, înlocuiți `Nume_Prenume` din `archiveFileName.set("Solutie_Nume_Prenume.zip")` cu numele și prenumele vostru, separate prin `_`.
2. Rulați `zipPentruMoodle` direct din același fișier, apăsând ▶ lângă `tasks.register<Zip>("zipPentruMoodle")`. Încărcați pe Moodle arhiva din folderul `moodle/`.
