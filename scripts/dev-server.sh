#!/usr/bin/env bash
# Local Paper test server with the freshly built SeedPlanter jar.
#
#   ./scripts/dev-server.sh --accept-eula        # first run
#   ./scripts/dev-server.sh                      # next runs
#   PAPER_VERSION=1.21.11 ./scripts/dev-server.sh
#
# Server files live in ./run (git-ignored). Delete run/world* for a fresh map.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
RUN="$ROOT/run"
API="https://fill.papermc.io/v3/projects/paper"
UA="SeedPlanter-dev-server"
MEMORY="${MEMORY:-2G}"

accept_eula=false
for arg in "$@"; do
  case "$arg" in
    --accept-eula) accept_eula=true ;;
    -h|--help) sed -n '2,9p' "$0"; exit 0 ;;
    *) echo "Unknown option: $arg" >&2; exit 1 ;;
  esac
done

mkdir -p "$RUN/plugins"
cd "$RUN"

# ── Paper ────────────────────────────────────────────────────────────
if [[ -z "${PAPER_VERSION:-}" ]]; then
  PAPER_VERSION=$(curl -fsS -H "User-Agent: $UA" "$API" \
    | python3 -c 'import sys,json; v=json.load(sys.stdin)["versions"]; print(v[next(iter(v))][0])')
fi

read -r BUILD URL SHA < <(curl -fsS -H "User-Agent: $UA" "$API/versions/$PAPER_VERSION/builds/latest" \
  | python3 -c 'import sys,json; d=json.load(sys.stdin); s=d["downloads"]["server:default"]; print(d["id"], s["url"], s["checksums"]["sha256"])')
JAVA_MIN=$(curl -fsS -H "User-Agent: $UA" "$API/versions/$PAPER_VERSION" \
  | python3 -c 'import sys,json; print(json.load(sys.stdin)["version"]["java"]["version"]["minimum"])')

PAPER_JAR="paper-$PAPER_VERSION-$BUILD.jar"
if [[ ! -f "$PAPER_JAR" ]]; then
  echo "▶ Downloading Paper $PAPER_VERSION build $BUILD"
  curl -fL# -H "User-Agent: $UA" -o "$PAPER_JAR.part" "$URL"
  echo "$SHA  $PAPER_JAR.part" | shasum -a 256 -c - >/dev/null
  mv "$PAPER_JAR.part" "$PAPER_JAR"
fi

# ── Java ─────────────────────────────────────────────────────────────
JAVA_VERSION=$(java -XshowSettings:properties -version 2>&1 | awk -F'= ' '/java.specification.version/ {print $2}')
if (( ${JAVA_VERSION%%.*} < JAVA_MIN )); then
  echo "✖ Paper $PAPER_VERSION needs Java $JAVA_MIN+, found Java $JAVA_VERSION" >&2
  exit 1
fi

# ── Plugin ───────────────────────────────────────────────────────────
echo "▶ Building SeedPlanter"
(cd "$ROOT" && mvn -B -q -ntp package)
rm -f plugins/SeedPlanter-*.jar
cp "$ROOT"/target/SeedPlanter-*.jar plugins/

# ── First-run config ─────────────────────────────────────────────────
if [[ ! -f server.properties ]]; then
  cat > server.properties <<'EOF'
motd=\u00A72SeedPlanter \u00A77test server
server-ip=127.0.0.1
level-type=minecraft\:flat
generator-settings={"layers"\:[{"block"\:"minecraft\:bedrock","height"\:1},{"block"\:"minecraft\:dirt","height"\:2},{"block"\:"minecraft\:grass_block","height"\:1}],"biome"\:"minecraft\:plains"}
generate-structures=false
gamemode=creative
difficulty=peaceful
spawn-protection=0
spawn-monsters=false
view-distance=10
EOF
fi

if $accept_eula; then
  echo "eula=true" > eula.txt
elif ! grep -qs 'eula=true' eula.txt; then
  echo "✖ Read the Minecraft EULA (https://aka.ms/MinecraftEULA), then run again with --accept-eula" >&2
  exit 1
fi

echo "▶ Starting Paper $PAPER_VERSION on localhost:25565 (type 'stop' to quit)"
exec java -Xms"$MEMORY" -Xmx"$MEMORY" -jar "$PAPER_JAR" --nogui
