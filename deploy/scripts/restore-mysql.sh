#!/usr/bin/env bash
# Restores a backup produced by backup-mysql.sh.  Usage: ./restore-mysql.sh /var/backups/smartschool/file.sql.gz
set -euo pipefail
FILE="${1:?Usage: restore-mysql.sh <backup.sql.gz>}"
APP_DIR="${APP_DIR:-/opt/smartschool}"
set -a; . "$APP_DIR/.env"; set +a
cd "$APP_DIR"
read -r -p "This overwrites database ${DB_NAME:-school_management}. Type YES to continue: " answer
[ "$answer" = "YES" ] || { echo "Aborted"; exit 1; }
gunzip -c "$FILE" | docker compose exec -T -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" db mysql -u root "${DB_NAME:-school_management}"
echo "Restore complete."
