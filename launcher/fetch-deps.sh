#!/usr/bin/env bash
# Download the third-party jars the launcher links against (smbj + transitive
# deps) from Maven Central into ./libs. These are not committed to git.
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
LIBS="$HERE/libs"
mkdir -p "$LIBS"

BASE="https://repo1.maven.org/maven2"
JARS=(
    "com/hierynomus/smbj/0.13.0/smbj-0.13.0.jar"
    "com/hierynomus/asn-one/0.6.0/asn-one-0.6.0.jar"
    "org/bouncycastle/bcprov-jdk18on/1.75/bcprov-jdk18on-1.75.jar"
    "net/engio/mbassador/1.3.0/mbassador-1.3.0.jar"
    "org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar"
)

for path in "${JARS[@]}"; do
    name="$(basename "$path")"
    if [ -f "$LIBS/$name" ]; then
        echo "have   $name"
    else
        echo "fetch  $name"
        curl -fsSL "$BASE/$path" -o "$LIBS/$name"
    fi
done
echo "Dependencies in $LIBS:"
ls -1 "$LIBS"
