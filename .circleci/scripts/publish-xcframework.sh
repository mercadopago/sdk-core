#!/usr/bin/env bash
set -euo pipefail

# Cria a release da tag em RELEASE_REPOSITORY com o zip do XCFramework e o SHA-256 do binaryTarget.
# A tag precisa existir no repositório da release: não criamos a tag aqui para não apontar para outro commit.
# Release já existente é erro, não sobrescrevemos (mesma regra do canal Maven).

: "${VERSION:?VERSION não definida (vem da tag)}"
: "${CIRCLE_TAG:?CIRCLE_TAG não definida}"
: "${RELEASE_REPOSITORY:?RELEASE_REPOSITORY não definida (variável do projeto)}"
: "${GH_TOKEN:?GH_TOKEN não definida (variável do projeto)}"

if [[ ! "$RELEASE_REPOSITORY" =~ ^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$ ]]; then
  echo "RELEASE_REPOSITORY inválida: use o formato owner/repo"
  exit 1
fi

DIST="core/build/distributions"
ZIP="${DIST}/MercadoPagoCore-${VERSION}.xcframework.zip"
CHECKSUM="${ZIP}.sha256"

for file in "$ZIP" "$CHECKSUM"; do
  if [[ ! -f "$file" ]]; then
    echo "Arquivo não encontrado: ${file}"
    exit 1
  fi
done

if ! command -v gh > /dev/null 2>&1; then
  brew install gh
fi

if gh release view "$CIRCLE_TAG" --repo "$RELEASE_REPOSITORY" > /dev/null 2>&1; then
  echo "A release ${CIRCLE_TAG} já existe em ${RELEASE_REPOSITORY}. Crie uma tag nova."
  exit 1
fi

gh release create "$CIRCLE_TAG" "$ZIP" "$CHECKSUM" \
  --repo "$RELEASE_REPOSITORY" \
  --verify-tag \
  --title "MercadoPagoCore ${VERSION}" \
  --notes "XCFramework MercadoPagoCore ${VERSION}. SHA-256: $(cat "$CHECKSUM")"

echo "Release publicada: ${CIRCLE_TAG}"
