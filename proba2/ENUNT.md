# Proba practică 2 · Grupa 1086

**Biblioteca universitară · 60 de minute · 10 puncte**

## Despre aplicație

Aplicația gestionează împrumuturile de cărți. Lista afișează împrumuturile din baza de date, iar butonul „Salvează împrumuturi” importă un lot suplimentar.

Clasa `Imprumut` corespunde tabelei `imprumuturi` din Room:

- `id` (`long`): cheia primară locală;
- `numeStudent` (`String`): numele studentului;
- `titluCarte` (`String`): titlul cărții;
- `nrExemplare` (`int`): numărul de exemplare;
- `valoareGarantie` (`double`): garanția în lei;
- `sectiune` (`Sectiune`): Informatică, Economie, Statistică sau Marketing;
- `returnat` (`boolean`): `true` dacă împrumutul a fost returnat;
- `dataImprumut` (`LocalDate`): data împrumutului.

## Rularea testelor

În Android Studio, apăsați ▶ lângă numele clasei `Proba2Test` din `app/src/test`. Citiți `PUNCTAJ ESTIMAT` în consolă sau în `app/build/reports/punctaj.txt`. Punctajul este orientativ. Păstrați semnăturile metodelor și nu modificați testele.

## R1. Conversii Room (1p)

În `Converters`, convertiți `LocalDate` în text de forma `yyyy-MM-dd` (0,5p) și textul în `LocalDate` (0,5p). În ambele sensuri, pentru `null` returnați `null`.

## R2. Pregătirea datelor pentru Firebase (1p)

În `Imprumut.pentruFirebase()`, returnați un `Map<String, Object>` cu toate câmpurile în afară de `id`. Folosiți numele câmpurilor drept chei. Păstrați textele, numerele și valoarea booleană în tipurile originale (0,5p). Pentru `sectiune` folosiți eticheta afișată (0,25p), iar pentru `dataImprumut` formatul `yyyy-MM-dd` (0,25p). Câmpurile sunt completate. Nu trimiteți date în rețea.

## R3. Ultima selecție (1p)

În `MainActivity`, folosiți `SharedPreferences` cu numele `preferinte` și cheia `ultimul_titlu`.

- La apăsarea unui rând, salvați titlul cărții selectate (0,5p).
- La deschiderea aplicației, afișați titlul salvat în `tvUltima` sau `Nicio selecție` dacă nu există o valoare salvată (0,5p).

## R4. Operații Room (1,5p)

În `ImprumutDao`, înlocuiți cele trei metode `default` cu declarații Room adnotate, fără corp:

- `insert` inserează un împrumut. La același `id`, înlocuiți înregistrarea existentă (0,5p).
- `nereturnate` returnează numai împrumuturile nereturnate (0,5p).
- `dupaGarantie` returnează toate împrumuturile cu garanția **strict mai mare** decât pragul primit (0,5p).

## R5. Salvare asincronă (1,5p)

În `MainActivity.salveaza(...)`, la apăsarea butonului „Salvează împrumuturi”:

- Executați operațiile Room în fundal, folosind `executor` (0,5p).
- Apelați `dao.insert` pentru fiecare împrumut din lotul primit (0,5p).
- După salvare, afișați pe firul principal un `Toast` cu numărul de împrumuturi salvate, în formatul `Salvate: 4`. Pentru un lot gol afișați `Salvate: 0` (0,5p).

## R6. Actualizarea unui împrumut (1,5p)

În `MainActivity.marcheaza(...)`, la apăsarea lungă a unui rând:

- Marcați doar împrumutul selectat ca returnat, chiar dacă era deja returnat (0,5p).
- Actualizați înregistrarea prin `dao.update`, în fundal, folosind `executor` (0,5p).
- După actualizare, notificați adaptorul pe firul principal (0,5p).

## R7. Totaluri pe secțiuni (1p)

În `Statistici.totaluri(...)`, luați în calcul doar împrumuturile nereturnate (0,5p). Însumați numărul de exemplare pentru fiecare secțiune, folosind eticheta drept cheie (0,5p). Includeți doar secțiunile cu împrumuturi eligibile. Pentru o listă goală returnați un `Map` gol.

## R8. Grafic cu bare orizontale (1,5p)

În `GraficView.onDraw(...)`, folosiți coordonatele date și valorile pozitive din `date`:

- Desenați bare orizontale de la `stanga`, cu lungimi proporționale cu valorile. Valoarea maximă ocupă toată lățimea utilă (0,5p).
- Colorați toate barele de valoare maximă cu `Color.RED` și celelalte cu `Color.BLUE` (0,5p).
- Cu `canvas.drawText`, scrieți valoarea fiecărei bare la dreapta ei, pe același rând (0,5p).

## Arhivarea soluției

1. În `app/build.gradle.kts`, înlocuiți `Nume_Prenume` din `archiveFileName.set("Solutie_Nume_Prenume.zip")` cu numele și prenumele vostru, separate prin `_`.
2. Rulați `zipPentruMoodle` direct din același fișier, apăsând ▶ lângă `tasks.register<Zip>("zipPentruMoodle")`. Încărcați pe Moodle arhiva din folderul `moodle/`.
