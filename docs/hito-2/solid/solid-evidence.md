# EVIDENCIA Y APLICACIÓN DE PRINCIPIOS SOLID EN BARBERFLOW

## 1. Single Responsibility Principle (SRP) — Responsabilidad Única
- **Clase:** `CitaController` vs. `CitaService` vs. `CitaRepository` vs. `Cita` (Entidad).
- **Aplicación:**
  - `CitaController`: Únicamente gestiona solicitudes y respuestas HTTP, parseo y códigos de estado.
  - `CitaService`: Contiene la lógica de negocio, reglas de solapamiento y transaccionalidad.
  - `CitaRepository`: Acceso a datos mediante Spring Data JPA.
  - `Cita`: Encapsula atributos y transiciones de estado del dominio.

## 2. Open/Closed Principle (OCP) — Abierto para Extensión, Cerrado para Modificación
- **Clase:** `EstadoCita` y `GlobalExceptionHandler`.
- **Aplicación:** Para agregar nuevos manejadores de excepciones o nuevos estados de cita, se extienden métodos anotados con `@ExceptionHandler` sin necesidad de modificar el flujo principal de los controladores ni servicios.

## 3. Liskov Substitution Principle (LSP) — Sustitución de Liskov
- **Clase:** Jerarquía de entidades e interfaces de repositorio.
- **Aplicación:** Todas las interfaces de repositorio extienden `JpaRepository<T, ID>`, permitiendo que cualquier implementación sustituya el contrato base sin romper las operaciones CRUD.

## 4. Interface Segregation Principle (ISP) — Segregación de Interfaces
- **Clase:** Interfaces específicas de persistencia: `CitaRepository`, `InsumoRepository`, `PagoRepository`, `UsuarioRepository`.
- **Aplicación:** En lugar de una interfaz monolítica gigante de persistencia, cada repositorio define únicamente las consultas pertinentes a su agregado de dominio.

## 5. Dependency Inversion Principle (DIP) — Inversión de Dependencias
- **Clase:** `CitaService`, `PagoService`, `AuthService`.
- **Aplicación:** Los servicios no instancian dependencias con `new`; dependen de abstracciones (interfaces como `CitaRepository`, `PasswordEncoder`) inyectadas vía constructor.
