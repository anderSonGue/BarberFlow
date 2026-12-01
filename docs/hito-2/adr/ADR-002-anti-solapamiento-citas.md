# ADR-002: Impedir citas superpuestas con validación en el servicio y restricción de exclusión en base de datos

- **Estado:** Aceptado
- **Fecha:** 2026-11-25
- **Decisores:** Equipo BarberFlow

## Contexto y Problema
La regla RN-01 establece que un profesional no puede tener dos citas activas superpuestas. En alta concurrencia, dos clientes pueden solicitar la misma franja horaria simultáneamente (race condition).

## Alternativas Evaluadas
1. **Solo validación en memoria en el Service:** Insegura bajo peticiones concurrentes simultáneas.
2. **Bloqueo Pesimista (Pessimistic Locking `SELECT FOR UPDATE`):** Degrada rendimiento y produce deadlocks.
3. **Validación transaccional en Service + Restricción en Base de Datos (Elegida):** Consulta previa de solapamiento en `CitaService` (`contarSolapamientos`) y control de concurrencia a nivel de persistencia.

## Decisión
Se valida la disponibilidad en el servicio de negocio antes de la inserción y se garantiza la integridad referencial y temporal en la base de datos relacional. Si ocurre colisión, se traduce la excepción a HTTP 409 Conflict.
