# API Cliente

Breve guía de versiones e instrucciones para levantar el proyecto (backend + frontend).

**Versiones**
- **Spring Boot**: `3.2.5`
- **Java**: `21` (requerido)
- **Maven**: `3.6+` (recomendado)
- **Frontend**: `1.0.0` (valor desde `frontend/package.json`)

**Descripción**
Proyecto Java Spring Boot que expone una API REST para gestión de clientes y un frontend estático simple.
La aplicación usa H2 en memoria y carga datos de prueba desde `src/main/resources/data.sql`.

**Rutas importantes**
- API base: `http://localhost:8080/api/v1/clientes`
- H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:clientesdb`, usuario: `sa`, contraseña: vacía)
- Frontend (navegador): `http://localhost:5500`

**Cómo levantar el backend (Windows / PowerShell)**
- Desde la raíz del repo (donde están las carpetas `api-cliente` y `frontend`):

```powershell
cd api-cliente\api-cliente
mvn clean install
mvn spring-boot:run
```

**Cómo levantar el frontend (sirviendo archivos estáticos en puerto 5500)**
- Desde la carpeta `frontend`:

```powershell
cd frontend
npm install
npm run serve
```
Abrir en el navegador: `http://localhost:5500`.

**Requisitos adicionales (frontend)**
- `Node.js` >= `16` (recomendado)
- `npm` incluido con Node.js

**Datos de prueba**
- El proyecto incluye `src/main/resources/data.sql` que inserta registros de ejemplo en la base H2 al iniciar la aplicación.

**Endpoints**
- `GET /api/v1/clientes/buscar?query=...` — búsqueda/autocomplete
- `GET /api/v1/clientes/{id}` — obtener cliente
- `POST /api/v1/clientes` — crear cliente
- `PUT /api/v1/clientes/{id}` — modificar cliente
- `DELETE /api/v1/clientes/{id}` — eliminar cliente
