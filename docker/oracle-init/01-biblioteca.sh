#!/usr/bin/env bash
set -euo pipefail
sqlplus -s /nolog <<SQL
WHENEVER OSERROR EXIT FAILURE
WHENEVER SQLERROR EXIT SQL.SQLCODE
CONNECT BIBLIOTECA/"${APP_USER_PASSWORD}"@//localhost:1521/FREEPDB1
@/schema/01_oracle.sql
EXIT
SQL
