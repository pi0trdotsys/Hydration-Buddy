<div align="center">

<img src="docs/kropi.svg" width="104" alt="Kropi" />

# Kropi (Hydration-Buddy)

**Kropi - offline Android water tracker with a plan · Kropi - offline'owy tracker nawodnienia na Androida z planem**

**Woda z planem.**
Nie „pamiętaj o piciu". Konkret: wypij 250 ml o 15:10, i jeszcze 4× do 22:00 - wtedy cel będzie zrobiony.

[🇬🇧 English](README.en.md) · 🇵🇱 Polski

<br />

[![Pobierz APK](https://img.shields.io/github/v/release/pi0trdotsys/Hydration-Buddy?label=Pobierz%20APK&style=for-the-badge&color=00DFE8&labelColor=020F19)](https://github.com/pi0trdotsys/Hydration-Buddy/releases/latest)
&nbsp;
![Android](https://img.shields.io/badge/Android-8%2B-00DFE8?style=for-the-badge&labelColor=020F19)
&nbsp;
![Offline](https://img.shields.io/badge/100%25-offline-00DFE8?style=for-the-badge&labelColor=020F19)
&nbsp;
[![CI](https://github.com/pi0trdotsys/Hydration-Buddy/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/Hydration-Buddy/actions/workflows/ci.yml)
&nbsp;
[![License](https://img.shields.io/github/license/pi0trdotsys/Hydration-Buddy)](LICENSE)
&nbsp;
[![OpenSSF Scorecard](https://img.shields.io/ossf-scorecard/github.com/pi0trdotsys/Hydration-Buddy?style=for-the-badge)](https://scorecard.dev/viewer/?uri=github.com/pi0trdotsys/Hydration-Buddy)

<br />

<img src="docs/screenshots/app-today.png" width="240" alt="Ekran główny: pierścień postępu, plan na teraz i wykres dnia" />
&nbsp;&nbsp;
<img src="docs/screenshots/app-plan.png" width="240" alt="Plan na resztę dnia z konkretnymi godzinami" />
&nbsp;&nbsp;
<img src="docs/screenshots/app-settings.png" width="240" alt="Ton powiadomień i ostrość docinków" />

</div>

<br />

## Funkcje

- Plan zamiast przypomnień: konkretne ilości i godziny na resztę dnia; porcje rosną, gdy zostaje mało czasu.
- Przycisk w powiadomieniu dolewa dokładnie najbliższą zaplanowaną porcję.
- Widgety na ekran główny: pasek 4×1, kafelek 2×1 i duży 2×2 z wykresem dnia oraz widgety 1×1 i tygodniowy; konfigurowalne przyciski, Material You.
- Woda bez otwierania aplikacji: kafelek w Szybkich ustawieniach, skróty spod ikony, tagi NFC (`kropi://add?ml=250&drink=COFFEE`).
- Dwie osobowości maskotki: wspierająca albo zaczepna (trzy poziomy).
- Cel policzony z wagi i aktywności (ok. 28 ml/kg z napojów), korygowany o pogodę (Homebrew Weather), trening i kroki (Health Connect), rodzaj napoju, alkohol i kofeinę.
- Uczy się Twoich godzin picia; przypomnienia szanują spotkania, „Nie przeszkadzać” i okno aktywności.
- Seria z tarczami, podsumowanie tygodnia, historia z kalendarzem miesiąca i trendami, eksport CSV.
- Codzienne kopie zapasowe (ostatnie 14) z przywracaniem; aktualizacje w aplikacji weryfikowane sumą SHA-256, pakietem, wersją i podpisem.
- Przekazuje wodę do [Szpili](https://github.com/pi0trdotsys/Glow-Habit-Widget) lokalnie na telefonie.
- 100% offline: bez konta, chmury, reklam i śledzenia.

## Technologie

- **Aplikacja Android (`android/`):** Kotlin, Jetpack Compose (Material 3), widgety Glance, Room, DataStore, WorkManager, klient Health Connect. minSdk 26, compile/target SDK 36.
- **Makieta webowa (`src/`):** TanStack Start + React, uruchamiana przez Bun.
- **CI/CD:** GitHub Actions (testy, lint, build debug; workflow wydań).

## Jak zacząć

### Instalacja APK

1. Pobierz plik **`kropi-hydration-….apk`** z
   [Releases](https://github.com/pi0trdotsys/Hydration-Buddy/releases/latest).
2. Otwórz go na telefonie i zezwól na instalację z tego źródła.
3. Uruchom Kropi, zgódź się na powiadomienia i wejdź w Ustawienia.

Wymagany Android 8.0 lub nowszy. Aktualizacje instalują się przez nadpisanie -
dane zostają.

### Zweryfikuj wydanie

Każdy APK z wydania ma poświadczenie pochodzenia buildu (kto, z którego commita i workflow go zbudował). Mając [GitHub CLI](https://cli.github.com/) w wersji 2.49.0 lub nowszej, pobierz APK i uruchom:

```bash
gh attestation verify kropi-hydration-vX.Y.Z.apk --repo pi0trdotsys/Hydration-Buddy
```

Sukces oznacza, że plik jest bajt w bajt tym, co zbudował workflow wydań tego repozytorium. SBOM w formacie CycloneDX obok (`kropi-hydration-vX.Y.Z.sbom.cdx.json`) jest zwykłym załącznikiem i nie ma poświadczenia.

### Budowanie ze źródeł

```bash
cd android
./gradlew :app:assembleRelease
./gradlew :app:testGithubReleaseUnitTest
```

Wymagany JDK 21 i Android SDK 36. Podpis i makietę webową (`bun install && bun run dev`) opisuje sekcja *Dla programistów* na końcu strony.

## Status projektu

Aktywny.

## Licencja

MIT - zobacz [LICENSE](LICENSE).

<br />

## ◉ Plan zamiast przypomnień

Każda apka do wody umie napisać „napij się". Kropi liczy, **ile i o której**,
żeby dzień się domknął:

> **💧 Serio, tak trudno?** · 10% • cel 2 500 ml
> Wypij 250 ml o 15:40 - i jeszcze 8× do 22:00, a cel 2 500 ml będzie zrobiony.

Plan bierze Twój cel, okno picia i rozmiar szklanki, rozkłada brakujące
mililitry na równe porcje i podaje godziny. Gdy do końca dnia zostało mało
czasu, sam zwiększa porcje, zamiast obiecywać cel nie do zrobienia. Po
rozwinięciu powiadomienia widzisz cały rozkład, bilans względem planu na tę
porę i czas od ostatniego łyka.

Przycisk w powiadomieniu dolewa **dokładnie tyle, ile przewiduje najbliższa
porcja** - jedno dotknięcie i wracasz do swoich spraw.

## ◉ Widget, który naprawdę coś mówi

<div align="center">
<img src="docs/screenshots/widget-bar.png" width="430" alt="Widget 4×1: postęp, najbliższa porcja i dwa przyciski dolewania" />
</div>

Nie sam procent i nie anonimowe słupki. Duży kafelek pokazuje **schodkową
linię nawodnienia**: każdy skok to jeden łyk, podpisany objętością, na osi z
godzinami i znacznikiem „teraz". Obok biegnie przerywana **linia planu** - od
razu widać, czy jesteś nad nią, czy pod.

Do tego dwie pigułki stanu: `PONIŻEJ PLANU / 507 ml` (na pomarańczowo, gdy
odstajesz) i `NASTĘPNE / 250 ml o 12:30` z paskiem pokazującym, ile jeszcze możesz zwlekać. Na dole seria, ostatni zapisany łyk i
ile porcji zostało do końca dnia.

Cztery przyciski dolewania są na kafelku, więc **woda loguje się bez
otwierania aplikacji**. Pomyłkę cofasz strzałką obok. Pasek pod przyciskami pozwala **wybrać napój** (herbata, kawa, sok…) na najbliższe dolanie, a „**＋ wpis**" otwiera pełny edytor - także na łyk z przeszłości. Widget ma trzy układy:
pasek 4×1, kafelek 2×1 i duży 2×2 - każdy pokazuje tyle, ile się mieści.

Widget **dopasujesz do siebie**: przytrzymaj go i wybierz „Konfiguruj", żeby każdy z czterech przycisków zapisywał to, co chcesz (np. „kawa 200" jednym dotknięciem), oraz wybrać styl - własna paleta Kropi (jasna lub ciemna wg systemu) albo **Material You** z kolorów tapety (jest też wariant „Kropi ciemny", zawsze ciemny). Napój ma też „typową porcję": kawa zapamiętuje, ile zwykle pijesz. Dotknięcie wykresu otwiera listę dzisiejszych wpisów do poprawy, a po cofnięciu pojawia się „**Przywróć**" na kilka sekund. Dolewanie na widgecie jest **płynne**: liczby, pierścień i wykres dojeżdżają do nowej wartości w ułamku sekundy zamiast przeskakiwać (także przy dolewaniu z powiadomienia i kafelka). Gdy jesteś za planem, widget mówi wprost „Wypij teraz 250 ml", a o północy sam się zeruje. Są też dwa mniejsze widgety: **1×1 „dolej szklankę"** i **tygodniowy** z siedmioma słupkami i serią.

**Ustawienia widgetu zostają w Kropi nawet po jego usunięciu**: własne kubki, stałe napoje i styl są zapamiętane osobno dla każdego rodzaju widgetu, więc nowy widget zaczyna od nich, a nie od zera (widać to w zakładce Widget, można też „zapomnieć" zapamiętane). Trafiają także do kopii zapasowej, więc wrócą po przeniesieniu na nowy telefon.

<div align="center">
<img src="docs/screenshots/widget-large.png" width="330" alt="Duży widget 2×2 z wykresem dnia" />
</div>

## ◉ Kropi dogryza. Albo nie - Ty decydujesz

Maskotka ma dwa charaktery. **Wspierający** mówi jak przyjaciel po treningu.
**Zaczepny** nie owija w bawełnę:

> Cztery godziny bez wody. Twoje nerki wypełniły właśnie wniosek o urlop
> bezpłatny. Nawet zupka chińska dostaje więcej wody niż ty. Wstawaj i pij.
> Nie będę powtarzał.

Ton zaczepny ma trzy poziomy: 🙂 **delikatnie** (przytyk bez ostrych słów),
😏 **normalnie** i 🔥 **ostro** - ten ostatni bez cenzury, więc włączasz go
świadomie. Docinek dobiera się do tego, jak daleko jesteś od celu i jak długo
nie piłeś. Liczby i plan zostają te same, zmienia się tylko ton - także
maskotki w aplikacji.

Wieczorem, po zamknięciu okna picia, przychodzi **podsumowanie dnia**: bilans,
liczba łyków, seria i komentarz w wybranym tonie.

## ◉ Cisza, gdy trzeba

Przypomnienie nie przerywa spotkania: Kropi zagląda do kalendarza w telefonie
(tylko lokalnie, za Twoją zgodą) i czeka, aż się skończy. To samo robi, gdy masz
włączone „Nie przeszkadzać". Przypomnienie nie przepada - odezwie się po
wszystkim.

## ◉ Uczy się Twoich godzin

Kropi zapamiętuje, o której **naprawdę** pijesz, i tam przesuwa porcje -
zamiast rozkładać je równo co tyle samo. Ten sam cel, dwie różne osoby:

```text
ranny ptaszek   08:00  08:30  09:00  12:00  13:00  17:30
wieczorny       09:20  16:30  18:30  19:00  19:30  20:15
```

Pierwsza porcja nigdy nie wypada później, niż wynikałoby z równego rozkładu -
żeby „piję dopiero wieczorem" nie utrwaliło się na stałe. Nie podoba Ci się?
Jeden przełącznik w Ustawieniach i wracasz do równego rytmu.

## ◉ Woda bez otwierania aplikacji

- **Widget** - cztery przyciski na ekranie głównym, pojemności ustawiasz sam.
- **Kafelek w Szybkich ustawieniach** - jedno dotknięcie z rozwijanego paska,
  bilans dnia w podtytule.
- **Skróty spod ikony** - przytrzymaj ikonę i wybierz „Szklanka" albo „500 ml".
- **Powiadomienie** - przycisk dolewa zaplanowaną porcję, drugi odkłada
  przypomnienie o 20 minut.

## ◉ Cel policzony pod Ciebie

Cel dotyczy **napojów**, nie całej wody z jedzeniem: opiera się na zaleceniach
EFSA i NASEM (ok. 28 ml na kg z napojów), plus dodatek za ruch i upał. Jest
**realny do wykonania** - nie przekracza ok. 300 ml na godzinę aktywnego okna, a
w Ustawieniach widać, z czego się składa. Plan nie każe wypić więcej niż 500 ml
naraz (nerki wydalają ok. 0,8–1 l na godzinę), a karta **Regularność** pokazuje,
w ilu dwugodzinnych oknach faktycznie piłeś, jaka była najdłuższa przerwa i
ostrzega, gdy wlewasz w siebie za dużo naraz.

Podajesz wagę i poziom aktywności - Kropi liczy cel (28 ml na kilogram z
napojów, plus bonus za upał i wysiłek). Wolisz własną liczbę?
Tryb ręczny i suwak. Do tego **aktywne godziny picia**, np. 8–22: w tym oknie
działają przypomnienia i liczy się tempo, poza nim Kropi daje spokój.

Chcesz, żeby cel liczył się sam? Połącz Kropi z **Health Connect**: waga i średnia
liczba kroków z tygodnia ustawiają cel, a to, co pijesz, trafia z powrotem do
Health Connect jako nawodnienie (alkohol pomijamy).

## ◉ Cel, który się dopasowuje

Automatyczny cel zmienia się w ciągu dnia razem z tym, co się dzieje - i w
Ustawieniach widać każdy składnik:

- **Pogoda z Homebrew Weather.** Jeśli masz moją aplikację pogodową, Kropi
  czyta z niej prognozowane **maksimum dnia** (tylko liczby, bez lokalizacji) i
  dodaje wodę płynnie: nic poniżej 24 °C, pełny dodatek od 32 °C. Bez niej albo
  gdy prognoza jest starsza niż 36 godzin, zostaje ręczny wybór temperatury.
- **Trening z Health Connect.** Sesje treningowe dodają ok. 600 ml na godzinę
  (środek widełek ACSM), a po treningu przychodzi przypomnienie z konkretną
  porcją.
- **Pytanie „jak dziś?"** - raz dziennie od południa: jak wygląda mocz (skala
  Armstronga: jasny = dobrze nawodniony). Ciemny po wypitym celu podnosi Twój cel
  o 3%, a bardzo jasny trzeci raz z rzędu go obniża - maksymalnie ±10%, od
  następnego dnia. Ciemny po niewypitym celu nic nie zmienia: winna jest ilość,
  nie cel.
- **Ruch ponad zwykłą dobę.** Ten sam przełącznik (Health Connect) bierze też kroki i
  spalone kalorie z dzisiaj, odlicza te z treningów (liczy je osobny dodatek) i
  dodaje wodę za to, co przekracza Twoją zwykłą dobę (średnia z tygodnia): ok. 60 ml
  na dodatkowy tysiąc kroków albo 0,8 ml na dodatkową kilokalorię - większa z dwóch
  wartości, nie suma, do 600 ml.
- **Alkohol i kofeina.** Alkohol się nie liczy i **podnosi dzisiejszy cel** o
  połowę swojej objętości (do 600 ml), do tego karta z ostrzeżeniem. Kawa i
  herbata liczą się normalnie do ok. 400 mg kofeiny dziennie (granica EFSA), a
  nadwyżka - w połowie.

## ◉ Podsumowanie tygodnia

W niedzielę wieczorem przychodzi powiadomienie: ile dni z celem, średnia (z porównaniem
do poprzedniego tygodnia), regularność, najlepszy dzień i **jedna konkretna wskazówka**
wybrana z danych - np. „najsłabiej pijesz między 14:00 a 16:00”, „pierwszy łyk wypada
średnio o 11:20” albo „alkohol w 4 dniach”. Liczy się siedem ostatnich zakończonych dni,
więc trwająca niedziela nie zaniża wyniku. To samo jest w Historii, w karcie
„Podsumowanie tygodnia”. Wyłączysz je w Ustawieniach.

## ◉ Dopracowane w użyciu

Pierścień i liczby dojeżdżają do wartości zamiast przeskakiwać, a po zrobieniu celu
pierścień zaczyna świecić i leci konfetti (tylko gdy cel domknął się na Twoich oczach,
a nie przy każdym otwarciu). Karty wjeżdżają łagodnie, zakładki przesuwają się w stronę, w
którą idziesz, a przyciski lekko „wciskają się” pod palcem. Wpis z dzisiejszej listy
usuwasz **przesunięciem w lewo** (z cofnięciem), każda zakładka pamięta pozycję
przewijania, a dotknięcie aktywnej zakładki przewija ją na górę. Wszystko to znika przy
systemowym „Usuń animacje”. **Co nowego** w opisie wydania pokazuje się sformatowane
(nagłówki, punkty, pogrubienia, odnośniki), a po aktualizacji Kropi sam otwiera okno z
nowościami.

## ◉ Seria z tarczą

Seria, która kończy się po pierwszym gorszym dniu, zniechęca. Dlatego zaczynasz z
jedną **tarczą**, a kolejną dostajesz za każde 7 dni z rzędu (maksymalnie dwie).
Opuszczony dzień zużywa tarczę zamiast zerować serię. Gdy seria jest zagrożona,
wieczorem przychodzi przypomnienie z tym, ile brakuje.

## ◉ Przypomnienia z Twoich nawyków

- **Uczone z nawyków.** Kropi sprawdza z ostatnich tygodni, w jakich godzinach
  zwykle nie pijesz (spotkania, jazda, praca), i przypomina **tuż przed taką
  przerwą**, jeśli dopiero co nie piłeś.
- **Po kawie szklanka wody.** Kawa albo herbata uruchamia odliczanie 20 minut;
  jeśli woda nie wpadła, przychodzi krótkie przypomnienie.
- **Po powrocie do domu.** Gdy telefon łączy się z domowym Wi-Fi. Android pozwala
  poznać nazwę sieci tylko ze zgodą na lokalizację, więc jest ona potrzebna
  (i tylko do tego); niektóre telefony w tle wymagają opcji „Zawsze".

Wszystkie szanują „Nie przeszkadzać", spotkania, okno aktywności i odroczenie.

## ◉ Tagi NFC

Naklejka na kubku albo butelce, która po **przyłożeniu telefonu** dolewa dokładnie
to, co w niej zapisano - np. „kawa 200 ml". W Ustawieniach wybierasz napój i
ilość, przykładasz telefon do tagu i gotowe (potrzebny tag co najmniej NTAG213).
Odczyt nie wymaga żadnych uprawnień, a dwa przyłożenia tego samego tagu w ciągu
6 sekund liczą się jako jedno. Zawartość to zwykły adres
`kropi://add?ml=250&drink=COFFEE`, więc tag zapiszesz też dowolną aplikacją do
tagów.

## ◉ Historia, która nie kłamie

Każdy zamknięty dzień ląduje w historii: ile wypite, jaki był cel, czy się
udało. Tydzień, **kalendarz miesiąca** (każdy dzień zabarwiony wg realizacji
celu, strzałkami cofasz się do starszych miesięcy), **ostatnie 30 dni**,
najlepszy dzień i **seria** - liczone z prawdziwych zapisów, nie z
przykładowych danych. Dotknij dnia w kalendarzu, żeby zobaczyć jego łyki,
poprawić je albo **dopisać zapomniany**. Karta **Trendy** porównuje tydzień z
poprzednim, pokazuje, o której zwykle pijesz pierwszą szklankę, w których
godzinach pijesz najwięcej i które dni tygodnia wychodzą Ci najlepiej (bez
dzisiejszego dnia, bo ten jeszcze trwa). Całość
(dni albo pojedyncze wpisy z napojem i notatką) wyeksportujesz do **CSV** jednym
dotknięciem, bez żadnych uprawnień do pamięci.

## ◉ Nie tylko woda

Dotknij wpisu na osi czasu albo **„＋ Dodaj wpis"**, żeby dopisać łyk wstecz
(dziś lub wczoraj, o dowolnej godzinie), zmienić ilość albo dodać notatkę.
Każdy wpis ma **rodzaj napoju**: herbata, kawa, sok czy mleko liczą się do celu
częściowo (kawa np. 80%), napój gazowany 70%, alkohol wcale. Wolisz liczyć
wszystko 1:1? Wyłącz „Nawodnienie netto" w Ustawieniach. Historia pokazuje,
**co pijesz** w ostatnich 30 dniach.

## ◉ Kopie zapasowe i aktualizacje

Jak w Szpili: **kopia codziennie** (ostatnie 14) i kopia na żądanie ląduje w
`Pobrane/Kropi/Kopie`, a Ustawienia pokazują listę z przywracaniem. Przed
odinstalowaniem zrób kopię, a po ponownej instalacji wybierz ją przez
**Przywróć z pliku…** (nowa instalacja nie widzi plików poprzedniej - tak działa
Android). To samo okno wczyta też **CSV z eksportu historii**, jeśli używasz
starszej wersji bez kopii.

Aktualizacje przychodzą z tego repozytorium: Kropi sprawdza wydania,
**powiadamia, gdy jest nowsze**, i wypisuje wszystkie zmiany od Twojej wersji,
także z wersji pominiętych po drodze. Potem pobiera APK i przed instalacją
weryfikuje sumę, pakiet, wersję i podpis. Zostaje ci jedno potwierdzenie w oknie
systemu.

## ◉ Działa ze Szpilą

Masz [Szpilę](https://github.com/pi0trdotsys/Glow-Habit-Widget)? Woda logowana
w Kropi **trafia do niej sama** - koniec z wpisywaniem tego samego dwa razy.
Każde dolanie odświeża zadanie i widżety Szpili od razu, nawet gdy jest
zamknięta. Dane przechodzą lokalnie, przez dostawcę chronionego podpisem
aplikacji: czyta je wyłącznie Szpila, nic nie wychodzi z telefonu. Warunek: obie
aplikacje muszą być podpisane **tym samym kluczem** (patrz niżej).

<br />

---

<br />

## ◉ Po polsku i po angielsku

Interfejs, powiadomienia, widgety i teksty maskotki są w dwóch językach. Język
wybierzesz w ustawieniach Androida (**Aplikacje → Kropi → Język**) albo
zostawisz taki jak w telefonie. Aplikacja uwzględnia czytniki ekranu: przyciski
mają opisy dla TalkBacka, a elementy dotykowe mają co najmniej 48 dp.

## ▸ Pierwsze 2 minuty, które robią różnicę

Przy pierwszym uruchomieniu Kropi przeprowadzi Cię przez to samo w czterech
ekranach (cel, godziny, ton, powiadomienia, widget) - poniżej ściąga, gdzie
wszystko potem zmienisz.

|     | Gdzie                                                        | Po co                                                 |
| --- | ------------------------------------------------------------ | ----------------------------------------------------- |
| 🔔  | Zgoda na powiadomienia                                       | Przypomnienia z planem i podsumowanie dnia            |
| ⚖️  | Ustawienia → waga, temperatura, aktywność                    | Cel policzony pod Ciebie                              |
| 🕗  | Ustawienia → **Aktywne godziny picia**                       | Przypomnienia tylko wtedy, kiedy chcesz               |
| 😈  | Ustawienia → **Ton powiadomień**                             | Wspierający albo zaczepny, w trzech poziomach         |
| ➕  | Przytrzymaj ekran główny → **Widżety** → Kropi               | Dolewanie jednym dotknięciem                          |
| ⚡  | Szybkie ustawienia → edytuj kafelki → **Kropi**              | Woda z rozwijanego paska                              |
| 🔋  | Ustawienia systemu → Bateria → Kropi → **Bez ograniczeń**    | Przypomnienia punktualnie (Xiaomi, POCO, Samsung)     |

## ▸ Twoje dane są twoje

Wszystko zostaje na telefonie. **Bez konta, bez chmury, bez reklam, bez
śledzenia**. Internet służy wyłącznie do pytania GitHuba o nową wersję
(bez żadnych danych o tobie). Historię wyeksportujesz do CSV, kiedy chcesz, a
kopię zapasową zrobisz jednym dotknięciem. Jedyne, co wychodzi poza Kropi, to
woda przekazywana lokalnie do Szpili, jeśli ją masz. Zgoda na lokalizację jest
opcjonalna i służy tylko do rozpoznania domowej sieci Wi-Fi; temperaturę Kropi
bierze z Homebrew Weather lokalnie, bez internetu.

<br />

<div align="center">

**Kropi** · woda z planem

<img src="docs/kropi.svg" width="64" alt="Kropi" />

</div>

<br />

<details>
<summary><b>Dla programistów</b></summary>

<br />

Repozytorium trzyma dwie rzeczy renderujące ten sam design:

- **`android/`** - właściwa aplikacja: Kotlin, Jetpack Compose, widget w
  Glance, stan w DataStore, przypomnienia na WorkManagerze. Sieć tylko do
  sprawdzania i pobierania aktualizacji z GitHuba.
- **`src/`** - makieta webowa (TanStack Start + React), z której wziął się
  design systemu: paleta, pierścień postępu, maskotka i układ kafelków.

Wybrane miejsca w kodzie:

| Plik | Za co odpowiada |
| --- | --- |
| [`data/HydrationPlan.kt`](android/app/src/main/kotlin/com/kropi/hydration/data/HydrationPlan.kt) | Rozkład porcji na godziny, w tym tryb adaptacyjny (kwantyle profilu godzinowego) |
| [`data/HydrationRepository.kt`](android/app/src/main/kotlin/com/kropi/hydration/data/HydrationRepository.kt) | Stan dnia, historia 400 dni, seria, profil godzinowy |
| [`data/SnarkContent.kt`](android/app/src/main/kotlin/com/kropi/hydration/data/SnarkContent.kt) | Druga osobowość Kropi: tytuły, docinki i zamknięcia w trzech poziomach ostrości |
| [`widget/HydrationWidget.kt`](android/app/src/main/kotlin/com/kropi/hydration/widget/HydrationWidget.kt) | Widget Glance w `SizeMode.Exact`; stan zbierany jako `Flow` **wewnątrz** `provideContent` |
| [`widget/WidgetGraphics.kt`](android/app/src/main/kotlin/com/kropi/hydration/widget/WidgetGraphics.kt) | `IntakeChart` - wykres dnia rysowany tym samym kodem na bitmapie (widget) i na `Canvas` (aplikacja) |
| [`backup/BackupStore.kt`](android/app/src/main/kotlin/com/kropi/hydration/backup/BackupStore.kt) | Kopie w `Download/Kropi/Kopie` przez MediaStore, kopia dzienna z rotacją 14; format w `BackupFormat.kt` |
| [`update/UpdateManager.kt`](android/app/src/github/kotlin/com/kropi/hydration/update/UpdateManager.kt) | Tylko wariant `github`: aktualizacje z wydań GitHuba (pobranie, SHA-256, kontrola pakietu/wersji/podpisu, instalator systemu). Wariant `play` ma atrapę ([`src/play`](android/app/src/play/kotlin/com/kropi/hydration/update/UpdateManager.kt)) |
| [`export/HydrationExportProvider.kt`](android/app/src/main/kotlin/com/kropi/hydration/export/HydrationExportProvider.kt) | Dostawca tylko do odczytu dla Szpili, chroniony uprawnieniem na poziomie podpisu |

```bash
cd android
./gradlew :app:assembleGithubRelease        # APK z wydań GitHuba (samoaktualizacja, integracja ze Szpilą)
./gradlew :app:testGithubDebugUnitTest
adb install -r app/build/outputs/apk/github/release/app-github-release.apk
./gradlew :app:bundlePlayRelease            # bundle (AAB) dla Google Play — bez INTERNET i instalatora
```

Dwa warianty: **`github`** (APK z wydań, własne aktualizacje, integracja ze Szpilą na uprawnieniu
podpisu) i **`play`** (Google Play: aktualizuje sklep, brak `INTERNET`, instalatora APK i integracji
ze Szpilą). Polityka prywatności: [`docs/PRIVACY.md`](docs/PRIVACY.md).

Wymagany JDK 21 i Android SDK 36. **Podpis:** `android/keystore.properties`
(poza gitem; `storeFile`, `storePassword`, `keyAlias`, `keyPassword`) - ten sam
klucz co w Szpili, bo uprawnienie `READ_HYDRATION` ma poziom `signature` i bez
zgodnego podpisu Szpila nie dostanie żadnych danych. Bez tego pliku build
wraca do klucza debug (instaluje się, ale z Szpilą nie rozmawia). Jeden klucz
dla wszystkich wydań sprawia też, że aktualizacje instalują się bez
odinstalowywania.

Makieta webowa: `bun install && bun run dev`.

</details>
