#!/usr/bin/env bash
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$root/neoforge-1.21.1"

if command -v sha256sum >/dev/null; then
    digest=(sha256sum)
else
    digest=(shasum -a 256)
fi

# These are compile-only dependencies. Keep downloaded files out of the published JAR.
mkdir -p libs
fetch_dependency() {
    local url="$1" expected="$2" file="libs/${1##*/}"
    if [[ ! -f "$file" ]]; then
        local temp
        temp="$(mktemp "$file.XXXXXX")"
        if ! curl --fail --silent --show-error --location --retry 3 --retry-all-errors --connect-timeout 20 "$url" -o "$temp" ||
           ! printf '%s  %s\n' "$expected" "$temp" | "${digest[@]}" -c -; then
            rm -- "$temp"
            return 1
        fi
        mv "$temp" "$file"
    else
        printf '%s  %s\n' "$expected" "$file" | "${digest[@]}" -c -
    fi
}

fetch_dependency https://cdn.modrinth.com/data/7tG215v7/versions/iFPVZs0V/gtceu-1.21.1-7.0.2.jar \
    c09a550523e931342a575193cbaad2e4b643e5de2cefe280cd1de540022c6388
fetch_dependency https://cdn.modrinth.com/data/B1CBVXHX/versions/yaNxRSmL/ldlib-neoforge-1.21.1-1.0.35.a.jar \
    6e95c29c650884b248038f45f086c6f6bd54fcc2a4ae9cf1034a4080ebaea052
fetch_dependency https://cdn.modrinth.com/data/XxWD5pD3/versions/7Ac6mXbf/appliedenergistics2-19.2.20.jar \
    219cbf2b3e677567d843ddeea568eda75db35dea545b04b7b904c8587c264077

./gradlew check remapJar "$@"
version="$(sed -n 's/^mod_version=//p' gradle.properties)"
jar="gtl-ae2-ui-$version-1.21.1-neoforge.jar"
mkdir -p "$root/dist"
cp "build/libs/$jar" "$root/dist/"
cd "$root/dist"
"${digest[@]}" "$jar" > SHA256SUMS.txt
cat SHA256SUMS.txt
