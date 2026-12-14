#!/usr/bin/env bash
# Jednorazowo wgrywa do GitHuba cztery sekrety, których potrzebuje workflow „Wydanie" (podpisany APK z tagu).
# Czyta android/keystore.properties i plik .jks z dysku; nic nie wypisuje i nigdzie indziej nie wysyła.
# Uruchom z katalogu repozytorium:  ./scripts/set-release-secrets.sh
set -euo pipefail

cd "$(dirname "$0")/.."
PROPS="android/keystore.properties"
[ -f "$PROPS" ] || { echo "Brak $PROPS — to plik lokalny, poza gitem (patrz docs/RELEASING.md)." >&2; exit 1; }
command -v gh >/dev/null || { echo "Potrzebny jest GitHub CLI (gh) zalogowany do właściwego konta." >&2; exit 1; }

prop() { grep -E "^$1=" "$PROPS" | head -1 | cut -d= -f2-; }
STORE_FILE="$(prop storeFile)"
# storeFile może być ścieżką bezwzględną, z ~ albo względną względem katalogu android/ (tak jak czyta ją Gradle).
case "$STORE_FILE" in
  "~"*) JKS="${HOME}${STORE_FILE#\~}" ;;
  /*)   JKS="$STORE_FILE" ;;
  *)    JKS="android/$STORE_FILE" ;;
esac
[ -f "$JKS" ] || { echo "Nie znaleziono keystore: $JKS" >&2; exit 1; }

REPO="${KROPI_REPO:-pi0trdotsys/Hydration-Buddy}"
echo "Repozytorium: $REPO"
read -r -p "Wgrać cztery sekrety (KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD)? [t/N] " ok
[ "$ok" = "t" ] || [ "$ok" = "T" ] || { echo "Przerwano."; exit 0; }

base64 -i "$JKS" | tr -d '\n' | gh secret set KEYSTORE_BASE64 --repo "$REPO"
prop storePassword | tr -d '\n' | gh secret set KEYSTORE_PASSWORD --repo "$REPO"
prop keyAlias | tr -d '\n' | gh secret set KEY_ALIAS --repo "$REPO"
prop keyPassword | tr -d '\n' | gh secret set KEY_PASSWORD --repo "$REPO"

echo
echo "Gotowe. Sprawdź:  gh secret list --repo $REPO"
echo "Pierwszy test: wypchnij tag (np. git tag v1.15.1 && git push origin v1.15.1) i zobacz bieg „Wydanie”."
