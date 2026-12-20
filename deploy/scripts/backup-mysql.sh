#!/usr/bin/env bash
# Daily MySQL backup for the Docker Compose stack, optionally copied to S3.
# Cron (as root):  30 1 * * * /opt/smartschool/deploy/scripts/backup-mysql.sh >> /var/log/smartschool-backup.log 2>&1
# Requires /opt/smartschool/.env (DB_NAME, MYSQL_ROOT_PASSWORD). Optional: S3_BUCKET=s3://my-bucket/smartschool
set -euo pipefail

APP_DIR="${APP_DIR:-/opt/smartschool}"
BACKUP_DIR="${BACKUP_DIR:-/var/backups/smartschool}"
RETENTION_DAYS="${RETENTION_DAYS:-14}"
# shellcheck disable=SC1091
set -a; . "$APP_DIR/.env"; set +a

STAMP=$(date +%Y%m%d-%H%M%S)
FILE="$BACKUP_DIR/${DB_NAME:-school_management}-$STAMP.sql.gz"
mkdir -p "$BACKUP_DIR"

cd "$APP_DIR"
# Password is passed through the environment of the container, not on the command line.
docker compose exec -T -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" db \
  mysqldump -u root --single-transaction --routines --triggers --no-tablespaces "${DB_NAME:-school_management}" \
  | gzip -9 > "$FILE"
chmod 600 "$FILE"
echo "$(date -Is) backup written: $FILE ($(du -h "$FILE" | cut -f1))"

if [ -n "${S3_BUCKET:-}" ]; then
  aws s3 cp "$FILE" "$S3_BUCKET/" --sse AES256
  echo "$(date -Is) uploaded to $S3_BUCKET"
fi

find "$BACKUP_DIR" -name '*.sql.gz' -mtime +"$RETENTION_DAYS" -delete
