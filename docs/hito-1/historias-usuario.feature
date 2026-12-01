# language: es
Característica: Gestión Integral de BarberFlow (Hito 1 - Requisitos y Reglas de Negocio)
  Como cliente, profesional, recepcionista o administrador de BarberFlow
  Quiero disponer de un sistema centralizado de citas, cobros, comisiones e inventario
  Para operar el negocio con disponibilidad en tiempo real, transparencia financiera y trazabilidad.

  # =========================================================================
  # REGLA RN-01 / RF-06 / RF-07: Anti-solapamiento de citas y disponibilidad
  # =========================================================================
  Escenario: Reserva exitosa de una cita dentro del horario disponible
    Dado que el cliente "Carlos Ramírez" ha iniciado sesión en BarberFlow
    Y el barbero "Andrés Rojas" atiende de "08:00" a "18:00"
    Y no tiene ninguna cita agendada el día "2026-12-01" entre "10:00" y "10:45"
    Cuando el cliente solicita reservar el servicio "Corte clásico" con duración de 45 minutos a las "10:00"
    Entonces el sistema registra la cita en estado "PROGRAMADA"
    Y la franja de "10:00" a "10:45" queda bloqueada para otros clientes
    Y se programa la notificación de confirmación para el cliente

  Escenario: Rechazo de reserva por conflicto de horario (Solapamiento RN-01)
    Dado que el barbero "Andrés Rojas" ya tiene una cita activa de "10:00" a "10:45"
    Cuando otro cliente intenta reservar una cita con "Andrés Rojas" a las "10:30"
    Entonces el sistema rechaza la solicitud con un código de conflicto "409"
    Y muestra el mensaje "El profesional ya tiene una cita en esa franja horaria"
    Y la cita no es registrada en la base de datos

  Escenario: Rechazo de reserva en franja fuera de jornada laboral o descanso
    Dado que el barbero "Andrés Rojas" tiene su descanso programado de "12:00" a "13:00"
    Cuando un cliente intenta agendar una cita a las "12:30"
    Entonces el sistema rechaza la reserva indicando "La franja está fuera del horario laboral o en descanso"

  # =========================================================================
  # REGLA RN-02: Duración total de cita como suma de sus servicios
  # =========================================================================
  Escenario: Cálculo automático de la duración acumulada de servicios
    Dado que el cliente selecciona los servicios "Corte degradado" (60 min) y "Arreglo de barba" (30 min)
    Cuando el sistema calcula el tiempo total de la cita
    Entonces la duración asignada es de 90 minutos
    Y la hora de fin calculada es exactamente 90 minutos después de la hora de inicio

  # =========================================================================
  # REGLA RN-03 / RF-08 / RF-16: Finalización de servicio y cobro en caja
  # =========================================================================
  Escenario: Cobro exitoso de una cita en atención
    Dado que la cita del cliente "Carlos Ramírez" se encuentra en estado "EN_ATENCION"
    Y el servicio prestado es "Corte clásico" con tarifa de $ 25.000 COP
    Y no existe ningún pago aprobado registrado para dicha cita
    Cuando la recepción registra el pago con método "EFECTIVO"
    Entonces el sistema registra el pago como "APROBADO"
    Y la cita cambia su estado a "FINALIZADA"
    Y se genera el comprobante de pago con número único

  Escenario: Impedir cobro de cita que no está en atención
    Dado que una cita se encuentra en estado "PROGRAMADA"
    Cuando se intenta procesar el pago directamente
    Entonces el sistema bloquea la transacción con error "Solo se pueden cobrar citas en atención"

  Escenario: Protección contra doble cobro de una misma cita
    Dado que una cita ya tiene un pago registrado en estado "APROBADO"
    Cuando se intenta enviar un segundo cobro para la misma cita
    Entonces el sistema rechaza la operación informando "La cita ya tiene un pago registrado"

  # =========================================================================
  # REGLA RN-04 / RN-05 / RF-09: Cálculo de comisiones y utilidad neta
  # =========================================================================
  Escenario: Cálculo de comisión con descuento de costo de insumos
    Dado un servicio cobrado por un valor de $ 40.000 COP
    Y un consumo real de insumos por costo de $ 4.000 COP
    Y una regla de comisión con 50% para el profesional y 50% para el establecimiento
    Y la regla establece que se descuentan insumos de la base comisionable
    Cuando el sistema procesa la liquidación automática
    Entonces la base comisionable calculada es $ 32.000 COP
    Y la comisión del profesional es exactamente $ 16.000 COP
    Y la ganancia del establecimiento es $ 24.000 COP (incluyendo recuperación de insumos)

  # =========================================================================
  # REGLA RN-06 / RF-10: Control de inventario y bloqueo por insuficiencia
  # =========================================================================
  Escenario: Bloqueo transaccional de cobro por inventario insuficiente
    Dado que el servicio requiere 20 ml de "Gel fijador"
    Y en el inventario solo existen 10 ml disponibles
    Cuando el sistema intenta cerrar el cobro y aplicar el descuento de insumos
    Entonces la transacción es abortada inmediatamente con excepción de stock insuficiente
    Y ningún insumo es descontado
    Y la cita permanece en estado "EN_ATENCION"

  Escenario: Descuento atómico de existencias al cerrar servicio con stock suficiente
    Dado que el insumo "Cuchilla desechable" tiene 50 unidades en existencias
    Cuando se finaliza y cobra un servicio que requiere 1 unidad
    Entonces el inventario queda actualizado con 49 unidades
    Y se genera un registro en el historial de movimientos de inventario con tipo "SALIDA_SERVICIO"

  # =========================================================================
  # SEGURIDAD RBAC: Aislamiento por roles
  # =========================================================================
  Escenario: Trabajador consulta únicamente su propia agenda
    Dado que el usuario autenticado tiene el rol "TRABAJADOR" vinculado al profesional "Andrés Rojas"
    Cuando solicita la lista de citas a través de la API
    Entonces la respuesta contiene únicamente las citas asignadas a "Andrés Rojas"
    Y las citas de otros profesionales quedan excluidas

  Escenario: Rechazo de acceso a módulos administrativos para perfil trabajador
    Dado que el usuario autenticado tiene el rol "TRABAJADOR"
    Cuando intenta enviar una petición a "/api/inventario", "/api/compras" o "/api/historial"
    Entonces el sistema responde con código HTTP "403 Forbidden"
