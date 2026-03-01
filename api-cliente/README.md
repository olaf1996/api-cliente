# API Cliente - Gestión de Clientes

API REST simple y funcional para la gestión de clientes, desarrollada con Java 21 y Spring Boot 3.x.

## Características

- ✅ Buscar clientes (autocomplete)
- ✅ Crear nuevos clientes
- ✅ Modificar clientes existentes
- ✅ Eliminar clientes
- ✅ Obtener datos de un cliente específico
- ✅ Validaciones de datos
- ✅ Máscaras para CUIT y teléfono

## Requisitos

- **Java 21** (requerido)
- Maven 3.6+

> **Nota:** Asegúrate de tener Java 21 instalado y configurado en tu PATH. Puedes verificar con `java -version`

## Ejecución

```bash
cd api-cliente
mvn clean install
mvn spring-boot:run
```

La aplicación se ejecutará en `http://localhost:8080`

## Endpoints

### 1. Buscar Clientes (Autocomplete)
```http
GET /api/v1/clientes/buscar?query=juan
```

**Respuesta:**
```json
[
  {
    "id": 1,
    "nombres": "Juan",
    "apellidos": "Pérez",
    "email": "juan.perez@example.com",
    "razonSocial": "Pérez y Asociados S.A."
  }
]
```

### 2. Obtener Cliente por ID
```http
GET /api/v1/clientes/{id}
```

**Respuesta:**
```json
{
  "id": 1,
  "nombres": "Juan",
  "apellidos": "Pérez",
  "telefonoCelular": "+5491123456789",
  "email": "juan.perez@example.com",
  "cuit": "20-12345678-9",
  "razonSocial": "Pérez y Asociados S.A."
}
```

### 3. Crear Cliente
```http
POST /api/v1/clientes
Content-Type: application/json

{
  "nombres": "Pedro",
  "apellidos": "García",
  "telefonoCelular": "+5491166666666",
  "email": "pedro.garcia@example.com",
  "cuit": "20-66666666-6",
  "razonSocial": "García S.A."
}
```

### 4. Modificar Cliente
```http
PUT /api/v1/clientes/{id}
Content-Type: application/json

{
  "nombres": "Juan Carlos",
  "apellidos": "Pérez",
  "telefonoCelular": "+5491123456789",
  "email": "juan.perez@example.com"
}
```

### 5. Eliminar Cliente
```http
DELETE /api/v1/clientes/{id}
```

## Validaciones

- **Nombres y Apellidos**: Obligatorios
- **Email**: Obligatorio, formato válido, único
- **Teléfono Celular**: Formato numérico (10-15 dígitos)
- **CUIT**: Formato XX-XXXXXXXX-X

## Base de Datos

La aplicación utiliza H2 Database en memoria. Al iniciar, se cargan datos de ejemplo.

Para acceder a la consola H2: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:clientesdb`
- Usuario: `sa`
- Contraseña: (vacía)

## Estructura del Proyecto

```
api-cliente/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/apicliente/clientes/
│   │   │       ├── ApiClienteApplication.java
│   │   │       ├── controller/
│   │   │       │   ├── ClienteController.java
│   │   │       │   └── GlobalExceptionHandler.java
│   │   │       ├── domain/
│   │   │       │   ├── entity/
│   │   │       │   │   └── Cliente.java
│   │   │       │   └── dto/
│   │   │       │       ├── ClienteRequest.java
│   │   │       │       ├── ClienteUpdateRequest.java
│   │   │       │       ├── ClienteResponse.java
│   │   │       │       └── ClienteSearchResponse.java
│   │   │       ├── repository/
│   │   │       │   └── ClienteRepository.java
│   │   │       └── service/
│   │   │           └── ClienteService.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── data.sql
│   └── test/
└── pom.xml
```

## Ejemplos de Uso con cURL

### Buscar clientes
```bash
curl http://localhost:8080/api/v1/clientes/buscar?query=juan
```

### Crear cliente
```bash
curl -X POST http://localhost:8080/api/v1/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nombres": "Pedro",
    "apellidos": "García",
    "telefonoCelular": "+5491166666666",
    "email": "pedro.garcia@example.com",
    "cuit": "20-66666666-6",
    "razonSocial": "García S.A."
  }'
```

### Modificar cliente
```bash
curl -X PUT http://localhost:8080/api/v1/clientes/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nombres": "Juan Carlos",
    "apellidos": "Pérez",
    "telefonoCelular": "+5491123456789",
    "email": "juan.perez@example.com"
  }'
```

### Eliminar cliente
```bash
curl -X DELETE http://localhost:8080/api/v1/clientes/1
```

