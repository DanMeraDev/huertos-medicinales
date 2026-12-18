# Despliegue en AWS

Demo pública de Hampi Muyu, desplegada el 16 de diciembre de 2026 por Daniel Mera.

**Dirección:** <https://hampi-muyu.98-89-184-58.sslip.io>

Es un extra del proyecto. La evaluación se hace en Docker local, con la [guía de ejecución para evaluadores](guia-ejecucion-evaluadores.md).

## 1. Qué se desplegó

| Elemento | Valor |
|---|---|
| Código | Rama `develop`, commit `22a7fb0` |
| Servicio | AWS Lightsail, región `us-east-1` (Virginia) |
| Servidor | Plan `small_3_0`: 2 GB de RAM, 2 CPU virtuales, disco de 60 GB, Ubuntu 24.04 |
| Costo | 12 USD al mes, con IP fija y 3 TB de tráfico incluidos |
| Infraestructura | Stack `huertos-demo` de CloudFormation |
| HTTPS | Caddy, con certificado gratuito que se renueva solo |
| Dominio | Subdominio gratuito de sslip.io, que apunta a la IP incluida en el nombre |

```
Navegador ──HTTPS 443──> Caddy ──> web (Nginx + React) ──/api/──> api (Spring Boot) ──> db (MariaDB)
                                                                        │                    │
                                                                    fotos-data            db-data
```

Los cuatro servicios corren en la misma máquina. Desde internet solo se llega a Caddy.

### Por qué Lightsail

El sistema ya funciona con Docker Compose y guarda datos en disco: la base y las fotografías. Una sola máquina permite usar el mismo `docker-compose.yml` sin cambiar el código. En Vercel el disco es de solo lectura, así que habría que mover las fotos y la base a otros servicios.

## 2. Datos y accesos

La demo usa el perfil `dev`, que carga las comunidades y las cuentas de ejemplo de la guía de evaluadores.

- **Técnico SIS:** su contraseña se cambió antes de abrir el sitio. La entrega Daniel Mera a quien la necesite.
- **Demás cuentas:** conservan la contraseña de la guía. Cualquiera puede entrar y modificar datos, por lo que **no se deben registrar datos personales reales**.
- **Correo:** no hay servidor SMTP. Las solicitudes de comunidad se resuelven, pero no se envía el correo con las credenciales.

## 3. Seguridad

| Medida | Detalle |
|---|---|
| Puertos | Abiertos a internet: 80 (redirige a HTTPS) y 443. SSH (22) solo acepta la IP de administración. MariaDB (3306) y API (8080) están cerrados. |
| Claves | Las de la base y `JWT_SECRET` se generaron al azar en el servidor, en `/opt/huertos/.env`. No están en el repositorio. |
| Información interna | Swagger, el SQL en los registros y el detalle de salud están desactivados. |
| Buscadores | La cabecera `X-Robots-Tag: noindex, nofollow` pide que no indexen la demo. |

## 4. Pasos del despliegue

### 4.1 Crear el servidor

La plantilla `servidor.yml` crea la máquina, la IP fija y las reglas de puertos. También instala Docker y agrega 2 GB de memoria de intercambio para la compilación.

```yaml
AWSTemplateFormatVersion: '2010-09-09'
Description: Demo de Hampi Muyu en Lightsail con Docker Compose

Parameters:
  ClavePublicaSsh:
    Type: String
  IpAdministracion:
    Type: String
    Description: Rango CIDR que puede entrar por SSH

Resources:
  Servidor:
    Type: AWS::Lightsail::Instance
    Properties:
      InstanceName: huertos-demo
      AvailabilityZone: us-east-1a
      BlueprintId: ubuntu_24_04
      BundleId: small_3_0
      Tags:
        - Key: proyecto
          Value: huertos-medicinales
      Networking:
        Ports:
          - {FromPort: 22, ToPort: 22, Protocol: tcp, Cidrs: [!Ref IpAdministracion]}
          - {FromPort: 80, ToPort: 80, Protocol: tcp, Cidrs: [0.0.0.0/0]}
          - {FromPort: 443, ToPort: 443, Protocol: tcp, Cidrs: [0.0.0.0/0]}
      UserData: !Sub |
        #!/bin/bash
        set -eux
        echo '${ClavePublicaSsh}' >> /home/ubuntu/.ssh/authorized_keys
        timedatectl set-timezone America/Guayaquil
        fallocate -l 2G /swapfile
        chmod 600 /swapfile
        mkswap /swapfile
        swapon /swapfile
        echo '/swapfile none swap sw 0 0' >> /etc/fstab
        mkdir -p /etc/docker
        echo '{"log-driver":"json-file","log-opts":{"max-size":"10m","max-file":"3"}}' > /etc/docker/daemon.json
        apt-get update
        apt-get install -y ca-certificates curl git
        curl -fsSL https://download.docker.com/linux/ubuntu/gpg -o /etc/apt/keyrings/docker.asc
        echo "deb [arch=amd64 signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/ubuntu noble stable" > /etc/apt/sources.list.d/docker.list
        apt-get update
        apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
        usermod -aG docker ubuntu
        touch /var/lib/servidor-listo

  IpFija:
    Type: AWS::Lightsail::StaticIp
    Properties:
      StaticIpName: huertos-demo-ip
      AttachedTo: !Ref Servidor

Outputs:
  Ip:
    Value: !GetAtt IpFija.IpAddress
```

```bash
ssh-keygen -t ed25519 -N '' -C huertos-demo -f ~/.ssh/huertos-demo

aws cloudformation deploy --region us-east-1 --stack-name huertos-demo \
  --template-file servidor.yml \
  --parameter-overrides \
    "ClavePublicaSsh=$(cut -d' ' -f1,2 ~/.ssh/huertos-demo.pub)" \
    "IpAdministracion=$(curl -s https://checkip.amazonaws.com)/32"
```

### 4.2 Copiar la configuración

Estos archivos van en `/opt/huertos-config` del servidor.

`docker-compose.aws.yml` complementa el `docker-compose.yml` del repositorio: cierra puertos, agrega Caddy y reinicia los servicios si la máquina se apaga.

```yaml
services:
  db:
    restart: unless-stopped
    ports: !reset []

  api:
    restart: unless-stopped
    ports: !override
      - "127.0.0.1:8080:8080"
    environment:
      JAVA_TOOL_OPTIONS: -Xmx700m
      SPRING_JPA_SHOW_SQL: "false"
      LOGGING_LEVEL_COM_HUERTOS: INFO
      MANAGEMENT_ENDPOINT_HEALTH_SHOW_DETAILS: never
      SPRINGDOC_API_DOCS_ENABLED: "false"
      SPRINGDOC_SWAGGER_UI_ENABLED: "false"

  web:
    restart: unless-stopped
    ports: !override
      - "127.0.0.1:5173:80"

  caddy:
    image: caddy:2-alpine
    restart: unless-stopped
    environment:
      DOMINIO: ${DOMINIO}
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - /opt/huertos-config/Caddyfile:/etc/caddy/Caddyfile:ro
      - caddy-data:/data
    depends_on:
      - web

volumes:
  caddy-data:
    external: true
    name: huertos-caddy
```

`Caddyfile`:

```
{$DOMINIO} {
	encode gzip
	header Strict-Transport-Security "max-age=86400"
	header X-Robots-Tag "noindex, nofollow"
	reverse_proxy web:80
}
```

`crear-env.sh` genera las claves dentro del servidor:

```bash
#!/bin/bash
set -euo pipefail
umask 077
cd /opt/huertos
[ -f .env ] && { echo ".env ya existe"; exit 0; }
cat > .env <<V
COMPOSE_PROJECT_NAME=huertos
COMPOSE_FILE=docker-compose.yml:/opt/huertos-config/docker-compose.aws.yml
DOMINIO=$1
SPRING_PROFILES_ACTIVE=dev
DB_PASSWORD=$(openssl rand -hex 24)
DB_ROOT_PASSWORD=$(openssl rand -hex 24)
JWT_SECRET=$(openssl rand -hex 48)
CORS_ORIGINS=https://$1
FRONTEND_URL=https://$1
V
echo "Sis$(openssl rand -hex 8)A1" > /opt/huertos-config/clave-tecnico-sis.txt
```

`iniciar.sh` levanta la aplicación, cambia la contraseña del Técnico SIS y solo después abre el sitio con Caddy:

```bash
#!/bin/bash
set -euo pipefail
umask 077
cd /opt/huertos
CORREO=tecnico.sis@huertos.gob.ec
API=http://127.0.0.1:8080/api
NUEVA=$(cat /opt/huertos-config/clave-tecnico-sis.txt)

entrar() {
  curl -s -o /tmp/login.json -w '%{http_code}' -H 'Content-Type: application/json' \
    -d "{\"correo\":\"$CORREO\",\"password\":\"$1\"}" "$API/publico/auth/login"
}

docker volume create huertos-caddy > /dev/null
docker compose up -d --wait db api web
if [ "$(entrar "$NUEVA")" != 200 ]; then
  [ "$(entrar 'Pruebas123!')" = 200 ]
  TOKEN=$(python3 -c 'import json; print(json.load(open("/tmp/login.json"))["token"])')
  curl -fsS -X PUT -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
    -d "{\"passwordActual\":\"Pruebas123!\",\"nuevaPassword\":\"$NUEVA\",\"confirmarPassword\":\"$NUEVA\"}" "$API/usuarios/cambiar-clave"
  echo "Clave del Técnico SIS cambiada"
fi
rm -f /tmp/login.json
docker compose up -d caddy
docker compose ps --format '{{.Service}} {{.Status}}'
```

### 4.3 Publicar

```bash
git clone --branch develop https://github.com/DanMeraDev/huertos-medicinales.git /opt/huertos
/opt/huertos-config/crear-env.sh hampi-muyu.98-89-184-58.sslip.io
cd /opt/huertos
docker compose build api
docker compose build web
/opt/huertos-config/iniciar.sh
```

El back y el front se compilan por separado para no agotar los 2 GB de memoria.

## 5. Comprobaciones

Hechas el 16 de diciembre de 2026 contra la dirección pública, con Chrome automatizado a 1280 y 360 px.

| Comprobación | Resultado |
|---|---|
| HTTPS | Certificado válido; `http://` redirige a `https://` |
| Puertos 3306, 5173 y 8080 desde internet | Cerrados |
| Visitante: inicio, comunidades, catálogo, ranking, referencias y foro | Cargan sin desborde ni imágenes rotas |
| Inicio de sesión de los 4 roles con cuenta | Correcto |
| Técnico SIS con la contraseña pública | Rechazado (401) |
| Actividad ancestral con foto y checklist, y su revisión por el Técnico MSP | Correcto; la foto se ve en la auditoría |
| Reinicio del servidor | El sitio volvió solo en 43 segundos, con la actividad y las 26 fotos |
| Restauración del respaldo en una base aparte | Las 27 tablas tienen la misma cantidad de registros |
| Memoria en uso | 1.1 GB de 1.9 GB |

No se comprobó en celulares reales, en Firefox, Safari o Edge, ni con carga de muchos usuarios sobre este servidor.

## 6. Problemas encontrados

| Problema | Solución |
|---|---|
| El cambio de contraseña del Técnico SIS respondió 400 y el sitio no se abrió | Faltaba el campo `confirmarPassword` en `iniciar.sh`; se agregó y se volvió a ejecutar |

## 7. Operación

Entrar al servidor:

```bash
ssh -i ~/.ssh/huertos-demo ubuntu@98.89.184.58
```

Si cambia la IP de administración, SSH deja de responder. Se corrige repitiendo el comando `aws cloudformation deploy` de la sección 4.1.

| Tarea | Comando en el servidor |
|---|---|
| Ver el estado | `cd /opt/huertos && docker compose ps` |
| Ver los registros | `cd /opt/huertos && docker compose logs --tail 100 api` |
| Ver la contraseña del Técnico SIS | `cat /opt/huertos-config/clave-tecnico-sis.txt` |
| Actualizar a una versión | `/opt/huertos-config/actualizar.sh v2.0` |
| Crear un respaldo | `/opt/huertos-config/respaldar.sh` |
| Volver a los datos de ejemplo | `/opt/huertos-config/restablecer.sh` |

`restablecer.sh` guarda un respaldo, borra los datos y carga de nuevo los de ejemplo. También recupera las cuentas si alguien les cambia la contraseña.

### Scripts

`actualizar.sh`:

```bash
#!/bin/bash
set -euo pipefail
cd /opt/huertos
/opt/huertos-config/respaldar.sh
git fetch --tags origin
git checkout --detach "${1:-origin/develop}"
docker compose build api
docker compose build web
/opt/huertos-config/iniciar.sh
```

`respaldar.sh` se ejecuta todos los días a las 03:00 y conserva 7 días:

```bash
#!/bin/bash
set -euo pipefail
umask 077
cd /opt/huertos
DESTINO=/opt/huertos-respaldos/$(date +%F-%H%M%S)
mkdir -p "$DESTINO"
docker compose exec -T db sh -c 'mariadb-dump --single-transaction -uroot -p"$MARIADB_ROOT_PASSWORD" "$MARIADB_DATABASE"' | gzip > "$DESTINO/base.sql.gz"
docker compose exec -T api tar -C /app/fotos -cz . > "$DESTINO/fotos.tar.gz"
gzip -t "$DESTINO/base.sql.gz" "$DESTINO/fotos.tar.gz"
find /opt/huertos-respaldos -mindepth 1 -maxdepth 1 -type d -mtime +7 -exec rm -r {} +
echo "Respaldo creado en $DESTINO"
```

```
0 3 * * * /opt/huertos-config/respaldar.sh >> /opt/huertos-respaldos/respaldo.log 2>&1
```

Los respaldos están en el mismo servidor: sirven ante un error de datos, pero se pierden si se elimina la máquina.

`restablecer.sh`:

```bash
#!/bin/bash
set -euo pipefail
cd /opt/huertos
/opt/huertos-config/respaldar.sh
docker compose down
docker volume rm huertos_db-data huertos_fotos-data
/opt/huertos-config/iniciar.sh
```

## 8. Cómo apagarlo

Apagar la máquina no detiene el cobro; hay que eliminarla. Este comando borra el servidor, la IP, los datos y los respaldos, sin posibilidad de recuperarlos:

```bash
aws cloudformation delete-stack --region us-east-1 --stack-name huertos-demo
```
