# Bitácora de Auditoría de Seguridad — OWASP Top 10 (BarberFlow)

**Proyecto:** BarberFlow — Sistema de Gestión Operativa y Administrativa de Barbería  
**Estándar de referencia:** OWASP Top 10 (2021)  
**Estado:** Verificado sobre el código fuente real (`backend/` y configuración Docker/CI).

---

## 1. Matriz de Hallazgos y Mitigaciones (Antes vs. Después)

| Categoría OWASP | Vulnerabilidad / Riesgo Identificado (Antes) | Mitigación Implementada (Después) | Evidencia en Código |
| :--- | :--- | :--- | :--- |
| **A01:2021 — Broken Access Control** | Rutas administrativas y operativas sin diferenciación granular de permisos entre `ADMINISTRADOR` y `TRABAJADOR`; riesgo de escalación horizontal/vertical de privilegios. | Control de acceso basado en roles (RBAC) en `SecurityFilterChain` con `SessionCreationPolicy.STATELESS`, `@EnableMethodSecurity(prePostEnabled = true)` y filtros estrictos por método HTTP y ruta (`/api/inventario/**`, `/api/compras/**`, `/api/usuarios/**`, `/api/pagos/reporte` restringidos a `ROLE_ADMINISTRADOR`). | [`SecurityConfig.java`](../../../backend/src/main/java/com/barberflow/security/SecurityConfig.java) |
| **A02:2021 — Cryptographic Failures** | Posible almacenamiento o exposición de contraseñas débiles/en texto plano o secretos codificados en repositorios. | Hashing adaptativo de contraseñas con `BCryptPasswordEncoder` (strength 10). Firma simétrica HMAC-SHA256 (>= 256 bits) en `JwtTokenProvider` con expiración configurable (`jwt.expiration-hours=8`). Parametrización de `DB_PASSWORD` y `JWT_SECRET` mediante variables de entorno y plantilla `.env.example` excluida de Git (`.gitignore`). | [`SecurityConfig.java`](../../../backend/src/main/java/com/barberflow/security/SecurityConfig.java), [`JwtTokenProvider.java`](../../../backend/src/main/java/com/barberflow/security/JwtTokenProvider.java), [`.env.example`](../../../.env.example) |
| **A03:2021 — Injection** | Riesgo de inyección SQL en consultas dinámicas de agenda, inventario o clientes. | Uso exclusivo de Spring Data JPA con consultas parametrizadas (`@Query` con parámetros nombrados `:profId`, `:inicio`, `:fin`) y validación de entrada con Jakarta Bean Validation (`@Valid`, `@NotNull`, `@NotBlank`). | [`CitaRepository.java`](../../../backend/src/main/java/com/barberflow/repository/CitaRepository.java), [`CitaController.java`](../../../backend/src/main/java/com/barberflow/controller/CitaController.java) |
| **A04:2021 — Insecure Design** | Posibilidad de doble reserva (solapamiento horario) o eliminación de citas ya liquidadas financieramente. | Validación transaccional (`@Transactional`) en `CitaService.crearCita` mediante `findSolapadas` (RN-01) y bloqueo de eliminación si existe pago asociado (`cita.getPago() != null`, RN-09). | [`CitaService.java`](../../../backend/src/main/java/com/barberflow/service/CitaService.java) |
| **A05:2021 — Security Misconfiguration** | Contenedores ejecutándose como `root`; falta de validación de esquema; exposición de trazas internas de Java en errores. | `GlobalExceptionHandler` centraliza respuestas JSON sin exponer stack traces al cliente. `spring.jpa.hibernate.ddl-auto=validate` acompañado de migraciones versionadas en Flyway. Contenedor backend ejecutado con usuario no-root (`barberflow`) sobre JRE 21 Alpine. | [`GlobalExceptionHandler.java`](../../../backend/src/main/java/com/barberflow/exception/GlobalExceptionHandler.java), [`backend/Dockerfile`](../../../backend/Dockerfile) |
| **A07:2021 — Identification and Authentication Failures** | Ausencia de validación de estado de cuenta activa y verificación stateless en cada petición. | `AuthService.login` valida existencia, flag `activo == true` y `passwordEncoder.matches(...)`. `JwtAuthenticationFilter` valida firma y vigencia del JWT en cada solicitud entrante antes de poblar el `SecurityContextHolder`. | [`AuthService.java`](../../../backend/src/main/java/com/barberflow/service/AuthService.java), [`JwtAuthenticationFilter.java`](../../../backend/src/main/java/com/barberflow/security/JwtAuthenticationFilter.java) |

---

## 2. Verificación Automatizada de Seguridad

1. **Pruebas de autorización con `@WebMvcTest` y `MockMvc` (`CitaControllerWebMvcTest`):**
   - Peticiones sin token JWT hacia `/api/citas` son rechazadas con `401 Unauthorized` / `403 Forbidden`.
   - Peticiones con usuario autenticado (`@WithMockUser(roles = "TRABAJADOR")`) acceden correctamente a `/api/citas`.
2. **Observación para endurecimiento en producción (Hardening):**
   - En `SecurityConfig.corsConfigurationSource()`, `allowedOriginPatterns` actualmente permite `"*"` para facilitar pruebas locales; en despliegue productivo debe restringirse al dominio oficial del frontend.
   - En `application.properties`, la propiedad `jwt.secret` cuenta con un valor por defecto para entorno local; en producción debe inyectarse obligatoriamente la variable `JWT_SECRET` desde el gestor de secretos o `.env` seguro.
