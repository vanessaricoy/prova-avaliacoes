#!/usr/bin/env bash
set -euo pipefail
cd /opt/prova-avaliacoes
[[ ${SSH_ORIGINAL_COMMAND:-} =~ ^deploy\ ([a-f0-9]{40})$ ]] || exit 1
sha=${BASH_REMATCH[1]}
exec 9>deploy.lock
flock -w 60 9
novo=$(mktemp .app-XXXXXX)
trap 'rm -f "$novo"' EXIT

# Recebe o JAR gerado no CI.
head -c 104857601 > "$novo"
tamanho=$(stat -c %s "$novo")
[[ "$tamanho" -gt 0 && "$tamanho" -le 104857600 ]]
chmod 644 "$novo"

sudo -n docker compose up -d --wait db
rm -f app.anterior.jar
if [[ -f app.jar ]]; then
    ln app.jar app.anterior.jar
fi
mv "$novo" app.jar

if sudo -n docker compose up -d --no-deps --force-recreate api; then
    for tentativa in $(seq 1 45); do
        if curl -fsS --max-time 3 http://127.0.0.1:8084/actuator/health > /dev/null; then
            printf '%s\n' "$sha" > current-sha
            exit 0
        fi
        sleep 2
    done
fi

# Volta pro JAR anterior se a API falhar.
sudo -n docker compose logs --tail=60 api >&2
if [[ -f app.anterior.jar ]]; then
    mv app.anterior.jar app.jar
    sudo -n docker compose up -d --no-deps --force-recreate api
fi
exit 1
