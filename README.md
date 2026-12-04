# work-java — API de Productos

API REST en **Java 21 + Spring Boot** para gestionar un catálogo de productos y la imagen de cada uno.
Persistencia en **PostgreSQL** con **JPA/Hibernate** y arquitectura **hexagonal** (puertos y adaptadores).

## Entidad principal: Producto

| Campo | Tipo | Regla |
|---|---|---|
| `id` | Long | Autogenerado |
| `name` | String | Obligatorio, máx. 150 caracteres |
| `description` | String | Opcional, máx. 1000 caracteres |
| `price` | Decimal (10,2) | Mayor que cero |
| `stock` | Entero | No negativo |
| `imageUrl` | String | Ruta para consultar la imagen (`null` si no tiene) |
| `status` | `ACTIVE` / `INACTIVE` | Por defecto `ACTIVE` |
| `createdAt` / `updatedAt` | Fecha-hora (UTC) | Las gestiona Hibernate automáticamente |

La imagen **no se guarda en la base de datos**: el archivo va a una carpeta (`IMAGE_STORAGE_PATH`) y en la
tabla solo se guarda su clave y su tipo MIME. No hizo falta una segunda entidad: la imagen es un
atributo opcional 1:1 del producto y su ciclo de vida es el mismo.

## Arquitectura

```
com.example.work
├── domain                          Núcleo, sin Spring ni JPA
│   ├── model        Product (reglas de negocio), ProductStatus, ImageType (formatos y 5 MB)
│   ├── exception    Excepciones de negocio
│   └── port
│       ├── in       ProductUseCase, ProductImageUseCase  (lo que ofrece la aplicación)
│       └── out      ProductRepositoryPort, ImageStoragePort (lo que necesita de afuera)
├── application      ProductService: implementa los casos de uso usando solo los puertos
└── infrastructure
    ├── adapter/in/web             Controller REST, DTOs, manejo global de errores
    ├── adapter/out/persistence    Entidad JPA, repositorio Spring Data, adaptador
    ├── adapter/out/storage        Imágenes en disco local o en Azure Blob Storage
    └── config                     OpenAPI
```

Las dependencias apuntan siempre hacia el dominio (inversión de dependencias): el servicio no conoce
JPA, el disco ni HTTP; cada detalle técnico se puede reemplazar sin tocar las reglas de negocio.

## Endpoints

Base: `/api/v1/products`. Documentación interactiva: **http://localhost:8080/swagger-ui.html**

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/v1/products` | Crear producto (201) |
| GET | `/api/v1/products?status=ACTIVE` | Listar (filtro de estado opcional) |
| GET | `/api/v1/products/{id}` | Consultar uno |
| PUT | `/api/v1/products/{id}` | Actualizar |
| DELETE | `/api/v1/products/{id}` | Eliminar producto **y su imagen** (204) |
| POST | `/api/v1/products/{id}/image` | Cargar imagen (`multipart/form-data`, campo `file`); 409 si ya tiene |
| PUT | `/api/v1/products/{id}/image` | Reemplazar imagen (borra la anterior) |
| GET | `/api/v1/products/{id}/image` | Descargar la imagen |

**Imágenes:** solo JPG, PNG o WebP, máximo 5 MB. El formato se verifica por el contenido real del archivo,
no por su extensión ni por el `Content-Type` que envíe el cliente.

**Errores:** formato `ProblemDetail` (RFC 9457): 400 validación o regla de negocio, 404 no existe,
409 imagen ya existente, 413 archivo demasiado grande, 500 error interno (sin detalles internos).

## Configuración y credenciales

Las credenciales **no están en el código ni en Git**.

```bash
cp .env.example .env     # y complete DB_PASSWORD (y DB_URL / DB_USER si cambian)
```

| Variable | Descripción | Por defecto |
|---|---|---|
| `DB_URL` | URL JDBC de PostgreSQL | `jdbc:postgresql://localhost:5432/work` |
| `DB_USER` | Usuario | `postgres` |
| `DB_PASSWORD` | Contraseña | *(obligatoria)* |
| `STORAGE_TYPE` | Dónde se guardan las imágenes: `local` o `azure` | `local` |
| `IMAGE_STORAGE_PATH` | Carpeta de imágenes (con `local`) | `./uploads` |
| `AZURE_STORAGE_ENDPOINT` | `https://<cuenta>.blob.core.windows.net` (con `azure`) | — |
| `AZURE_STORAGE_CONNECTION_STRING` | Alternativa al endpoint (con `azure`) | — |
| `AZURE_STORAGE_CONTAINER` | Contenedor de Blob Storage | `product-images` |
| `SHOW_SQL` | Mostrar SQL de Hibernate | `false` |

`.env` está en `.gitignore`. En producción defina estas variables directamente en el entorno.

## Despliegue en Azure (App Service + PostgreSQL + Blob Storage)

El almacenamiento de imágenes es un puerto (`ImageStoragePort`): con `STORAGE_TYPE=azure` se usa
`AzureBlobImageStorageAdapter` y no cambia nada del dominio ni de la API. En App Service el disco local
no es persistente, por eso las imágenes deben ir a Blob Storage.

Variables de entorno en *App Service → Configuración*:

| Variable | Valor |
|---|---|
| `DB_URL` | `jdbc:postgresql://<servidor>.postgres.database.azure.com:5432/work?sslmode=require` |
| `DB_USER` / `DB_PASSWORD` | Usuario y contraseña de Azure Database for PostgreSQL |
| `STORAGE_TYPE` | `azure` |
| `AZURE_STORAGE_ENDPOINT` | `https://<cuenta>.blob.core.windows.net` |
| `WEBSITES_PORT` | `8080` |

- **Identidad administrada (recomendada):** active la identidad del App Service y asígnele el rol
  *Storage Blob Data Contributor* sobre la cuenta. No se guarda ningún secreto. En local funciona con `az login`.
- **Alternativa:** defina `AZURE_STORAGE_CONNECTION_STRING` en lugar del endpoint.
- El contenedor (`product-images`) se crea solo al arrancar y es privado: las imágenes se sirven por la API.
- En PostgreSQL, permita el acceso desde el App Service en las reglas de red del servidor.

## Ejecutar y probar

```bash
createdb work            # una sola vez; las tablas las crea Hibernate
./mvnw spring-boot:run
./mvnw test              # pruebas unitarias (no necesitan base de datos)
```

Las pruebas cubren las reglas del dominio, la validación de imágenes, los casos de uso (con puertos
simulados) y el adaptador de almacenamiento.
