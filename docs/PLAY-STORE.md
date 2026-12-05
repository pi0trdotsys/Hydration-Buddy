# Publikacja Kropi w Google Play

Ten dokument zbiera wszystko, co trzeba mieć i zrobić, żeby wydać wariant `play`, oraz gotowe
odpowiedzi do formularzy Play Console. Gotowe materiały leżą w repo:

| Co | Gdzie |
| --- | --- |
| Tytuł, krótki i pełny opis (PL, EN), zmiany w wersji | `fastlane/metadata/android/<pl-PL, en-US>/` |
| Ikona 512×512 i feature graphic 1024×500 | `fastlane/metadata/android/<język>/images/` |
| Zrzuty ekranu telefonu (PL) | `fastlane/metadata/android/pl-PL/images/phoneScreenshots/` |
| Generator ikony i feature graphic | `scripts/make-store-graphics.py` (`python scripts/make-store-graphics.py`) |
| Polityka prywatności (PL i EN) | [`docs/PRIVACY.md`](PRIVACY.md) |
| Workflow budujący AAB | `.github/workflows/play-bundle.yml` ("Bundle Play") |

Domyślny język wpisu: **polski (pl-PL)**; angielski dodajesz jako tłumaczenie.

## 1. Dwie wersje: Twoja i sklepowa

| | `github` (Twoja) | `play` (sklep) |
| --- | --- | --- |
| Skąd | APK z wydań GitHuba | Google Play |
| Aktualizacje | własny aktualizator z GitHuba | Google Play |
| Uprawnienia | `INTERNET`, `REQUEST_INSTALL_PACKAGES` | brak obu |
| Integracja ze Szpilą | tak (uprawnienie podpisu) | nie |
| Docinki w trybie „ostro" | bez cenzury | bez przekleństw (`BuildConfig.CLEAN_CONTENT`) |
| Podpis | klucz Szpili (`android/keystore.properties`) | klucz uploadu → Play App Signing |
| Build | `assembleGithubRelease` | `bundlePlayRelease` |

Obie wersje mają to samo `applicationId` (`com.kropi.hydration`), ale **różne podpisy, więc na jednym
telefonie nie da się ich zainstalować jedna na drugiej**. Przejście z wersji `github` na `play`:
zrób kopię w Kropi (Ustawienia → kopia zapasowa), odinstaluj, zainstaluj z Play i wybierz
„Przywróć z pliku…".

**Jak wydawać obie naraz:**

1. Podbij `versionCode` i `versionName` w `android/app/build.gradle.kts` (jedna wartość dla obu wersji,
   `versionCode` zawsze rośnie).
2. Dopisz `fastlane/metadata/android/<język>/changelogs/<versionCode>.txt` (do 500 znaków).
3. Tag `vX.Y.Z` buduje i publikuje APK na GitHubie (wersja `github`).
4. Ręcznie uruchom workflow **Bundle Play**, pobierz AAB z artefaktów i wgraj w Play Console
   (najpierw do testów wewnętrznych).

## 2. Zanim cokolwiek wgrasz (robisz Ty)

1. **Konto Play Console.** Opłata jednorazowa i weryfikacja tożsamości. Nowe konta osobiste mają zwykle
   wymóg zamkniętego testu z grupą testerów przez 14 dni, zanim da się opublikować w produkcji. Sprawdź
   aktualne zasady w konsoli. Nazwa dewelopera widoczna w sklepie, np. NullPointer Studio.
2. **Klucz uploadu** (osobny od klucza Szpili; patrz niżej).
3. **Scal [PR #3](https://github.com/pi0trdotsys/Hydration-Buddy/pull/3).** Polityka prywatności musi być
   pod publicznym adresem, a ten link prowadzi do `main`.
4. **Adres e-mail do kontaktu** w sklepie i strona dewelopera (opcjonalnie). Używany publicznie, więc
   wybierz adres, który chcesz ujawnić.

### Klucz uploadu i sekrety

JDK ma `keytool`; możesz też wygenerować klucz w Android Studio (Build → Generate Signed Bundle).

```powershell
keytool -genkeypair -v -keystore upload.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
```

Plik `upload.jks` i hasła **zrób kopię w bezpiecznym miejscu** (menedżer haseł). Nie wgrywaj ich do repo
(`*.jks` jest w `.gitignore`). Sekrety do GitHuba wgrywasz poleceniami (zostaniesz zapytany o wartość;
dla pierwszego zakoduj plik w base64):

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("upload.jks")) | gh secret set UPLOAD_KEYSTORE_BASE64 --repo pi0trdotsys/Hydration-Buddy
```

```powershell
gh secret set UPLOAD_KEYSTORE_PASSWORD --repo pi0trdotsys/Hydration-Buddy
```

```powershell
gh secret set UPLOAD_KEY_ALIAS --repo pi0trdotsys/Hydration-Buddy
```

```powershell
gh secret set UPLOAD_KEY_PASSWORD --repo pi0trdotsys/Hydration-Buddy
```

Przy pierwszym uploadzie włącz **Play App Signing** (domyślne). Google podpisuje wtedy aplikację własnym
kluczem, a Ty wgrywasz tylko pliki podpisane kluczem uploadu.

## 3. Wpis w sklepie

* **Nazwa:** `Kropi: woda z planem` / `Kropi: Water, with a plan` (limit 30 znaków).
* **Krótki opis, pełny opis:** gotowe w `fastlane/metadata/android/<język>/`.
* **Kategoria:** Zdrowie i fitness (Health & Fitness). Tagi: wybierz z listy konsoli (np. śledzenie
  aktywności, przypomnienia).
* **Grafiki:** ikona 512×512 (PNG, 32-bit), feature graphic 1024×500 (bez alfy), 3 zrzuty ekranu telefonu
  (PL). Minimum Play to 2 zrzuty. Zrzutów po angielsku nie ma; wpis w en-US użyje wtedy polskich. Zrób
  angielskie z telefonu, gdy ustawisz język angielski w aplikacji. Zrzuty z `docs/screenshots/` mają
  600×1040 px (spełniają minimum 320 px), ale Play lepiej wygląda z natywnymi, np. 1080×2400.
* **Opcjonalnie:** zrzuty dla tabletów 7" i 10" (potrzebne do pełnego wyglądu na tabletach), film promocyjny.
* **Dane kontaktowe:** e-mail (wymagany), strona i telefon opcjonalne.
* **Polityka prywatności (URL):**
  `https://github.com/pi0trdotsys/Hydration-Buddy/blob/main/docs/PRIVACY.md`
  (strona musi być dostępna publicznie bez logowania; ewentualnie włącz GitHub Pages i wskaż tamtejszy adres).

## 4. Formularze „Treść aplikacji" (App content): proponowane odpowiedzi

Odpowiedzi wynikają z kodu wariantu `play` w tej gałęzi. **Wypełniasz je i odpowiadasz za nie Ty:** przejrzyj
każdą, szczególnie kwestionariusz ocen.

| Formularz | Odpowiedź |
| --- | --- |
| Reklamy | Nie zawiera reklam |
| Dostęp do aplikacji | Cała funkcjonalność dostępna bez logowania, bez kont |
| Grupa docelowa | 18+ (alkohol w dzienniku napojów i zaczepny ton). Nie jest przeznaczona dla dzieci |
| Aplikacje informacyjne, rządowe, finansowe, COVID | Nie dotyczy |
| Bezpieczeństwo danych | patrz niżej |
| Aplikacje zdrowotne | patrz niżej |
| Uprawnienia wrażliwe | patrz „Uzasadnienia uprawnień" |

### Bezpieczeństwo danych (Data safety)

* **Czy aplikacja zbiera lub udostępnia wymagane typy danych?** Nie. Wszystko (wpisy, ustawienia, dane z
  Health Connect, kalendarza i nazwa sieci Wi-Fi) zostaje na urządzeniu, a wariant `play` nie ma uprawnienia
  `INTERNET`. "Zbieranie" w rozumieniu Play oznacza wysłanie danych poza urządzenie.
* Brak szyfrowania w tranzycie i prośby o usunięcie danych (brak kont i serwera): odpowiedzi nie dotyczą.
* Automatyczny backup Androida (`allowBackup="true"`) jest mechanizmem systemu; formularz Play go nie obejmuje,
  ale politykę prywatności o nim informuje.

### Ocena treści (IARC)

* Kategoria: **narzędzie / inne** (Utility).
* Przemoc, treści seksualne, hazard, narkotyki: nie.
* Wulgaryzmy: **nie**: w wariancie `play` poziom „ostro" jest filtrowany (`CLEAN_CONTENT`).
* Humor/docinki: tryb „zaczepny" docina i żartuje z użytkownika (np. „nerki złożyły wniosek o urlop"),
  ale jest opcjonalny i można go wyłączyć. Odpowiedz zgodnie z pytaniem w formularzu o „crude humor".
* Alkohol: aplikacja pozwala zapisać alkohol jako rodzaj napoju (nie liczy się do nawodnienia) i pokazuje
  ostrzeżenie. Nie promuje spożycia. Jeśli kwestionariusz pyta o odniesienia do alkoholu, odpowiedz „tak,
  jako wpis w dzienniku".

### Aplikacje zdrowotne i Health Connect

* Typ: aplikacja do **śledzenia nawodnienia** (wellness), **nie wyrób medyczny**: nie diagnozuje, nie leczy,
  nie zastępuje lekarza. W opisie jest odpowiednia uwaga.
* Health Connect: aplikacja ma ekran uzasadnienia uprawnień (`HealthRationaleActivity`, także alias na Androida 14+).
  Dane z Health Connect nie opuszczają telefonu i służą wyłącznie do obliczenia dziennego celu.

| Uprawnienie Health Connect | Po co (do wpisania w deklaracji) |
| --- | --- |
| `WRITE_HYDRATION` | zapis wypitych napojów jako nawodnienia |
| `READ_WEIGHT` | obliczenie dziennego celu (ok. 28 ml na kg) |
| `READ_STEPS` | dodatek do celu za ruch ponad zwykłą dobę |
| `READ_EXERCISE` | dodatek za trening i przypomnienie po treningu |
| `READ_ACTIVE_CALORIES_BURNED` | dodatek za ruch ponad zwykłą dobę (kalorie) |

Każde z tych uprawnień jest używane przez kod (`HealthConnect.kt`). Jeśli nie chcesz uzasadniać któregoś,
usuń je z manifestu razem z funkcją, która z niego korzysta. Im mniej uprawnień, tym łatwiejsza weryfikacja.

### Uzasadnienia uprawnień

| Uprawnienie | Uzasadnienie |
| --- | --- |
| `POST_NOTIFICATIONS`, `VIBRATE` | przypomnienia o piciu i podsumowania |
| `READ_CALENDAR` (opcjonalne) | wyciszenie przypomnień na czas spotkania, odczyt tylko lokalny |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` (opcjonalne) | Android wymaga ich do odczytu nazwy sieci Wi-Fi ("po powrocie do domu"); położenie nie jest zapisywane |
| `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | wykrycie połączenia z domową siecią |
| `NFC` | zapis i odczyt tagów dolewających wodę |

`ACCESS_BACKGROUND_LOCATION` **nie** jest w manifeście, więc deklaracja lokalizacji w tle nie jest potrzebna.
Gdybyś go kiedyś dodał, Play wymaga osobnej deklaracji i filmu. Lokalizacja to najczęstszy powód pytań
recenzentów. Aplikacja już wyjaśnia powód na karcie „Po powrocie do domu" (tekst „Android wymaga do tego
zgody na lokalizację (tylko do poznania nazwy sieci)") przed prośbą o zgodę. Wspomnij o tym w
uzasadnieniu; gdyby recenzent miał zastrzeżenia, możesz wyciąć tę funkcję z wariantu `play`.

## 5. Co przetestować przed wysłaniem do testerów

1. Zbuduj i zainstaluj wariant `play` (`./gradlew installPlayDebug` albo AAB przez `bundletool`) na telefonie.
2. W Ustawieniach: jest karta „Prywatność" z działającym linkiem, **nie ma** karty aktualizacji.
3. Aplikacja nie łączy się z siecią (brak `INTERNET`): sprawdź, że nic nie wymaga internetu.
4. Health Connect na Androidzie 14+ i starszym: prośba o zgody, ekran uzasadnienia, zapis i odczyt.
5. Powiadomienia, widgety, kafelek, skróty, NFC, kopia i przywracanie.
6. Tryb „ostro" po polsku i angielsku: bez przekleństw.
7. Po wgraniu do testów wewnętrznych przejrzyj **raport pre-launch** w Play Console.

## 6. Znane ograniczenia wariantu `play`

* Integracja ze Szpilą nie działa (uprawnienie podpisu wymaga wspólnego klucza, a Play podpisuje własnym).
* Integracja z Homebrew Weather działa tylko, jeśli ta aplikacja udostępnia dane dostawcą dostępnym dla Kropi
  z innym podpisem (sprawdź w jej kodzie); w przeciwnym razie Kropi zostaje przy ręcznym wyborze temperatury.
* Opis w sklepie obiecuje 100% offline: dotyczy tylko wariantu `play`.
