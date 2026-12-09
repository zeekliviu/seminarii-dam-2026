# 11 - Grafică 2D pe Canvas

## Obiective

- să înțelegeți pe scurt **cum se desenează** pe Android (Views, `Canvas` / `Paint`, alternative) și când alegeți fiecare;
- să construiți o **histogramă cu bare**: pe 1086, câte anunțuri are fiecare **categorie**; pe 1088, câte abonamente are fiecare **frecvență**;
- să desenați barele într-un `View` propriu (`onDraw` + `Canvas` + `Paint`);
- să deschideți graficul din meniul din toolbar.

## De unde porniți

- Starea de la finalul Seminarului 10 (tag `Seminar_10-grupa1086` sau `Seminar_10-grupa1088`, ori branch-ul grupei: `git pull` sau **Clone Repository** din Android Studio - vezi [README](../README.md)).
- Lista din `MainActivity` (cea pe care o vedeți pe ecran: Room, cloud sau ce folosiți acum). Graficul agregă **aceleași** obiecte.

## 1. Ce vrem să facem azi

Nu desenăm „ceva abstract pe ecran”. Avem deja o listă de `Anunt` / `Abonament`. Vrem un ecran nou, deschis din meniu, pe care:

1. numărăm câte elemente cad în fiecare etichetă de Spinner (`Categorie` / `Frecventa`);
2. desenăm o **bară verticală** pe etichetă, cu înălțimea proporțională cu numărul;
3. scriem eticheta sub bară.

Asta e o **histogramă pe categorii** (bar chart pe frecvențe de apariție). În aplicațiile reale ați lua adesea o librărie de chart-uri; la disciplină învățați **primitivul**: un `View` care desenează singur, cu API-ul din platformă.

Ce vă trebuie, pe scurt:

| Piesă                           | Rol                                       |
| ------------------------------- | ----------------------------------------- |
| Agregare `Map<String, Integer>` | etichetă → număr                          |
| `BarChartView`                  | `View` propriu care desenează barele      |
| `BarChartActivity` + layout     | ecranul care ține view-ul și îi dă datele |
| Item de meniu „Grafic”          | deschide ecranul din `MainActivity`       |

## 2. Cum desenăm pe Android

Pe stack-ul nostru (Java + Views) și în industrie apar câteva căi. Nu le implementați pe toate azi; merită să știți **ce există** și **când**.

### 2.1. `View` + `onDraw` + `Canvas` + `Paint` (ce facem la oră)

Orice control de pe ecran e un `View` (`TextView`, `Button`, rădăcina din XML). Când platforma nu vă dă controlul dorit:

1. extindeți `View` (sau `ViewGroup`, dacă e nevoie de copii);
2. suprascrieți **`onDraw(Canvas canvas)`**;
3. țineți unul sau mai multe obiecte **`Paint`** (culoare, grosime, text, anti-alias);
4. pe `canvas` apelați `drawRect`, `drawText`, `drawLine`, `drawPath` etc.

Sistemul apelează `onDraw` când view-ul trebuie pictat (prima apariție, resize, după `invalidate()`). **Nu** apelați `onDraw` voi. Când schimbați datele pe care le desenați, apelați **`invalidate()`**: cere o trecere nouă prin `onDraw`.

Coordonate: originea `(0, 0)` e colțul **stânga-sus** al view-ului; `x` crește spre dreapta, `y` spre jos. Dimensiunile utile le luați din `getWidth()` / `getHeight()` (și padding).

Good practice pe acest drum:

- creați `Paint`-urile **o dată** (câmpuri pe clasă / în constructor), nu la fiecare `onDraw` (alocări inutile pe firul UI);
- în `onDraw` evitați muncă grea (rețele, interogări Room): pregătiți datele înainte și doar desenați;
- pentru animații sau redesenări dese, țineți logica ușoară; altfel riscați drop de cadre.

Documentație: [Custom drawing](https://developer.android.com/develop/ui/views/layout/custom-views/custom-drawing), [Canvas](https://developer.android.com/reference/android/graphics/Canvas), [Paint](https://developer.android.com/reference/android/graphics/Paint), [View.invalidate](<https://developer.android.com/reference/android/view/View#invalidate()>)

### 2.2. `Drawable` / shape XML

Pentru fundaluri, borduri, iconițe simple, platforma oferă `Drawable` (inclusiv shape-uri din XML: `res/drawable/*.xml` cu `<shape>`). Nu înlocuiesc un grafic dinamic pe date, dar sunt calea corectă pentru UI static. Docs: [Drawable resources](https://developer.android.com/guide/topics/resources/drawable-resource).

### 2.3. `SurfaceView` / `TextureView` / OpenGL

Când desenul e **continuu și greu** (joc, preview cameră, video), UI thread-ul nu mai e locul potrivit. **`SurfaceView`** (și variante cu OpenGL ES) desenează pe o suprafață separată, adesea de pe alt fir. **`TextureView`** e util când aveți nevoie de transformări / alpha ca la un `View` normal. Pentru o histogramă din listă, e overkill. Docs: [SurfaceView](https://developer.android.com/reference/android/view/SurfaceView), arhitectură grafică: [Graphics architecture](https://source.android.com/docs/core/graphics/architecture).

### 2.4. Jetpack Compose

În proiectele noi pe Kotlin, desenul custom trece de obicei prin modificatori (`drawBehind`, `drawWithCache`) sau composable-ul `Canvas`, cu un `DrawScope`. Pe sub capotă tot ajunge la un canvas; API-ul e altul. Noi rămânem pe Java + Views. Docs: [Graphics in Compose](https://developer.android.com/develop/ui/compose/graphics/draw/overview).

### 2.5. Librării de chart-uri (industrie)

Pentru dashboard-uri reale: **MPAndroidChart**, **Vico**, chart-uri din Material / librării comerciale etc. Ele gestionează axe, gesturi, animații, legende. La seminar **nu** le folosim: se dorește să vedeți `drawRect` / `drawText` și proporțiile. În proiecte de firmă, pentru un bar chart de producție, ați evalua mai întâi o librărie; un `View` scris de mână merită când aveți un desen foarte specific sau o constrângere didactică / de dependențe.

**Azi:** mergem pe calea 2.1 - `BarChartView` pe `Canvas`.

## 3. `BarChartView`

### 3.1. Crearea clasei

Pe pachetul `ro.ase.semdam`: **New → Package** → `grafic`. Apoi **New → Java Class** → `BarChartView`.

Când puneți view-ul în XML, sistemul apelează constructorul cu `Context` și `AttributeSet`. Acela vă trebuie.

### 3.2. Scheletul

```java
package ro.ase.semdam.grafic;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public class BarChartView extends View {

    private Map<String, Integer> date = new LinkedHashMap<>();
    private final Paint paintBara = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintText = new Paint(Paint.ANTI_ALIAS_FLAG);

    public BarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        paintBara.setColor(Color.rgb(70, 130, 180));
        paintText.setColor(Color.BLACK);
        paintText.setTextSize(36f);
    }

    public void setDate(Map<String, Integer> date) {
        this.date = date != null ? new LinkedHashMap<>(date) : new LinkedHashMap<>();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // desenul barelor - mai jos
    }
}
```

**Anti-aliasing.** Ecranul e o grilă de pixeli. Fără anti-aliasing, o muchie oblică sau un contur de literă arată „în trepte” (pixelii sunt ori aprinși, ori stinși - ca un zid din Lego văzut de aproape). Cu `Paint.ANTI_ALIAS_FLAG`, sistemul amestecă pe margine culori intermediare (semi-transparente), ca muchia să pară continuă. În viața reală: fotografia unui telefon pe o linie fină de pe ecran - fără anti-aliasing vedeți dinții de ferăstrău; cu anti-aliasing, linia arată curată, ca pe hârtie tipărită. Costul e puțin mai multă muncă la desen; pentru bare și text pe un grafic, merită. Fără flag, barele și literele pot părea zimțate, mai ales pe diagonale și pe fonturi mici.

`setDate` face o **copie** a map-ului (`new LinkedHashMap<>(date)`), ca view-ul să nu împartă aceeași instanță cu Activity-ul: dacă cineva modifică map-ul original după apel, desenul nu se schimbă din greșeală. Apoi `invalidate()` cere o trecere nouă prin `onDraw`.

### 3.3. `onDraw`: bare proporționale

Ideea: găsiți maximul din valori; înălțimea barei = `(valoare / max) * înălțimeUtilă`. Lățimea barei și spațiile le împărțiți pe lățimea view-ului. Sub bare lăsați loc pentru text.

```java
@Override
protected void onDraw(Canvas canvas) {
    super.onDraw(canvas);

    if (date.isEmpty()) {
        String mesaj = "Nu există date";
        float x = getWidth() / 2f - paintText.measureText(mesaj) / 2f;
        Paint.FontMetrics fm = paintText.getFontMetrics();
        float y = getHeight() / 2f - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(mesaj, x, y, paintText);
        return;
    }

    int max = 1;
    for (int v : date.values()) {
        max = Math.max(max, v);
    }

    float leftPad = getPaddingLeft();
    float topPad = getPaddingTop();
    float latimeUtila = getWidth() - leftPad - getPaddingRight();
    float inaltimeUtila = getHeight() - topPad - getPaddingBottom() - 80f;
    int n = date.size();
    float latimeBara = latimeUtila / (n * 2f);
    float x = leftPad + latimeBara / 2f;

    for (Map.Entry<String, Integer> e : date.entrySet()) {
        float inaltimeBara = (e.getValue() / (float) max) * (inaltimeUtila * 0.85f);
        float bottom = topPad + inaltimeUtila;
        float top = bottom - inaltimeBara;
        float left = x;
        float right = x + latimeBara;

        canvas.drawRect(left, top, right, bottom, paintBara);
        canvas.drawText(e.getKey(), left, bottom + 48f, paintText);

        x += latimeBara * 2f;
    }
}
```

`80f` / `48f` sunt puncte de plecare (loc pentru etichetă). Pe emulator, dacă textul iese din ecran sau barele sunt prea înguste, ajustați. O singură categorie → o singură bară, la înălțime maximă (ea e `max`).

## 4. `BarChartActivity` și layout-ul

### 4.1. Activity

Pe `ro.ase.semdam`: **New → Activity → Empty Views Activity** → `BarChartActivity`, Language **Java**. Șablonul înregistrează ecranul în Manifest. View Binding ca pe `BnrActivity` (`ActivityBarChartBinding`).

### 4.2. Layout (`activity_bar_chart.xml`)

Rădăcina: `ConstraintLayout` cu `android:id="@+id/main"` (insets / EdgeToEdge, ca pe celelalte ecrane). În locul conținutului gol, view-ul vostru cu **numele complet de clasă**:

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <ro.ase.semdam.grafic.BarChartView
        android:id="@+id/barChart"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:padding="16dp"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### 4.3. `onCreate`: agregare + `setDate`

Ca să ajungă lista pe ecranul nou, la oră folosim un **câmp static** pe Activity: înainte de `startActivity`, din `MainActivity`, îi dați referința listei. E o scurtătură de laborator; într-o aplicație mare ați prefera Intent cu date (sau o sursă comună gen ViewModel / bază). Pentru a vedea barele e suficient. Alternativ ați putea trimite în Intent două `ArrayList` (etichete + valori).

În `onCreate`, **după** `setContentView` și insets, reduceți lista la **etichetă → număr**, ca **variabilă locală**, apoi o dați view-ului. Nu construiți map-ul în `onDraw` (acolo doar desenați) și nu țineți logica de numărare pe `BarChartView`.

Pe 1086 (câte anunțuri pe categorie; eticheta ca în Spinner):

```java
public class BarChartActivity extends AppCompatActivity {

    public static List<Anunt> sursa = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        ActivityBarChartBinding binding = ActivityBarChartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Map<String, Integer> peCategorie = new LinkedHashMap<>();
        for (Anunt a : sursa) {
            String eticheta = Categorie.etichetaDin(a.getCategorie());
            peCategorie.merge(eticheta, 1, Integer::sum);
        }
        binding.barChart.setDate(peCategorie);
    }
}
```

`LinkedHashMap` păstrează ordinea de apariție. `merge(eticheta, 1, Integer::sum)` pune 1 la prima apariție a etichetei și adună 1 la următoarele. Dacă `sursa` e goală, map-ul e gol - iar `BarChartView` afișează „Nu există date”.

Pe 1088: `List<Abonament> sursa` și `Frecventa.etichetaDin`. Importuri: lista, map-ul, `Categorie` / `Frecventa`, binding, EdgeToEdge / insets ca pe celelalte ecrane.

## 5. Intrarea din meniu

În `meniu_principal.xml`:

```xml
<item
    android:id="@+id/action_grafic"
    android:title="Grafic"
    app:showAsAction="never" />
```

În `MainActivity.onOptionsItemSelected`:

```java
if (id == R.id.action_grafic) {
    BarChartActivity.sursa = anunturi; // 1088: abonamente
    startActivity(new Intent(this, BarChartActivity.class));
    return true;
}
```

Rulați cu două-trei elemente pe categorii (sau frecvențe) diferite. Din meniu → Grafic: barele trebuie să reflecte numărul pe etichetă.

## 6. Live assignment

Al patrulea live assignment din semestru (seminariile cu live assignments: **3, 5, 7** și **11**; vezi [README](../README.md)). Extindeți **agregarea** desenată în `BarChartView`, pe baza graficului din acest seminar. **Cerința exactă se anunță la oră** pe Moodle, separat pe fiecare grupă.

### Evaluare

- **Pondere:** 5% din nota finală (unul din cele patru live assignments; împreună 20%).
- **Mod:** verificare pe calculatorul vostru, la oră, cu un demo propus de mine.
- **Condiție pentru a primi punctaj:** treceți demo-ul (barele reflectă regula anunțată; lista goală nu închide aplicația).
- **Fără punctaj intermediar:** live assignment-ul este totul sau nimic. Ori primiți cei 5%, ori 0 pentru acest exercițiu.

## Verificare

- [ ] Știți pe scurt diferența dintre `View`+`Canvas`, Surface/OpenGL, Compose și librăriile de chart-uri - și de ce azi desenăm pe `Canvas`.
- [ ] `BarChartView` e în pachetul `grafic` și apare în `activity_bar_chart.xml` cu numele complet.
- [ ] Meniul „Grafic” deschide ecranul; barele urmăresc categoriile / frecvențele din listă.
- [ ] Lista goală desenează „Nu există date”, fără excepție.
- [ ] Live assignment (anunțat la oră): regula de agregare de pe Moodle, pe grupa voastră.

## Bibliografie

- [Custom drawing](https://developer.android.com/develop/ui/views/layout/custom-views/custom-drawing)
- [Canvas](https://developer.android.com/reference/android/graphics/Canvas)
- [Paint](https://developer.android.com/reference/android/graphics/Paint)
- [Drawable resources](https://developer.android.com/guide/topics/resources/drawable-resource)
- [SurfaceView](https://developer.android.com/reference/android/view/SurfaceView)
- [Graphics in Compose](https://developer.android.com/develop/ui/compose/graphics/draw/overview)
- [Graphics architecture (AOSP)](https://source.android.com/docs/core/graphics/architecture)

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
