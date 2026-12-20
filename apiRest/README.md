# apiRest: back del portfolio

API REST en Spring Boot 2.7 + MySQL + JWT.

**Endpoints y nombres de campos:** ver [API.md](API.md), el contrato entre el back y los fronts.

## Configuración: variables de entorno

Las credenciales **no están en el repo**. La aplicación las lee de variables de entorno:

| Variable | Obligatoria | Para qué es | Valor por defecto |
|---|---|---|---|
| `JWT_SECRET` | Sí | Clave que firma los tokens de login. Mínimo 32 caracteres. | — |
| `DB_PASSWORD` | Sí | Contraseña del usuario de MySQL. | — |
| `DB_USERNAME` | No | Usuario de MySQL. | `root` |
| `DB_URL` | No | URL de la base. | `jdbc:mysql://localhost:3306/portfolio_db_1?createDatabaseIfNotExist=true` |

Si falta `JWT_SECRET` o es muy corta, la aplicación no arranca y lo dice en el error.

### Opción 1: archivo `.env` (lo más cómodo en local)

1. Copiá el ejemplo, desde la carpeta `apiRest/`:
   ```bash
   cp .env.example .env
   ```
2. Generá una clave para los JWT y pegala en `JWT_SECRET`:
   ```bash
   openssl rand -base64 48
   ```
3. Completá `DB_PASSWORD` con la contraseña de tu MySQL.
4. Arrancá como siempre:
   ```bash
   ./mvnw spring-boot:run
   ```

Spring lee el `.env` porque `application.properties` lo importa (`spring.config.import`). Solo lo encuentra si arrancás **desde la carpeta `apiRest/`**. El `.env` está en el `.gitignore`, así que no se sube.

### Opción 2: variables en la terminal

```bash
export JWT_SECRET="$(openssl rand -base64 48)"
export DB_PASSWORD="tu-contraseña"
./mvnw spring-boot:run
```

Ojo: si generás la clave en cada arranque, los tokens que ya existían dejan de servir y hay que volver a loguearse.

### Opción 3: en el IDE o en el hosting

- **IntelliJ / NetBeans / VS Code:** en la configuración de ejecución, agregá las variables en "Environment variables".
- **Hosting (Render, Railway, etc.):** cargalas en la sección de variables de entorno del servicio. Nunca en el código.
