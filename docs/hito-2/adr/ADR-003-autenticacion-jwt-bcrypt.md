# ADR-003: Autenticación con JWT sin estado, contraseñas con BCrypt y control de acceso por roles (RBAC)

- **Estado:** Aceptado
- **Fecha:** 2026-11-25
- **Decisores:** Equipo BarberFlow

## Contexto y Problema
El sistema cuenta con roles diferenciados (`ADMINISTRADOR`, `TRABAJADOR`) y es consumido por una SPA React 18. Debe cumplir RNF-01 (OWASP Top 10, contraseñas seguras, protección de endpoints) y permitir escalamiento horizontal sin sesiones fijas en memoria del servidor.

## Alternativas Evaluadas
1. **Sesiones con cookies `JSESSIONID`:** Requiere replicación de sesiones y mayor complejidad con clientes móviles o desacoplados.
2. **Tokens JWT sin estado (Elegida):** Firma criptográfica HMAC-SHA512 con tiempo de expiración definido y claims de rol, validados por `JwtAuthenticationFilter`.
3. **Autenticación Básica:** Insegura para clientes web modernos.

## Decisión
Se utiliza Spring Security 6 con `JwtAuthenticationFilter`, emisión de tokens JWT tras validar credenciales con `BCryptPasswordEncoder(strength = 10)`, y autorización estricta en `SecurityFilterChain` por roles.
