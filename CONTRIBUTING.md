# Współtworzenie

*In short: the PR title must be a Conventional Commit (`feat:`, `fix:`...) because it drives the version and changelog; run the Gradle checks from CI before opening a PR.*

## Tytuł PR = komunikat commita

PR-y wchodzą przez squash-merge, więc **tytuł PR staje się commitem** w `main`. Z niego [release-please](https://github.com/googleapis/release-please) buduje `CHANGELOG.md` i wybiera wersję. Workflow `PR title` odrzuci tytuł, który nie jest [Conventional Commit](https://www.conventionalcommits.org/):

`feat:`, `fix:`, `perf:`, `docs:`, `ci:`, `chore:`, `refactor:`, `test:` - np. `fix: widget nie odświeża się po restarcie`. Zmiana łamiąca zgodność: `feat!: ...` albo stopka `BREAKING CHANGE:`.

## Co wydaje nową wersję

| Typ | Skutek |
| --- | --- |
| `feat` | podbicie minor |
| `fix`, `perf` | podbicie patch |
| `feat!` / `BREAKING CHANGE:` | podbicie major |
| `docs`, `ci`, `chore`, `refactor`, `test` | bez wydania |

Po wejściu zmiany wydającej do `main` workflow `Release Please` otwiera (i aktualizuje) PR z wydaniem. Workflow dokłada do niego commit podnoszący `versionCode`. Merge tego PR zakłada tag i wydanie oraz odpala podpisany build. Nikt nie edytuje ręcznie `versionName`, `.release-please-manifest.json` ani `CHANGELOG.md`. Szczegóły: [`docs/RELEASING.md`](docs/RELEASING.md).

## Sprawdź lokalnie przed PR

To samo co [CI](.github/workflows/ci.yml):

```bash
cd android
./gradlew testGithubDebugUnitTest testPlayDebugUnitTest lintGithubDebug lintPlayDebug assembleGithubDebug assemblePlayDebug bundlePlayRelease --stacktrace
```

Testy na emulatorze (`./gradlew connectedGithubDebugAndroidTest connectedPlayDebugAndroidTest`) CI odpala dopiero po wejściu do `main`, ale warto je puścić przy zmianach w bazie, kopiach zapasowych i widgetach. Nigdy nie commituj keystore'ów ani `keystore.properties` / `upload.properties`.
