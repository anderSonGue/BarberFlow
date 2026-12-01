# ADR-001: Adoptar un Monolito Modular con capas internas como estilo arquitectónico

- **Estado:** Aceptado
- **Fecha:** 2026-11-25
- **Decisores:** Cristian Johan Guerrero Mejía, Anderson Steven Guerrero Mejía (Equipo BarberFlow)

## Contexto y Problema
BarberFlow integra nueve módulos de negocio (autenticación, citas y disponibilidad, pagos, comisiones, inventario, fidelización, reportes, notificaciones y administración de establecimientos) que comparten datos y deben operar de forma coherente.
El sistema debe cumplir:
- RNF-03: Rendimiento menor a 2 segundos para el 95% de las solicitudes con 200 usuarios concurrentes.
- RNF-07: Operaciones atómicas entre pago, comisión, transacción, inventario y puntos.
- RNF-04: Capacidad de evolucionar y escalar sin requerir reescritura.

## Alternativas Evaluadas
1. **Arquitectura en capas simple:** Rápida de construir pero acopla el dominio a medida que crecen las entidades.
2. **Monolito modular (Elegida):** Unidad desplegable única, llamadas en memoria, transacciones locales ACID estrictas (`@Transactional`), separación por paquetes funcionales.
3. **Microservicios:** Complejidad innecesaria en transacciones distribuidas y orquestación para el volumen actual.

## Decisión
Se adopta un **Monolito Modular** en Spring Boot estructurado en capas limpias (`controller` -> `service` -> `repository` -> `domain` / `entity` -> `dto`).

## Consecuencias
- **Positivas:** Transacciones atómicas locales sin latencia de red, facilidad de prueba con JUnit 5 y despliegue unificado.
- **Negativas:** La observabilidad y aislamiento de fallos exige disciplina en el manejo de excepciones (`@RestControllerAdvice`).
