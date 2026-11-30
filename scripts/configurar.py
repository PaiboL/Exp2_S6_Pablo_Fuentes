from pathlib import Path
import secrets
p=Path(__file__).resolve().parents[1]/'.env'
if p.exists():raise SystemExit('.env ya existe; se conserva sin cambios.')
password=lambda:'BibA9'+secrets.token_hex(12)
p.write_text('ORACLE_PASSWORD='+password()+'\nDB_PASSWORD='+password()+'\n')
p.chmod(0o600)
print('Configuración creada. Ejecuta docker compose up --build -d')
