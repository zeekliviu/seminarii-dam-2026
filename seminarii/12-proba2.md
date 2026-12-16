# 12 - Proba practică 2

**16 decembrie 2026 · 60 de minute de lucru · 10 puncte · 15% din nota finală**

Proba se susține cu [prezență fizică în laborator](../README.md), pe calculatoarele din sală. Lucrați offline, pe un proiect Android separat de aplicația de seminar.

## 1. Pregătirea proiectului

1. Închideți toate ferestrele Android Studio.
2. Când vă anunț, descărcați din [Seminarul 12 de pe Moodle](https://online.ase.ro/course/view.php?id=76872#section-12) scriptul grupei voastre: `START-1086.cmd` sau `START-1088.cmd`. Rulați-l cu dublu-click.
3. Dacă fișierul `.cmd` nu pornește, anunțați-mă. La indicația mea, deschideți **Windows PowerShell**, copiați tot conținutul fișierului `PowerShell-1086.txt` sau `PowerShell-1088.txt` pe care vi-l pun la dispoziție, lipiți-l în consolă și apăsați Enter. **Nu copiați conținutul fișierului `.cmd`.**
4. Scriptul descarcă și verifică arhiva pe Desktop. Când apare `Enter password`, **lăsați fereastra deschisă și așteptați**.
5. După ce toți ați ajuns la acest pas, ne deconectăm de la internet. **Abia apoi vă comunic parola.**
6. Introduceți parola și apăsați Enter. Caracterele nu se afișează în timp ce tastați. Scriptul dezarhivează proiectul, configurează Gradle pentru lucrul offline și pornește Android Studio.
7. Așteptați finalizarea sincronizării Gradle, apoi deschideți `ENUNT.md` din rădăcina proiectului. Acolo găsiți cerințele și baremul.

Dacă ați greșit parola, rulați din nou același script. Nu trebuie să descărcați din nou arhiva. Dacă sincronizarea eșuează, anunțați-mă. **Nu reporniți calculatorul**: puteți pierde fișierele de pe Desktop.

## 2. Rezolvarea și testarea

Completați cerințele marcate cu `// TODO` în `app/src/main`. Păstrați semnăturile metodelor și nu modificați testele.

În Android Studio, deschideți `Proba2Test` din `app/src/test` și apăsați ▶ lângă **numele clasei** pentru a rula toate cele 21 de teste. Nu aveți nevoie de emulator.

Citiți `PUNCTAJ ESTIMAT` în consolă sau în `app/build/reports/punctaj.txt`. `BUILD SUCCESSFUL` nu înseamnă că toate testele au trecut. Punctajul este orientativ; nota finală se stabilește după verificarea soluției.

## 3. Pregătirea arhivei pentru Moodle

1. În `app/build.gradle.kts`, înlocuiți `Nume_Prenume` din `archiveFileName.set("Solutie_Nume_Prenume.zip")` cu numele și prenumele voastre. Exemplu: `archiveFileName.set("Solutie_Popescu_Ana.zip")`.
2. După ultima modificare a soluției, rulați task-ul `zipPentruMoodle` direct din același fișier, apăsând ▶ lângă `tasks.register<Zip>("zipPentruMoodle")`.
3. Verificați fișierul `.zip` din folderul `moodle/` al proiectului. Arhiva conține doar `app/src/main` și se poate genera chiar dacă nu trec toate testele.

## 4. Predarea

La finalul probei, vă anunț când începe predarea. Aveți **5 minute** pentru a încărca arhiva în sarcina grupei voastre:

- [Proba practică 2 - 1086](https://online.ase.ro/mod/assign/view.php?id=714405)
- [Proba practică 2 - 1088](https://online.ase.ro/mod/assign/view.php?id=714406)

Încărcați **un singur fișier `.zip`**, cel generat în `moodle/`, nu arhiva `.7z` de pe Desktop. Salvați modificările și verificați pe Moodle că apare fișierul corect. Aveți o singură încercare. Lucrările nepredate la timp nu se punctează.

## 5. Soluții oficiale

- [1086 – Biblioteca universitară](https://github.com/zeekliviu/seminarii-dam-2026/tree/Proba2-solutie-grupa1086/proba2)
- [1088 – Centrul de printare](https://github.com/zeekliviu/seminarii-dam-2026/tree/Proba2-solutie-grupa1088/proba2)

Pe branch-ul grupei voastre, actualizați proiectul cu `git pull`. În Android Studio, alegeți **File → Open** și deschideți folderul `proba2/` ca proiect separat. Aveți nevoie de internet la prima sincronizare și la prima rulare a testelor.

Comparați rezolvarea cu `ENUNT.md` și rulați clasa `Proba2Test`. Ambele soluții folosesc aceleași teste ca la probă.
