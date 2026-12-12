# Wydawanie Kropi

Dwa przepływy w `.github/workflows`:

- **CI** (`ci.yml`) — przy każdym pushu do `main` i w każdym PR: testy jednostkowe (razem z testami
  interfejsu na Robolectric), lint i build debug. Po wejściu do `main` odpala się też job z testami na
  emulatorze (API 34) — baza, kopie zapasowe, cofanie, akcje widgetu.
- **Wydanie** (`release.yml`) — po wypchnięciu tagu `vX.Y.Z` buduje podpisany APK i dołącza go do
  wydania (tworzy je, jeśli jeszcze nie istnieje). Można też odpalić ręcznie z podanym tagiem.

## Jednorazowa konfiguracja sekretów

Kropi **musi** być podpisane tym samym kluczem co Szpila — inaczej Szpila nie dostanie danych
(uprawnienie na poziomie podpisu). Workflow wydania odmówi publikacji, jeśli odcisk klucza się
nie zgadza.

Najprościej: raz uruchom skrypt, który wgra wszystkie cztery sekrety z lokalnych plików (nic nie wypisuje):

```bash
./scripts/set-release-secrets.sh
```

Ręcznie: *Settings → Secrets and variables → Actions → New repository secret*:

| Sekret | Wartość |
| --- | --- |
| `KEYSTORE_BASE64` | plik `.jks` zakodowany w base64: `base64 -i szpila.jks \| pbcopy` |
| `KEYSTORE_PASSWORD` | hasło do keystore (`storePassword` z `android/keystore.properties`) |
| `KEY_ALIAS` | alias klucza (`keyAlias`) |
| `KEY_PASSWORD` | hasło klucza (`keyPassword`) |

Opcjonalnie zmienna (nie sekret) `EXPECTED_CERT_SHA256` z odciskiem SHA-256 certyfikatu; domyślnie jest
wpisany odcisk klucza Szpili (`94148ac3…`).

Klucz nigdy nie trafia do repozytorium — lokalnie leży w `android/keystore.properties` (poza gitem).

## Weryfikacja wydania

Każde wydanie zbudowane przez `release.yml` ma poświadczenie pochodzenia buildu (kto, z którego commita i
workflow zbudował APK) oraz obok APK plik SBOM w formacie CycloneDX (`kropi-hydration-vX.Y.Z.sbom.cdx.json`,
zależności z plików lock, bez zależności Gradle). Pobierz APK i sprawdź:

```bash
gh attestation verify kropi-hydration-vX.Y.Z.apk --repo pi0trdotsys/Hydration-Buddy
```

Podpisywanie się nie zmieniło. Pierwszy krok `release.yml` (i `play-bundle.yml`) sprawdza, czy wszystkie
cztery sekrety danego przepływu są ustawione, i wymienia brakujące, zamiast zawieść dopiero przy podpisie.
`release.yml` uruchomiony ręcznie wymaga tagu i **publikuje** wydanie (nie ma próby bez publikacji), więc
nie służy do suchego testu; brakujące sekrety wyjdą od razu w pierwszym kroku.

## Wydania automatyczne (release-please)

Wersje, `CHANGELOG.md` i tagi powstają z commitów w konwencji [Conventional Commits](https://www.conventionalcommits.org/):
`feat:` podbija wersję minor, `fix:` i `perf:` patch, `feat!:` lub stopka `BREAKING CHANGE:` major;
`docs:`, `ci:`, `chore:`, `test:` same nie wydają nic. Przy squash-merge liczy się **tytuł PR**, więc
workflow `PR title` pilnuje, żeby miał taki format.

Po wejściu zmian do `main` workflow `release-please.yml` otwiera (i aktualizuje) PR „chore(main): release X.Y.Z"
z podbitym `versionName` w `android/app/build.gradle.kts` i `CHANGELOG.md`; dokłada też jeden commit
podnoszący `versionCode` o 1. Zmerge'owanie tego PR zakłada tag `vX.Y.Z` i wydanie, a potem woła `release.yml`
(ten sam podpisany build co przy ręcznym tagu). Wymaga ustawienia *Settings → Actions → General →
Allow GitHub Actions to create and approve pull requests*. Ręczny tag (poniżej) nadal działa.

## Wydanie krok po kroku (ręcznie)

1. Podbij `versionCode` i `versionName` w `android/app/build.gradle.kts`, zrób commit i wypchnij `main`.
2. `git tag v1.10.1 && git push origin v1.10.1`
3. Poczekaj na zielony bieg „Wydanie" — APK pojawi się w wydaniu jako `kropi-hydration-v1.10.1.apk`.
   Opis wydania można potem dopisać ręcznie albo wskazać własny przy `gh release create`.

## Wariant `play` (Google Play)

Pełny przewodnik publikacji (konto, klucz uploadu, wpis w sklepie, odpowiedzi do formularzy):
[`PLAY-STORE.md`](PLAY-STORE.md).

Aplikacja ma dwa warianty (`flavor`): `github` (APK z wydań, opisany wyżej) i `play`. Wariant `play`
nie ma `INTERNET`, instalatora APK ani integracji ze Szpilą (Google Play zabrania samoaktualizacji i
podpisuje aplikację własnym kluczem), a w Ustawieniach zamiast karty aktualizacji ma tylko link do
[polityki prywatności](PRIVACY.md). CI sprawdza te uprawnienia w scalonych manifestach obu wariantów.

Bundle (AAB) buduje ręczny workflow **Bundle Play** (`play-bundle.yml`, „Run workflow"). Wymaga
sekretów z kluczem **uploadu** (to nie jest klucz Szpili — ten zostaje tylko dla wariantu `github`):

| Sekret | Wartość |
| --- | --- |
| `UPLOAD_KEYSTORE_BASE64` | plik `.jks` klucza uploadu w base64 |
| `UPLOAD_KEYSTORE_PASSWORD` | hasło keystore |
| `UPLOAD_KEY_ALIAS` | alias klucza |
| `UPLOAD_KEY_PASSWORD` | hasło klucza |

Lokalnie: `android/upload.properties` (poza gitem; te same cztery pola co `keystore.properties`) i
`./gradlew bundlePlayRelease`. Bez niego bundle podpisuje się kluczem debug — Play go nie przyjmie.
Przy pierwszym wgraniu włącz Play App Signing. Pamiętaj o rosnącym `versionCode` w każdym uploadzie.

## R8 i zmniejszony APK

Wydanie jest minifikowane (R8) i ma zmniejszone zasoby — APK ma ok. 2 MB zamiast ok. 8 MB. Reguły są w
`android/app/proguard-rules.pro`: akcje widgetu Glance i zadania WorkManagera są tworzone przez nazwę
klasy, więc ich konstruktory muszą zostać. Po zmianie zależności albo dodaniu nowego zadania/akcji
**zainstaluj build release na urządzeniu i dotknij widgetu** — błąd refleksji widać dopiero tam.
`mapping.txt` (do odczytu śladów stosu) CI dokłada jako artefakt biegu wydania.

## Lokalnie

```bash
cd android
./gradlew testGithubDebugUnitTest testPlayDebugUnitTest lintGithubDebug lintPlayDebug assembleGithubDebug assemblePlayDebug bundlePlayRelease   # to samo co CI
./gradlew connectedGithubDebugAndroidTest connectedPlayDebugAndroidTest   # testy na urządzeniu/emulatorze
```
