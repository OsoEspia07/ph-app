# ph-app: Sistema de Gestion de Propiedad Horizontal

Solucion full-stack para la administracion de condominios y conjuntos residenciales. Automatiza el registro de residentes, facturacion de cuotas y el procesamiento de comprobantes de pago mediante Gemini AI y Gmail.

## Caracteristicas Principales

- Gestion de Copropiedad: CRUD completo de apartamentos, residentes, cobros mensuales y registro de pagos.
- Auditoria Automatizada con IA:
  - Conexion con API de Gmail para recibir comprobantes de pago entrantes.
  - Integracion con Google Gemini (Vision & Text) para extraer datos de recibos en PDF o imagen (monto, fecha, referencia).
  - Validacion y registro automatico del pago en el apartamento correspondiente.

## Stack Tecnologico

### Backend (Java)
- Java 17 y Spring Boot 3.x
- Spring Data JPA, Spring Security
- PostgreSQL
- Google APIs Client (Gmail Oauth2)
- Google AI SDK (Gemini 2.0 Flash)

### Frontend (React)
- React 18 (Vite)
- TailwindCSS
- Axios

## Estructura del Proyecto

```text
ph-app/
├── src/main/java/com/ph/phapp/
│   ├── model/                      # Entidades JPA (Apartamento, Residente, Cuota)
│   ├── repository/                 # Capa de Acceso a Datos
│   ├── service/                    # Logica de negocio y Orquestador de IA
│   └── controller/                 # Endpoints REST de la aplicacion
├── src/main/resources/
│   ├── application.properties      # Configuracion del backend
│   └── credentials.json.example    # Plantilla de credenciales Google Oauth
├── ph-app-frontend/                # Proyecto Frontend en React
└── init-db.sql                     # Inicializacion de base de datos
```

## Configuracion y Ejecucion Local

1. Crea la base de datos `prados_country` en PostgreSQL y ejecuta `init-db.sql`.
2. Configura `application.properties` con tus credenciales de base de datos, Gmail y Gemini API.
3. Copia `credentials.json.example` a `credentials.json` con tus credenciales de cliente Google Oauth2.
4. Backend: `mvn clean install` y `mvn spring-boot:run`.
5. Frontend: `cd ph-app-frontend`, `npm install` y `npm run dev`.
