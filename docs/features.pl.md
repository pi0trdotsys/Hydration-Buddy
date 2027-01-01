# Kropi w szczegółach

[🇬🇧 English](features.md) · 🇵🇱 Polski

Część projektu [Kropi](../README.pl.md).

## Plan

Kropi bierze Twój cel, godziny picia i rozmiar szklanki, a to, czego brakuje, dzieli na równe porcje z godzinami. Przypomnienie brzmi wtedy tak:

> **💧 Serio, tak trudno?**
> Wypij 250 ml o 15:40 — i jeszcze 8× do 22:00, a cel 2 500 ml będzie zrobiony.

- Gdy zostaje mało czasu, porcje rosną, najwyżej do 500 ml i nie częściej niż co 20 minut. To, co się nie zmieści, zostaje na jutro: nerki wydalają ok. 0,8–1 litra na godzinę, więc więcej naraz nie pomaga.
- Rozwinięte powiadomienie pokazuje cały rozkład, bilans względem planu i czas od ostatniego łyka.
- Jeden przycisk zapisuje dokładnie najbliższą zaplanowaną porcję. Drugi, **Za 20 min**, odkłada przypomnienie.

### Twoje prawdziwe godziny

Kropi zapamiętuje, o której naprawdę pijesz, i tam przesuwa porcje. Ten sam cel u dwóch różnych osób:

```text
ranny ptaszek   08:00  08:30  09:00  12:00  13:00  17:30
wieczorny typ   09:20  16:30  18:30  19:00  19:30  20:15
```

Pierwsza porcja nigdy nie wypada później niż przy równym rozkładzie, żeby „piję dopiero wieczorem” nie utrwaliło się na stałe. Jeśli wolisz równy rytm, wyłącz w ustawieniach **Plan pod Twoje godziny**.

## Widgety

| Widget | Rozmiar | Co robi |
|---|---|---|
| Główny | od 2×1 do 4×4 | Pokazuje tyle, ile się mieści: pierścień z maskotką, pasek z dwoma przyciskami, kafelek z planem i czterema przyciskami, a na wyższym także wykres dnia |
| Dolej szklankę | 1×1 | Jedno dotknięcie zapisuje szklankę wody |
| Tygodniowy | 4×2 | Siedem dni jako słupki, średnia i seria; dotknięcie otwiera historię |

- **Wykres dnia.** Każdy schodek to jeden łyk podpisany objętością. Przerywana linia to plan, więc od razu widać, czy jesteś nad nią, czy pod nią.
- **Dwa pola z planem.** Po lewej to, ile powinno być już wypite, a gdy jesteś za planem: ile do niego brakuje, na pomarańczowo od dwóch szklanek zaległości. Po prawej najbliższa porcja i jej godzina, z paskiem pokazującym, ile jeszcze można zwlekać, a za planem „teraz”. W aplikacji to przycisk, który od razu zapisuje tę porcję.
- **Własne przyciski.** Przytrzymaj widget i wybierz **Konfiguruj**. Każdy z czterech przycisków może zapisywać inny napój i ilość, na przykład kawę 200 ml.
- **Te same przyciski w aplikacji.** Ekran główny pokazuje przyciski głównego widgetu w tej samej kolejności i ten sam pasek napojów. Przy kilku widgetach liczy się ostatnio zapisany zestaw. Przytrzymaj przycisk albo wybierz **Zmień przyciski**, żeby go zmienić; widget z tym samym zestawem zmieni się razem z aplikacją.
- **Inne napoje i wcześniejsze łyki.** Pasek pod przyciskami wybiera napój do najbliższego dolania. **＋ wpis** otwiera pełny edytor.
- **Poprawki.** Strzałka cofa ostatni wpis i na 10 sekund zmienia się w przywracanie. Dotknięcie wykresu otwiera dzisiejsze wpisy.
- **Kolory.** Własna paleta Kropi, jasna lub ciemna jak w systemie, ta sama paleta zawsze ciemna albo Material You z kolorów tapety (Android 12 lub nowszy). Aplikacja jest jasna lub ciemna jak telefon albo tak, jak wybierzesz w **Ustawienia > Wygląd**.
- **Ustawienia, które zostają.** Przyciski i kolory zostają w Kropi po usunięciu widgetu i trafiają do kopii zapasowej. Następny widget tego samego rodzaju zaczyna od nich. **Zapomnij zapamiętane** w zakładce **Widget** je usuwa.

Liczby i wykres płynnie dojeżdżają do nowej wartości, także po dolaniu z powiadomienia i z kafelka. O północy widget zaczyna od zera.

## Inne szybkie sposoby

- **Kafelek w Szybkich ustawieniach.** Wejdź w edycję kafelków w rozwijanym panelu i dodaj Kropi. Jedno dotknięcie zapisuje szklankę; na Androidzie 10 i nowszym kafelek pokazuje też bilans dnia.
- **Skróty.** Przytrzymaj ikonę aplikacji i wybierz **Szklanka** albo **500 ml**.
- **Naklejka NFC** na kubku albo butelce, co najmniej NTAG213. W ustawieniach dotknij **Zaprogramuj tag**, wybierz napój i ilość, i przyłóż telefon do naklejki. Od tej pory przyłożenie telefonu zapisuje ten napój. Dwa przyłożenia tej samej naklejki w ciągu 6 sekund liczą się jako jedno.
- **Adres.** Na naklejce jest zwykły adres `kropi://add?ml=250&drink=COFFEE`. Inna aplikacja może też dodać `at`, czyli czas w milisekundach do 31 dni wstecz, i `note`, czyli notatkę do 60 znaków.

## Cel

Cel dotyczy tylko napojów, a nie wody z jedzenia. Zaczyna się od 28 ml na kilogram masy ciała, zgodnie z zaleceniami EFSA i NASEM. Aktywność fizyczna dodaje 4 albo 8 ml na kilogram, a upał do 7 ml. Wynik mieści się między 1200 a 4000 ml i nie przekracza 300 ml na godzinę okna picia. W ustawieniach widać każdy składnik. Z Health Connect ostatnia waga i średnia kroków z tygodnia mogą zastąpić wartości wpisane ręcznie. Możesz też wpisać własną liczbę.

Automatyczny cel zmienia się potem razem z dniem:

| Co | Jak zmienia cel |
|---|---|
| Upał | Bierze prognozowane maksimum z Homebrew Weather: nic poniżej 24 °C, pełny dodatek od 32 °C. Bez tej aplikacji albo przy prognozie starszej niż 36 godzin liczy się temperatura wybrana ręcznie. |
| Treningi z Health Connect | Ok. 600 ml na godzinę, za sesje od 15 minut, do 1800 ml dziennie |
| Więcej ruchu niż zwykle | Ok. 60 ml na każdy dodatkowy tysiąc kroków albo 0,8 ml na dodatkową kilokalorię, zależnie od tego, co daje więcej, do 600 ml. „Zwykle” to średnia z ostatniego tygodnia, a treningi nie liczą się podwójnie. |
| Alkohol | Połowa jego objętości, do 600 ml |
| Odpowiedzi na pytanie „Jak dziś?” | Najwyżej 10% w górę lub w dół, od następnego dnia |

**Jak dziś?** Raz dziennie, od południa, Kropi pyta o kolor moczu; jasnożółty oznacza dobre nawodnienie. Ciemny kolor mimo wypicia co najmniej 85% celu podnosi go o 3%. Bardzo jasny trzeci raz z rzędu obniża go o 3%. Ciemny w dniu, w którym wypijesz za mało, niczego nie zmienia: winna jest ilość, a nie cel.

## Przypomnienia

Oprócz zaplanowanych porcji Kropi może przypomnieć:

- **Przed Twoją typową przerwą.** Sprawdza ostatnie trzy tygodnie, znajduje godziny, w których zwykle nie pijesz, i odzywa się krótko przed nimi. Potrzebuje co najmniej 7 dni z wpisami.
- **Po kawie albo herbacie,** jeśli w ciągu 20 minut nie zapiszesz wody. Włączasz to w ustawieniach.
- **Po powrocie do domu,** gdy telefon połączy się z domowym Wi-Fi, najwyżej raz na 3 godziny. Sieć wybierasz w ustawieniach. Android pokazuje jej nazwę tylko ze zgodą na lokalizację, a niektóre telefony wymagają zgody „zawsze”.
- **Po treningu** z Health Connect, z konkretną ilością, jeśli to włączysz.
- **Gdy zagrożona jest seria co najmniej 3 dni,** w ostatnich dwóch godzinach okna picia.

Po ostatniej godzinie picia przychodzi podsumowanie dnia: bilans, liczba łyków, seria i komentarz. W niedzielę wieczorem przychodzi podsumowanie tygodnia: dni z celem, średnia w porównaniu z poprzednim tygodniem, regularność, najlepszy dzień i jedna wskazówka z Twoich danych, na przykład „najsłabiej pijesz między 14:00 a 16:00”. Obejmuje siedem ostatnich zakończonych dni, więc trwająca niedziela nie zaniża wyniku.

W trybie „Nie przeszkadzać” przypomnienia czekają i przychodzą później. Po włączeniu opcji **Cisza podczas spotkań** czekają też na koniec spotkania. Kropi czyta kalendarz tylko na telefonie i tylko za Twoją zgodą.

## Dwa charaktery

Wspierający Kropi mówi jak przyjaciel po treningu. Zaczepny nie:

> Cztery godziny bez wody. Twoje nerki wypełniły właśnie wniosek o urlop bezpłatny.

Ma trzy poziomy: **Delikatnie**, **Normalnie** i **Ostro**. Ostatni jest bez cenzury, więc nie włącza się, dopóki go nie wybierzesz. Tekst zależy od tego, ile brakuje do celu i jak długo nie pijesz. Liczby i plan są zawsze te same; zmienia się tylko ton, także w aplikacji.

## Napoje

| Woda | Herbata | Mleko | Sok | Kawa | Napój gazowany | Alkohol |
|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| 100% | 90% | 90% | 85% | 80% | 70% | 0% |

- Powyżej ok. 400 mg kofeiny dziennie, czyli granicy podanej przez EFSA, kolejne kawy i herbaty liczą się o połowę słabiej.
- Żeby każdy napój liczył się w całości, wyłącz w ustawieniach **Nawodnienie netto**.
- Każdy napój pamięta Twoją typową porcję.
- **＋ Dodaj wpis** dopisuje łyk z dziś albo z wczoraj, o dowolnej godzinie i z notatką. Starszy dzień wybierz w kalendarzu w historii.
- Przesuń wpis z dzisiejszej listy w lewo, żeby go usunąć. Przez chwilę możesz go jeszcze przywrócić.

## Historia

- **Kalendarz.** Każdy dzień miesiąca ma kolor zależny od tego, ile celu udało się wypić. Dotknij dnia, żeby zobaczyć jego łyki, poprawić je albo dopisać brakujący.
- **Trendy.** Ten tydzień w porównaniu z poprzednim, godzina pierwszej szklanki, godziny, w których pijesz najwięcej i najmniej, oraz najlepsze dni tygodnia. Dzisiejszy dzień się nie liczy, bo jeszcze trwa.
- **Regularność.** W ilu dwugodzinnych oknach udało się cokolwiek wypić i jaka była najdłuższa przerwa. Kropi ostrzega, gdy w ciągu godziny wypijesz ponad litr.
- **Seria z tarczami.** Zaczynasz z jedną tarczą, a kolejną dostajesz za każde 7 dni z rzędu, najwyżej do dwóch. Opuszczony dzień zużywa tarczę, zamiast kończyć serię.
- **Eksport do CSV.** Całe dni albo pojedyncze wpisy z napojem i notatką. Nie wymaga dostępu do Twoich plików.

## Kopie zapasowe

- Kropi codziennie zapisuje kopię w `Download/Kropi/Kopie/Automatyczne` i trzyma 14 ostatnich. **Zapisz kopię** robi ją od razu, w `Download/Kropi/Kopie`.
- Przed odinstalowaniem aplikacji zrób kopię. Po ponownej instalacji wybierz **Przywróć z pliku…**, bo Android nie pokazuje nowej instalacji plików poprzedniej.
- Ten sam przycisk wczyta też plik CSV z eksportu historii i dopisze brakujące dni.
- Na Androidzie 8 i 9 kopie leżą w katalogu aplikacji i znikają razem z nią, więc najpierw skopiuj je w inne miejsce.

## Gdzie co zmienić

| Gdzie | Po co |
|---|---|
| Zgoda na powiadomienia | Przypomnienia z planem, podsumowania i wieść o nowej wersji (w wersji z GitHuba) |
| Ustawienia → **Cel dzienny** | Waga, aktywność i temperatura albo własna liczba |
| Ustawienia → **Aktywne godziny picia** | Przypomnienia tylko wtedy, kiedy chcesz |
| Ustawienia → **Ton powiadomień** | Wspierający albo zaczepny, w trzech poziomach |
| Zakładka **Widget** albo przytrzymanie ekranu głównego | Dodanie widgetu |
| Szybkie ustawienia → edycja kafelków | Woda z rozwijanego panelu |
| Ustawienia → **Bez ograniczeń baterii** | Przypomnienia o czasie, głównie na Xiaomi, POCO i Samsungu |

## Dostępność i animacje

Przyciski mają opisy dla TalkBacka. Każda zakładka pamięta miejsce, w którym ją zostawiasz, a dotknięcie aktywnej wraca na początek. Po zrobieniu celu pierścień świeci i leci konfetti. Wszystkie animacje znikają, gdy w ustawieniach systemu włączysz **Usuń animacje**.
