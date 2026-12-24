<div align="center">

<img src="docs/kropi.svg" width="96" alt="">

# Kropi

**Aplikacja na Androida, która mówi, ile wody wypić i o której, żeby domknąć dzienny cel.**

[🇬🇧 English](README.md) · 🇵🇱 Polski

[![CI](https://github.com/pi0trdotsys/Hydration-Buddy/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/Hydration-Buddy/actions/workflows/ci.yml)
[![Wydanie](https://img.shields.io/github/v/release/pi0trdotsys/Hydration-Buddy)](https://github.com/pi0trdotsys/Hydration-Buddy/releases/latest)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white)
[![Licencja](https://img.shields.io/github/license/pi0trdotsys/Hydration-Buddy)](LICENSE)
[![OpenSSF Scorecard](https://img.shields.io/ossf-scorecard/github.com/pi0trdotsys/Hydration-Buddy)](https://scorecard.dev/viewer/?uri=github.com/pi0trdotsys/Hydration-Buddy)

[**Pobierz**](https://github.com/pi0trdotsys/Hydration-Buddy/releases/latest) · [Historia zmian](https://github.com/pi0trdotsys/Hydration-Buddy/releases) · [Zgłoś problem](https://github.com/pi0trdotsys/Hydration-Buddy/issues)

</div>

Każda aplikacja do wody umie napisać „napij się”. Kropi rozpisuje resztę dnia: wypij 250 ml o 15:10, potem jeszcze cztery razy do 22:00 i cel jest zrobiony. Wodę zapisujesz jednym dotknięciem w powiadomieniu, na widgecie albo naklejką NFC na kubku, bez otwierania aplikacji.

Kropi mówi po polsku i po angielsku, a to, co pijesz, zostaje na Twoim telefonie.

## Zrzuty ekranu

| ![Dziś: 250 z 2000 ml, najbliższa porcja o 12:30, cztery przyciski dolewania i wykres dnia](docs/screenshots/app-today.png) | ![Plan na resztę dnia: siedem porcji po 250 ml z godzinami](docs/screenshots/app-plan.png) | ![Duży widget: postęp, najbliższa porcja, cztery przyciski dolewania i wykres dnia](docs/screenshots/widget-large.png) |
|:---:|:---:|:---:|
| Dziś | Plan na resztę dnia | Widget z wykresem |

<details>
<summary>Więcej ekranów</summary>

| ![Ustawienia: ton wspierający albo zaczepny i trzy poziomy docinków](docs/screenshots/app-settings.png) | ![Widget jako pasek: postęp, najbliższa porcja i dwa przyciski dolewania](docs/screenshots/widget-bar.png) |
|:---:|:---:|
| Ton przypomnień | Widget jako pasek |

</details>

*Zrzuty z telefonu z października 2026. Od tego czasu aplikacja i widgety zmieniły wygląd i umieją więcej.*

## Funkcje

- **Plan z ilościami i godzinami.** Kropi rozkłada to, czego brakuje, na resztę dnia. Gdy zostaje mało czasu, porcje rosną, ale nigdy ponad 500 ml; reszta czeka do jutra.
- **Woda bez otwierania aplikacji.** Z powiadomienia, z widgetu, z kafelka w Szybkich ustawieniach, ze skrótu pod ikoną albo z naklejki NFC.
- **Trzy widgety.** Główny ma cztery przyciski, które ustawiasz po swojemu, plan i wykres dnia. Jest też mały, który dolewa szklankę, i tygodniowy.
- **Cel policzony dla Ciebie.** Z wagi i aktywności, z dodatkiem za upał, trening i dni, w których ruszasz się więcej niż zwykle. W ustawieniach widać każdy składnik.
- **Twój rytm.** Porcje przesuwają się na godziny, w których naprawdę pijesz, a przypomnienie przychodzi tuż przed Twoją typową przerwą.
- **Cisza we właściwej chwili.** Poza Twoimi godzinami nie ma przypomnień. W trybie „Nie przeszkadzać” czekają na później, a jeśli to włączysz, także na koniec spotkania.
- **Dwa charaktery.** Kropi wspiera albo zaczepia. Zaczepny ma trzy poziomy, a najostrzejszy jest bez cenzury.
- **Różne napoje.** Kawa, herbata, sok czy napój gazowany liczą się częściowo. Alkohol nie liczy się wcale i podnosi cel.
- **Historia, którą można poprawić.** Kalendarz miesiąca, trendy, podsumowanie tygodnia z jedną wskazówką, eksport do CSV i seria, która przetrwa gorszy dzień.
- **Kopie zapasowe i aktualizacje.** Kopia powstaje codziennie i w razie potrzeby przywrócisz ją z pliku, a nowe wersje instalujesz z wnętrza aplikacji.

Wszystkie zasady i liczby opisuje [Kropi w szczegółach](docs/features.pl.md).

## Jak zacząć

### Instalacja

1. Na telefonie z Androidem 8 lub nowszym pobierz plik APK z [najnowszego wydania](https://github.com/pi0trdotsys/Hydration-Buddy/releases/latest) i go otwórz. Za pierwszym razem Android poprosi o zgodę na instalację.
2. Odpowiedz na kilka pytań: waga i aktywność, godziny, w których pijesz, i ton przypomnień.
3. Zgódź się na powiadomienia i włącz **Bez ograniczeń baterii**. Na telefonie Xiaomi albo POCO otwórz też ustawienia autostartu. Bez tego przypomnienia się spóźniają, a widget odświeża się dopiero po otwarciu aplikacji.
4. Dotknij **Dodaj widget** albo zrób to później w zakładce **Widget**.

### Aktualizacja

Kropi pyta GitHuba o nowe wersje w tle, najwyżej co 6 godzin, także przy wyłączonych przypomnieniach. O każdej powiadamia raz i pokazuje listę zmian: **Zaktualizuj** zaczyna pobieranie, a dotknięcie powiadomienia tylko otwiera listę. Wyłączysz to w **Ustawienia → Aktualizacje**, gdzie też widać wszystko, co się zmieniło od wersji, którą masz, także w wersjach pominiętych. Dotknij **Pobierz i zainstaluj** i potwierdź w oknie Androida; dane zostają. Po aktualizacji ta sama lista otworzy się raz sama.

Przed instalacją aplikacja sprawdza sumę SHA-256 pliku, nazwę pakietu, wersję i podpis.

### Sprawdzenie, skąd pochodzi plik

Od wersji 1.17.1 każdy plik APK z wydań ma podpisane poświadczenie: z którego commita i którym workflow powstał. Możesz je sprawdzić, mając [GitHub CLI](https://cli.github.com/) w wersji 2.49.0 lub nowszej:

```bash
gh attestation verify kropi-hydration-vX.Y.Z.apk --repo pi0trdotsys/Hydration-Buddy
```

Sukces oznacza, że to dokładnie ten plik, który zbudował workflow wydań tego repozytorium. Lista składników obok (`.sbom.cdx.json`) to zwykły załącznik bez takiego poświadczenia.

### Budowanie ze źródeł

Potrzebne są JDK 17 lub 21 i Android SDK (platforma 36).

```bash
git clone https://github.com/pi0trdotsys/Hydration-Buddy.git
cd Hydration-Buddy/android
./gradlew :app:assembleGithubDebug
```

Plik APK powstaje w `app/build/outputs/apk/github/debug/`. Ma podpis kluczem debug, więc nie zainstaluje się na wersji z wydań.

## Współpraca z innymi aplikacjami

- **Health Connect**, jeśli go połączysz. Kropi czyta stamtąd wagę, kroki, treningi i spalone kalorie do obliczenia celu, a zapisuje to, co pijesz, jako nawodnienie. Alkohol pomija.
- **[Homebrew Weather](https://github.com/pi0trdotsys/Homebrew-Weather)**, moja aplikacja pogodowa. Kropi bierze z niej tylko temperatury, bez lokalizacji, i w upał dodaje wodę. Bez niej temperaturę wybierasz ręcznie.
- **[Szpila](https://github.com/pi0trdotsys/Glow-Habit-Widget)**, moja aplikacja do nawyków. Woda zapisana w Kropi od razu się w niej pojawia, nawet gdy Szpila jest zamknięta. Odczyta ją tylko aplikacja podpisana tym samym kluczem, więc obie muszą pochodzić z wydań.
- **Naklejki NFC i inne aplikacje.** Adres `kropi://add?ml=250&drink=COFFEE` zapisuje napój, więc naklejkę zaprogramujesz dowolną aplikacją do tagów.

## Prywatność

- Bez konta, bez reklam i bez analityki. Wpisy, ustawienia i kopie zostają na telefonie. Może je objąć kopia zapasowa Androida.
- Wersja z GitHuba używa internetu tylko do aktualizacji: pyta GitHuba o nowe wersje, także w tle, dopóki nie wyłączysz **Powiadomień o nowych wersjach**, a pobiera je dopiero na Twoje polecenie. Nie wysyła niczego z aplikacji; jak każda strona, GitHub widzi Twój adres IP.
- Health Connect, kalendarz i lokalizacja są opcjonalne. Android nie pokazuje nazwy sieci Wi-Fi bez zgody na lokalizację, więc Kropi potrzebuje jej do jednej rzeczy: przypomnienia po powrocie do domu. Nie zapisuje, gdzie jesteś.

Pełna [polityka prywatności](docs/PRIVACY.md) jest po polsku i po angielsku.

## Technologie

- **Aplikacja:** Kotlin, Jetpack Compose z Material 3, widgety w Glance, Room, DataStore, WorkManager, klient Health Connect.
- **Testy:** JUnit i Robolectric, także dla ekranów; baza, kopie zapasowe i przyciski widgetu również na emulatorze.
- **Budowanie:** Gradle, `minSdk 26`, `targetSdk 36`.
- **Makieta webowa:** TanStack Start i React, uruchamiana przez Bun.

## Dla deweloperów

To samo sprawdza CI:

```bash
cd android
./gradlew testGithubDebugUnitTest testPlayDebugUnitTest lintGithubDebug lintPlayDebug assembleGithubDebug assemblePlayDebug bundlePlayRelease
```

Testy na emulatorze (`./gradlew connectedGithubDebugAndroidTest connectedPlayDebugAndroidTest`) CI uruchamia dopiero po scaleniu do `main`.

| Ścieżka | Co tam jest |
|---|---|
| `android/app/src/main/kotlin/com/kropi/hydration/data/` | Plan, cel, nawyki, seria i teksty obu charakterów |
| `…/widget/` | Trzy widgety w Glance; wykres rysuje ten sam kod co w aplikacji |
| `…/notifications/` | Przypomnienia, podsumowania i zasady ciszy |
| `…/backup/`, `…/health/`, `…/weather/`, `…/export/` | Kopie zapasowe, Health Connect, Homebrew Weather i dane dla Szpili |
| `android/app/src/github/`, `android/app/src/play/` | Różnice między dwoma wariantami |
| `src/` | Makieta webowa z przykładowymi danymi, z której pochodzi wygląd aplikacji: `bun install && bun run dev` |

**Dwa warianty.** `github` to plik APK z wydań: sam się aktualizuje i dzieli się wodą ze Szpilą. `play` jest przeznaczony dla Google Play: nie ma uprawnienia do internetu, aktualizatora, połączenia ze Szpilą ani przekleństw. Mają różne podpisy, więc jeden nie zainstaluje się na drugim. Budują je polecenia `./gradlew :app:assembleGithubRelease` i `./gradlew :app:bundlePlayRelease`. Kroki potrzebne do publikacji w sklepie opisuje [PLAY-STORE.md](docs/PLAY-STORE.md).

**Podpis.** Klucz podaje plik `android/keystore.properties`, którego nie ma w repozytorium (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`). Bez niego build używa klucza debug. Szpila czyta dane z Kropi tylko wtedy, gdy obie aplikacje mają podpis tym samym kluczem.

**Wydania** przygotowuje release-please na podstawie tytułów scalonych pull requestów; zobacz [CONTRIBUTING.md](CONTRIBUTING.md) i [RELEASING.md](docs/RELEASING.md). Opisy wersji do 1.17.0 są tylko na [stronie wydań](https://github.com/pi0trdotsys/Hydration-Buddy/releases), a opisy nowszych są po angielsku.

## Status projektu

Projekt aktywny. Znane ograniczenia:

- Aplikacji nie ma w Google Play; jedyne źródło to strona wydań.
- Cel jest przybliżeniem z ogólnych zaleceń i nie uwzględnia Twojego stanu zdrowia.
- Niektóre telefony, głównie Xiaomi, POCO i Samsung, usypiają aplikacje. Dopóki nie zdejmiesz ograniczeń baterii, przypomnienia mogą się spóźniać.
- Na Androidzie 8 i 9 kopie zapasowe leżą w katalogu aplikacji, który Android usuwa razem z nią. Przed odinstalowaniem Kropi skopiuj je w inne miejsce.
- Na telefonie ustawionym na język inny niż polski i angielski aplikacja jest po polsku. Na Androidzie 13 i nowszym jej język wybierzesz w ustawieniach systemu.

## Licencja

[MIT](LICENSE). Kropi nie jest wyrobem medycznym i nie zastępuje porady lekarza.
