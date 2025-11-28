# Prueba Práctica - Backend (Spring Boot)

API REST desarrollada con **Spring Boot 3.2.1** para la gestión de maestros y sus credenciales educativas, con autenticación OAuth 2.0 usando **Keycloak** y base de datos **MySQL**.

##  Descripción

Este backend proporciona endpoints seguros para:
- Autenticación y autorización con JWT tokens
- CRUD completo de maestros (Create, Read, Update, Delete)
- Gestión de credenciales educativas asociadas a maestros
- Validación de datos (NIT con módulo 11, teléfono, nombre)
- Manejo centralizado de excepciones
- Paginación, búsqueda y ordenamiento de resultados

---

##  Requisitos Previos

- **Java 21** o superior
- **Maven 3.8+** instalado
- **MySQL 8.0+** corriendo en `localhost:3306`
- **Keycloak 24.0+** corriendo en `http://localhost:8080`

---

##  Instalación

### 1. Clonar el repositorio
```bash
git clone <tu-repositorio-backend>
cd pruebapBack
```

### 2. Configurar la base de datos MySQL
```sql
CREATE DATABASE prueba_practica;
USE prueba_practica;
```

### 3. Configurar Keycloak
1. Acceder a `http://localhost:8080/admin`
2. Crear realm: `prueba-practica`
3. Crear cliente: `prueba-cliente` con Client Secret
4. Crear usuario: `user` con contraseña `12345`

### 4. Actualizar `application.properties`
```properties
spring.datasource.username=root
spring.datasource.password=12345

keycloak.credentials.secret=CLIENTSECRET
```

### 5. Instalar dependencias y construir
```bash
  mvn clean install
```

---

##  Ejecución

### Desarrollo
```bash
  mvn spring-boot:run
```

El servidor estará disponible en: **http://localhost:8081**

### Producción
```bash
  mvn clean package
java -jar target/pruebapBack-0.0.1-SNAPSHOT.jar
```

---

##  Estructura del Proyecto

```
src/main/java/com/pruebapback/pruebapBack/
├── controller/
│   ├── AuthController.java          # Endpoints de login/logout
│   └── MaestroController.java       # CRUD de maestros
├── service/
│   ├── AuthService.java             # Lógica de autenticación
│   └── MaestroService.java          # Lógica de negocio de maestros
├── repository/
│   ├── MaestroRepository.java       # Acceso a datos de maestros
│   └── DetalleRepository.java       # Acceso a datos de detalles
├── entity/
│   ├── Maestro.java                 # Entity de maestro
│   └── Detalle.java                 # Entity de credencial educativa
├── dto/
│   └── MaestroDTO.java              # Data Transfer Object
├── exception/
│   ├── GlobalExceptionHandler.java  # Manejo global de excepciones
│   ├── ErrorResponse.java           # Formato de respuesta de error
│   └── ResourceNotFoundException.java
├── config/
│   ├── SecurityConfig.java          # Configuración de Spring Security
│   └── RestTemplateConfig.java      # Configuración de RestTemplate
└── PruebapBackApplication.java      # Clase principal
```

---

##  Autenticación y Autorización

### Flow de autenticación
1. Usuario envía `POST /api/auth/login` con username y password
2. Backend solicita token a Keycloak
3. Keycloak retorna JWT access_token
4. Cliente almacena el token en localStorage
5. Cada petición incluye: `Authorization: Bearer <token>`

### Endpoints públicos (sin token)
- `POST /api/auth/login` - Login
- `POST /api/auth/logout` - Logout

### Endpoints protegidos (requieren token)
- `GET /api/maestros` - Listar maestros
- `POST /api/maestros` - Crear maestro
- `PUT /api/maestros/{id}` - Actualizar maestro
- `DELETE /api/maestros/{id}` - Eliminar maestro
- `GET /api/auth/me` - Obtener usuario actual

---

##  API Endpoints

### Autenticación

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "user",
  "password": "12345"
}

Response (200):
{
  "access_token": "eyJhbGc...",
  "token_type": "Bearer",
  "expires_in": 3600
}
```

#### Obtener usuario actual
```http
GET /api/auth/me
Authorization: Bearer <token>

Response (200):
{
  "username": "user",
  "authenticated": true
}
```

---

### Maestros

#### Listar maestros con paginación
```http
GET /api/maestros?page=0&size=5
Authorization: Bearer <token>

Response (200):
{
  {
    "content": [
        {
            "id": 1,
            "nit": "1234567891",
            "name": "Maria Becerras",
            "address": "Salama",
            "phoneNumber": "88339921",
            "detalles": [
                {
                    "id": 13,
                    "type": "GED",
                    "organization": "CyD",
                    "acquiredCredential": "Bachillerato en Computacion",
                    "year": 2021
                }
            ]
        },
        {
            "id": 3,
            "nit": "2222222229",
            "name": "Oscar Lesa",
            "address": "guastatoya",
            "phoneNumber": "99338765",
            "detalles": [
                {
                    "id": 10,
                    "type": "CERT",
                    "organization": "INTECAP",
                    "acquiredCredential": "Operacion de Computadoras",
                    "year": 2019
                }
            ]
        },
        {
            "id": 4,
            "nit": "3333333338",
            "name": "Lucrecia Pancracia",
            "address": "Peten",
            "phoneNumber": "46373821",
            "detalles": [
                {
                    "id": 11,
                    "type": "BACHELORS",
                    "organization": "Mariano Galvez",
                    "acquiredCredential": "Ciencias Sociales",
                    "year": 2020
                }
            ]
        },
        {
            "id": 5,
            "nit": "4444444447",
            "name": "Silvia Hernandez",
            "address": "Guatemala",
            "phoneNumber": "99221039",
            "detalles": [
                {
                    "id": 12,
                    "type": "GED",
                    "organization": "CyD",
                    "acquiredCredential": "Bachillerato en Medicina",
                    "year": 2019
                }
            ]
        },
        {
            "id": 6,
            "nit": "5555555556",
            "name": "Gustavo Meza",
            "address": "Quetzaltenango",
            "phoneNumber": "92813472",
            "detalles": [
                {
                    "id": 14,
                    "type": "MASTERS",
                    "organization": "Regional",
                    "acquiredCredential": "Master Ciencias Sociales",
                    "year": 2024
                }
            ]
        }
    ],
    "pageable": {
        "pageNumber": 0,
        "pageSize": 5,
        "sort": {
            "empty": false,
            "sorted": true,
            "unsorted": false
        },
        "offset": 0,
        "paged": true,
        "unpaged": false
    },
    "last": false,
    "totalPages": 2,
    "totalElements": 6,
    "first": true,
    "numberOfElements": 5,
    "size": 5,
    "number": 0,
    "sort": {
        "empty": false,
        "sorted": true,
        "unsorted": false
    },
    "empty": false
}
```

#### Crear maestro
```http
POST /api/maestros
Authorization: Bearer <token>
Content-Type: application/json

{
  "nit": "5544332217",
  "name": "Pedro Martínez",
  "address": "Calle 4 #101",
  "phoneNumber": "55456789",
  "detalles": [
    {
      "type": "CERTIFICAT",
      "organization": "AWS",
      "acquiredCredential": "AWS Certified Solutions Architect",
      "year": 2022
    }
  ]
}

Response (201): Maestro creado
```

#### Actualizar maestro
```http
PUT /api/maestros/update/1
Authorization: Bearer <token>
Content-Type: application/json

{
  "nit": "5544332217",
  "name": "Carlos López García ACTUALIZADO",
  "address": "Calle Nueva #999",
  "phoneNumber": "55999999",
  "detalles": [
    {
      "type": "BACHELORS",
      "organization": "Universidad XYZ",
      "acquiredCredential": "Ingeniería en Sistemas",
      "year": 2020
    }
  ]
}

Response (200): Maestro actualizado
```

#### Eliminar maestro
```http
DELETE /api/maestros/1
Authorization: Bearer <token>

Response (204): Eliminado exitosamente
```

---

##  Validaciones

### NIT (Módulo 11)
- Exactamente 10 dígitos
- Validación con algoritmo de módulo 11
- Ejemplos válidos: `1234567891`, `1111111119`, `2222222229`

### Nombre
- Mínimo 3 caracteres, máximo 60
- Solo letras españolas (áéíóúñÑ) y espacios

### Teléfono
- Exactamente 8 dígitos
- Solo números

### Dirección
- Máximo 100 caracteres

---

## 🛠️ Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|-----------|---------|----------|
| Spring Boot | 3.2.1 | Framework principal |
| Spring Security | 6.1.2 | Autenticación y autorización |
| Spring Data JPA | 3.2.1 | ORM y acceso a datos |
| Hibernate | 6.4.1 | Mapeo objeto-relacional |
| MySQL | 8.0+ | Base de datos |
| Keycloak | 24.0+ | Servidor de identidad OAuth2 |
| Lombok | 1.18.30 | Reducción de boilerplate |
| Maven | 3.8+ | Gestor de dependencias |

---

##  Seguridad

### Consideraciones de Seguridad

1. **Client Secret**: Nunca commitear a GitHub
    - Usar variables de entorno: `KEYCLOAK_CLIENT_SECRET`
    - En producción: Usar Azure Key Vault, AWS Secrets Manager, etc.

2. **HTTPS**: Obligatorio en producción
    - Todos los requests deben ir por HTTPS
    - Configurar SSL/TLS en el servidor

3. **CORS**: Configurado para desarrollo
    - Cambiar en producción a dominio específico
    - Nunca usar `*` en producción

4. **JWT Token Lifespan**: Configurado en Keycloak
    - Access Token: 5 min
    - Refresh Token: 30 days

---

##  Testing

### Ejecutar tests unitarios
```bash
    mvn test
```

### Tests incluidos
- Validaciones de NIT módulo 11
- CRUD operations
- Manejo de excepciones
- Paginación

---

