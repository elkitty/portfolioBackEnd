# Contrato de la API del portfolio

*El plano: qué endpoints tiene el back, cómo se llama cada campo y qué devuelve.*
*Verificado contra el código de la rama `arreglos-2026` y probado endpoint por endpoint, el 20/12/2026.*

## Para qué sirve este documento

En 2022 el front y el back no se entendían: el back mandaba `school` y el front esperaba `schoolEd`. El back respondía bien (200), pero el front mostraba vacío y no avisaba nada.

Este documento es el acuerdo entre las dos partes. **Si un nombre o una ruta no está acá, no existe.** El front de Angular y el de Next.js se construyen contra esto; si algún día cambia el back, primero se cambia este documento.

---

## 1. Lo básico

| | |
|---|---|
| **URL base (local)** | `http://localhost:8080` |
| **Formato** | JSON. En POST y PUT hay que mandar la cabecera `Content-Type: application/json`. |
| **Leer (GET)** | Público. No pide token. |
| **Crear, editar, borrar (POST, PUT, DELETE)** | Piden token. |
| **Cómo se manda el token** | Cabecera `Authorization: Bearer <token>` |
| **Orígenes permitidos (CORS)** | `http://localhost:4200` (Angular) y `http://localhost:3000` (Next.js). Se cambian con la variable `CORS_ORIGINS`. Ver [sección 9](#9-cosas-a-tener-en-cuenta). |

### Los códigos de respuesta que vas a ver

| Código | Qué significa acá |
|---|---|
| `200 OK` | Salió bien (leer, editar, borrar). |
| `201 Created` | Se creó (todos los `POST` menos el de persona). |
| `400 Bad Request` | El JSON está mal: por ejemplo, `"porcentaje": "mucho"` en vez de un número. |
| `403 Forbidden` | Falta el token, está vencido o es inválido. **También** cuando el login falla. Este back nunca devuelve 401. |
| `404 Not Found` | Editar un id que no existe (y `GET /experience/{id}` con un id que no existe). |
| `500` | Borrar un id que no existe. |

---

## 2. Resumen de todos los endpoints

| Recurso | Método | Ruta | Token | Manda | Devuelve |
|---|---|---|---|---|---|
| Login | POST | `/login` | No | `{ email, password }` | Token en la cabecera `Authorization` |
| Persona | GET | `/persona` | No | — | `Persona[]` |
| Persona | GET | `/persona/{id}` | No | — | `Persona` |
| Persona | PUT | `/persona/{id}` | **Sí** | `PersonaInput` | Nada (200 vacío) |
| Persona | POST | `/persona` | **Sí** | `PersonaInput` | Nada (200 vacío) |
| Persona | DELETE | `/persona/{id}` | **Sí** | — | Nada |
| Skills | GET | `/skills` | No | — | `Skill[]` |
| Skills | POST | `/skills` | **Sí** | `SkillInput` | `Skill` (201) |
| Skills | PUT | `/skills/{id}` | **Sí** | `SkillInput` | `Skill` |
| Skills | DELETE | `/skills/{id}` | **Sí** | — | Nada |
| Educación | GET | `/education` | No | — | `Education[]` |
| Educación | POST | `/education` | **Sí** | `EducationInput` | `Education` (201) |
| Educación | PUT | `/education/{id}` | **Sí** | `EducationInput` | `Education` |
| Educación | DELETE | `/education/{id}` | **Sí** | — | Nada |
| Experiencia | GET | `/experience` | No | — | `Experience[]` |
| Experiencia | GET | `/experience/{id}` | No | — | `Experience` |
| Experiencia | POST | `/experience` | **Sí** | `ExperienceInput` | `Experience` (201) |
| Experiencia | PUT | `/experience/{id}` | **Sí** | `ExperienceInput` | `Experience` |
| Experiencia | DELETE | `/experience/{id}` | **Sí** | — | Nada |
| Proyectos | GET | `/projects` | No | — | `Project[]` |
| Proyectos | POST | `/projects` | **Sí** | `ProjectInput` | `Project` (201) |
| Proyectos | PUT | `/projects/{id}` | **Sí** | `ProjectInput` | `Project` |
| Proyectos | DELETE | `/projects/{id}` | **Sí** | — | Nada |

> **Todas las secciones usan las mismas rutas.** La acción la dice el método HTTP, no la URL: `GET /x` lista, `POST /x` crea, `PUT /x/{id}` edita y `DELETE /x/{id}` borra. No hay `/all`, `/add`, `/update` ni `/delete` (se sacaron el 20/12/2026).

**Reglas que valen para todos los recursos:**

- **El `id` va en la URL, nunca en el body.** En un `POST` el back ignora el `id` que mandes y crea uno nuevo. En un `PUT /x/{id}` usa el de la URL.
- **Editar no duplica:** el back busca la fila por id, cambia los campos y guarda. Si el id no existe, responde 404.
- **Editar reemplaza todos los campos:** si en un PUT no mandás un campo, queda vacío (`null` o `0`). Mandá siempre el objeto completo.
- **Campos que faltan:** los textos quedan en `null` y los números en `0`. El back no valida nada más (ni largo, ni formato de URL).
- **Lo nuevo queda asociado a la persona 1**, la dueña del portfolio. No hace falta mandarla.

---

## 3. Login

### `POST /login`

**Manda:**

| Campo | Tipo | Ejemplo |
|---|---|---|
| `email` | texto | `"admin@ejemplo.com"` |
| `password` | texto | `"admin1234"` |

```json
{ "email": "admin@ejemplo.com", "password": "admin1234" }
```

**Si sale bien:** `200`, con el **body vacío**. El token viene en la **cabecera** de la respuesta, no en el JSON:

```
Authorization: Bearer eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOi...
```

Para leerla desde el navegador:

```ts
const res = await fetch("http://localhost:8080/login", {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify({ email, password }),
});
if (!res.ok) throw new Error("Email o contraseña incorrectos"); // llega 403
const token = res.headers.get("Authorization"); // "Bearer eyJ..."
```

(Se puede leer porque el back expone las cabeceras con `exposedHeaders("*")`.)

**Si falla** (email que no existe o contraseña mal): `403`, sin body.

**Qué trae el token adentro** (se puede ver en [jwt.io](https://jwt.io)):

| Campo | Qué es |
|---|---|
| `sub` | El email del usuario |
| `nombre` | El nombre del usuario |
| `exp` | Cuándo vence: **30 días** después del login |

**Usuarios:** no hay registro. El usuario se carga a mano en la tabla `user` de MySQL con la contraseña encriptada con bcrypt (ver README).

### Cerrar sesión

No hay que llamar a nada: **cerrar sesión es borrar el token en el front.** El token sigue siendo válido hasta que vence, pero el front deja de mandarlo.

> `POST /logout` existe en el código, pero Spring Security lo intercepta antes y responde `302` (redirige a `/login?logout`). No sirve; no lo uses.

---

## 4. Persona (datos personales)

Es la única persona del portfolio: la del header y "Sobre mí". Siempre es la **persona 1**.

### Campos

| Campo | Tipo | Ejemplo | Notas |
|---|---|---|---|
| `id` | número | `1` | Lo pone el back. |
| `fullName` | texto | `"Kitty Ejemplo"` | Obligatorio en la base. |
| `position` | texto | `"Desarrolladora fullstack"` | El puesto, debajo del nombre. |
| `location` | texto | `"Buenos Aires"` | |
| `urlImage` | texto | `"https://ejemplo.com/foto.jpg"` | Foto de perfil. |
| `about` | texto largo | `"Texto de presentación."` | Sin límite de largo. |
| `educationList` | `Education[]` | | Solo en la respuesta. Ver [sección 6](#6-educación). |
| `skillList` | `Skill[]` | | Solo en la respuesta. |
| `experienceList` | `Experience[]` | | Solo en la respuesta. |
| `projectList` | `Project[]` | | Solo en la respuesta. |

> **Dato útil:** `GET /persona/1` trae **todo el portfolio en una sola llamada**: los datos personales y las cuatro listas. Un front puede pedir solo esto al cargar la página.

### `GET /persona`

Devuelve una lista (con una sola persona).

### `GET /persona/{id}`

```json
{
  "id": 1,
  "fullName": "Kitty Ejemplo",
  "position": "Desarrolladora fullstack",
  "location": "Buenos Aires",
  "urlImage": "https://ejemplo.com/foto.jpg",
  "about": "Texto de presentación.",
  "educationList": [
    { "id": 1, "school": "Argentina Programa", "urlImage": "https://ejemplo.com/ap.png",
      "title": "Desarrollo web fullstack", "start": 2022, "end": 2022 }
  ],
  "skillList": [
    { "id": 1, "nombre": "Java", "foto": "https://ejemplo.com/java.png", "porcentaje": 70 }
  ],
  "experienceList": [
    { "id": 1, "urlImage": "https://ejemplo.com/empresa.png", "position": "Desarrolladora",
      "mode": "Remoto", "start": 2023, "end": 0 }
  ],
  "projectList": [
    { "id": 1, "name": "Portfolio", "description": "Este portfolio", "year": 2022,
      "url": "https://github.com/elkitty/portfolioBackEnd", "urlImage": "" }
  ]
}
```

Si el id no existe: `200` con el **body vacío** (no 404).

### `PUT /persona/{id}` (con token)

Ejemplo: `PUT /persona/1` (el portfolio siempre edita la persona 1). Usa el `id` de la URL, no el del body. Solo cambia estos cinco campos:

```json
{
  "fullName": "Kitty",
  "position": "Fullstack",
  "location": "CABA",
  "urlImage": "https://ejemplo.com/f.jpg",
  "about": "Hola"
}
```

**Responde `200` sin body**, también si el id no existe (no hace nada). Para ver el resultado, volvé a pedir `GET /persona/1`.

### `POST /persona` y `DELETE /persona/{id}` (con token)

Existen, pero el portfolio no los usa. No borres la persona 1: todo lo demás se asocia a ella.

---

## 5. Skills

### Campos

| Campo | Tipo | Ejemplo | Notas |
|---|---|---|---|
| `id` | número | `1` | Lo pone el back. |
| `nombre` | texto | `"Java"` | En castellano, a diferencia del resto. |
| `foto` | texto | `"https://ejemplo.com/java.png"` | URL del ícono o logo. |
| `porcentaje` | número entero | `70` | De 0 a 100 (el back no lo controla). |
| `persona` | `Persona` | | Solo en la respuesta. Ignorar (ver [sección 9](#9-cosas-a-tener-en-cuenta)). |

### `GET /skills`

```json
[
  { "id": 1, "nombre": "Java", "foto": "https://ejemplo.com/java.png", "porcentaje": 70, "persona": { "...": "..." } }
]
```

### `POST /skills` (con token) → `201`

```json
{ "nombre": "Angular", "foto": "https://ejemplo.com/ng.png", "porcentaje": 60 }
```

Devuelve la skill creada, ya con su `id`.

### `PUT /skills/{id}` (con token) → `200`

Ejemplo: `PUT /skills/2`

```json
{ "nombre": "Angular 13", "foto": "https://ejemplo.com/ng.png", "porcentaje": 65 }
```

Devuelve la skill editada. Si el id no existe: `404`.

### `DELETE /skills/{id}` (con token) → `200`, sin body

---

## 6. Educación

### Campos

| Campo | Tipo | Ejemplo | Notas |
|---|---|---|---|
| `id` | número | `1` | Lo pone el back. |
| `school` | texto | `"Argentina Programa"` | La institución. **No** `schoolEd`. |
| `title` | texto | `"Desarrollo web fullstack"` | El título o curso. **No** `titleEd`. |
| `urlImage` | texto | `"https://ejemplo.com/ap.png"` | Logo de la institución. |
| `description` | texto o `null` | `"450+ horas\nProyecto final: portfolio"` | Detalles, **uno por línea**. |
| `url` | texto o `null` | `"https://ejemplo.com/insignia"` | Link para verificar (insignia, certificado). |
| `kind` | texto o `null` | `"course"` | `null` o `"main"` = formación principal; `"course"` = va en la lista de cursos. |
| `start` | número entero | `2022` | Año de inicio. |
| `end` | número entero | `2022` | Año de fin. **`0` = "actualidad"** (en curso). |
| `persona` | `Persona` | | Solo en la respuesta. Ignorar. |

### `GET /education`

```json
[
  { "id": 1, "school": "Argentina Programa", "urlImage": "https://ejemplo.com/ap.png",
    "title": "Desarrollo web fullstack", "start": 2022, "end": 2022, "persona": { "...": "..." } }
]
```

### `POST /education` (con token) → `201`

```json
{ "school": "UTN", "title": "Técnico", "urlImage": "", "start": 2024, "end": 0 }
```

### `PUT /education/{id}` (con token) → `200`

```json
{ "school": "UTN FRBA", "title": "Técnico", "urlImage": "", "start": 2024, "end": 2025 }
```

Si el id no existe: `404`.

### `DELETE /education/{id}` (con token) → `200`, sin body

---

## 7. Experiencia

### Campos

| Campo | Tipo | Ejemplo | Notas |
|---|---|---|---|
| `id` | número | `1` | Lo pone el back. |
| `position` | texto | `"Desarrolladora"` | El puesto. **No** `positionEx`. |
| `mode` | texto | `"Remoto"` | Modalidad: remoto, presencial, híbrido… Texto libre. |
| `company` | texto o `null` | `"D-Lab"` | Empresa. Si hay varios puestos en la misma empresa, el front los agrupa. |
| `companyUrl` | texto o `null` | `"https://ejemplo.com"` | Web de la empresa. |
| `description` | texto o `null` | `"Componentes en React\nEquipo ágil"` | Logros o tareas, **uno por línea** (`\n`). Hasta 2000 caracteres. |
| `urlImage` | texto | `"https://ejemplo.com/empresa.png"` | Logo de la empresa. |
| `start` | número entero | `2023` | Año de inicio. |
| `end` | número entero | `0` | Año de fin. **`0` = "actualidad"**. |
| `persona` | `Persona` | | Solo en la respuesta. Ignorar. |


### `GET /experience`

```json
[
  { "id": 1, "urlImage": "https://ejemplo.com/empresa.png", "position": "Desarrolladora",
    "mode": "Remoto", "company": "Ejemplo SA", "companyUrl": "https://ejemplo.com", "description": "Componentes en React\nEquipo ágil", "start": 2023, "end": 0, "persona": { "...": "..." } }
]
```

### `GET /experience/{id}`

Una sola experiencia. Si no existe: `404`. (Es la única sección que tiene este endpoint.)

### `POST /experience` (con token) → `201`

```json
{ "position": "Dev", "mode": "Híbrido", "urlImage": "", "start": 2024, "end": 0 }
```

### `PUT /experience/{id}` (con token) → `200`

```json
{ "position": "Dev Sr", "mode": "Híbrido", "urlImage": "", "start": 2024, "end": 2025 }
```

### `DELETE /experience/{id}` (con token) → `200`, sin body

---

## 8. Proyectos

### Campos

| Campo | Tipo | Ejemplo | Notas |
|---|---|---|---|
| `id` | número | `1` | Lo pone el back. |
| `name` | texto | `"Portfolio"` | |
| `description` | texto largo | `"Este portfolio"` | Sin límite de largo. |
| `year` | número entero | `2022` | `0` si no se cargó. |
| `url` | texto | `"https://github.com/..."` | Link al repo de GitHub. Opcional. |
| `demoUrl` | texto | `"https://bankify.vercel.app"` | Link al sitio publicado o a la demo. Opcional. |
| `urlImage` | texto | `""` | Captura. Opcional. |

Proyectos es la única sección que **no** trae `persona` en la respuesta.

### `GET /projects`

```json
[
  { "id": 1, "name": "Portfolio", "description": "Este portfolio", "year": 2022,
    "url": "https://github.com/elkitty/portfolioBackEnd", "demoUrl": "", "urlImage": "" }
]
```

### `POST /projects` (con token) → `201`

```json
{ "name": "Job fit", "description": "API", "year": 2025, "url": "https://github.com/x", "demoUrl": "", "urlImage": "" }
```

### `PUT /projects/{id}` (con token) → `200`

```json
{ "name": "Job fit API", "description": "API", "year": 2025, "url": "", "demoUrl": "", "urlImage": "" }
```

### `DELETE /projects/{id}` (con token) → `200`, sin body

---

## 9. Cosas a tener en cuenta

Todo esto se comprobó probando el back. Son detalles del back actual, no errores del documento.

1. **CORS acepta `http://localhost:4200` y `http://localhost:3000`.** Está configurado en un solo lugar, `CorsConfig.java`. Para publicar un front en otro dominio, poné la lista en la variable `CORS_ORIGINS`, separada por comas (por ejemplo `CORS_ORIGINS=http://localhost:3000,https://mi-portfolio.vercel.app`).
2. **Skills, Educación y Experiencia traen `persona` completa adentro de cada ítem**, con todas sus listas. Es información repetida: el front la ignora. Proyectos no la trae.
3. **El login fallido da `403`, no `401`.** Lo mismo un token vencido o inválido. El front tiene que tratar `403` como "sesión vencida" (el interceptor de Angular ya lo hace).
4. **Borrar un id que no existe da `500`**, no `404`.
5. **`GET /persona/{id}` con un id que no existe da `200` vacío**, no `404`.
6. **`PUT /persona/{id}` no devuelve nada.** El portfolio usa siempre la persona 1.
7. **`/logout` no sirve** (responde `302`). Cerrar sesión es borrar el token.
8. **`end: 0` significa "actualidad"** en Educación y Experiencia. Es una convención del front: el back solo guarda el número.
9. **Los años son números**, no fechas: `2024`, no `"2024-03-01"`.

---

## 10. Tipos para TypeScript (para el front de Next.js)

Copiá esto en `types/api.ts`. Los nombres son exactamente los del JSON.

```ts
// Lo que devuelve el back
export interface Skill {
  id: number;
  nombre: string;
  foto: string | null;
  porcentaje: number;
}

export interface Education {
  id: number;
  school: string;
  title: string;
  urlImage: string | null;
  description: string | null; // uno por línea
  url: string | null; // link para verificar
  kind: "main" | "course" | null;
  start: number;
  end: number; // 0 = actualidad
}

export interface Experience {
  id: number;
  position: string;
  mode: string;
  company: string | null;
  companyUrl: string | null;
  description: string | null; // una tarea por línea
  urlImage: string | null;
  start: number;
  end: number; // 0 = actualidad
}

export interface Project {
  id: number;
  name: string;
  description: string | null;
  year: number; // 0 = sin año
  url: string | null; // GitHub
  demoUrl: string | null; // sitio publicado
  urlImage: string | null;
}

export interface Persona {
  id: number;
  fullName: string;
  position: string | null;
  location: string | null;
  urlImage: string | null;
  about: string | null;
  educationList: Education[];
  skillList: Skill[];
  experienceList: Experience[];
  projectList: Project[];
}

// Lo que se manda en POST y PUT: todo menos el id
export type SkillInput = Omit<Skill, "id">;
export type EducationInput = Omit<Education, "id">;
export type ExperienceInput = Omit<Experience, "id">;
export type ProjectInput = Omit<Project, "id">;
export type PersonaInput = Pick<Persona, "fullName" | "position" | "location" | "urlImage" | "about">;

export interface LoginInput {
  email: string;
  password: string;
}
```

Y una función para que cada `fetch` lleve el token (lo que en Angular hace el interceptor):

```ts
const API = "http://localhost:8080";

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = localStorage.getItem("portfolio_token"); // "Bearer eyJ..."
  const res = await fetch(`${API}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: token } : {}),
      ...options.headers,
    },
  });
  if (res.status === 403) localStorage.removeItem("portfolio_token"); // sesión vencida
  if (!res.ok) throw new Error(`${res.status} en ${path}`);
  const text = await res.text();               // DELETE y PUT /persona/{id} vienen vacíos
  return (text ? JSON.parse(text) : undefined) as T;
}

// Ejemplos:
// const persona = await api<Persona>("/persona/1");
// const nueva = await api<Skill>("/skills", { method: "POST", body: JSON.stringify(input) });
// await api<Experience>(`/experience/${id}`, { method: "PUT", body: JSON.stringify(input) });
```

---

## 11. Cómo usar este documento

### Mirar qué pasa de verdad: pestaña Red del navegador

Es la herramienta que hubiera encontrado el error de 2022 en cinco minutos.

1. Abrí el portfolio en el navegador y apretá **F12** (o clic derecho → Inspeccionar).
2. Andá a la pestaña **Red** (*Network*) y filtrá por **Fetch/XHR**.
3. Recargá la página. Aparece un renglón por cada pedido al back.
4. Hacé clic en uno, por ejemplo `education`:
   - **Encabezados** (*Headers*): la URL, el método y el código (200, 403…). Ahí ves si mandaste `Authorization`.
   - **Carga útil** (*Payload*): lo que mandó el front, en un POST o PUT.
   - **Respuesta** / **Vista previa** (*Response* / *Preview*): lo que devolvió el back.
5. **Compará los nombres con este documento.** Si el back manda `school` y tu código lee `schoolEd`, ahí está el problema.

### Probar el back sin front: Postman (o curl)

Sirve para saber si un problema es del back o del front: si en Postman anda, el problema es del front.

1. Hacé `POST http://localhost:8080/login` con Body → raw → JSON:
   `{ "email": "...", "password": "..." }`
2. En la respuesta, pestaña **Headers**, copiá el valor de `Authorization` (empieza con `Bearer `).
3. En cada pedido que pide token: pestaña **Headers** → agregá `Authorization` con ese valor.
   (O pestaña **Authorization** → tipo *Bearer Token* → pegá solo la parte después de `Bearer `.)
4. Para POST y PUT: Body → raw → JSON, con los campos de este documento.

Lo mismo con curl, desde la terminal:

```bash
# Leer (no pide token)
curl http://localhost:8080/skills

# Login: -i muestra las cabeceras, ahí viene el token
curl -i -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@ejemplo.com","password":"admin1234"}'

# Crear una skill con el token
curl -X POST http://localhost:8080/skills \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJ..." \
  -d '{"nombre":"React","foto":"","porcentaje":50}'
```

### Cuando algo no anda: la lista de control

1. ¿La **ruta** es exactamente la de la [tabla](#2-resumen-de-todos-los-endpoints)? (Siempre `/x` o `/x/{id}`, sin `/all`, `/add`, `/update` ni `/delete`.)
2. ¿El **método** es el correcto? (POST para crear, PUT para editar.)
3. ¿Los **nombres de los campos** son exactamente los de este documento, con mayúsculas y minúsculas?
4. ¿Mandaste el **token** en un POST, PUT o DELETE? ¿Responde 403?
5. ¿El **id** va en la URL?
6. ¿Mandaste el **objeto completo** en el PUT?
