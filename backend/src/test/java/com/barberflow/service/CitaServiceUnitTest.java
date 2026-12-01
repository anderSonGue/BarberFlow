package com.barberflow.service;

import com.barberflow.domain.entity.Cita;
import com.barberflow.domain.entity.Cliente;
import com.barberflow.domain.entity.Pago;
import com.barberflow.domain.entity.Profesional;
import com.barberflow.domain.entity.Servicio;
import com.barberflow.domain.enums.EstadoCita;
import com.barberflow.dto.request.CrearCitaRequest;
import com.barberflow.exception.BusinessException;
import com.barberflow.repository.CitaRepository;
import com.barberflow.repository.ClienteRepository;
import com.barberflow.repository.ProfesionalRepository;
import com.barberflow.repository.ServicioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaServiceUnitTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private ProfesionalRepository profesionalRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ServicioRepository servicioRepository;

    @InjectMocks
    private CitaService citaService;

    @Test
    @DisplayName("Unit 1 (AAA): Creación de cita válida registra en estado PROGRAMADA")
    void testCrearCitaValidaExitoso() {
        // Arrange
        String fecha = LocalDate.now().plusDays(2).toString();
        CrearCitaRequest req = new CrearCitaRequest();
        req.setClienteNombre("Carlos Ramírez");
        req.setClienteTelefono("3001234567");
        req.setProfesionalId(1);
        req.setServicioIds(List.of(1));
        req.setFecha(fecha);
        req.setHora("10:00");

        Profesional profesional = new Profesional();
        profesional.setId(1);
        profesional.setNombre("Andrés Rojas");
        profesional.setActivo(true);

        Servicio servicio = new Servicio();
        servicio.setId(1);
        servicio.setNombre("Corte clásico");
        servicio.setDuracionMin(45);
        servicio.setPrecio(new BigDecimal("25000.00"));
        servicio.setActivo(true);

        Cliente cliente = new Cliente("Carlos Ramírez", "3001234567", null, null);
        cliente.setId(10);

        when(profesionalRepository.findById(1)).thenReturn(Optional.of(profesional));
        when(servicioRepository.findAllById(List.of(1))).thenReturn(List.of(servicio));
        when(clienteRepository.findByNombreIgnoreCase("Carlos Ramírez")).thenReturn(Optional.of(cliente));
        when(citaRepository.findSolapadas(eq(1), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(List.of());

        Cita citaSimulada = new Cita();
        citaSimulada.setId(100);
        citaSimulada.setEstado(EstadoCita.PROGRAMADA);
        citaSimulada.setCliente(cliente);
        citaSimulada.setProfesional(profesional);
        when(citaRepository.save(any(Cita.class))).thenReturn(citaSimulada);

        // Act
        Cita resultado = citaService.crearCita(req);

        // Assert
        assertNotNull(resultado);
        assertEquals(EstadoCita.PROGRAMADA, resultado.getEstado());
        verify(citaRepository, times(2)).save(any(Cita.class));
    }

    @Test
    @DisplayName("Unit 2 (AAA): Rechazo de cita por solapamiento de horario (RN-01)")
    void testRechazoPorSolapamientoHorario() {
        // Arrange
        String fecha = LocalDate.now().plusDays(2).toString();
        CrearCitaRequest req = new CrearCitaRequest();
        req.setClienteNombre("Mateo Gómez");
        req.setProfesionalId(1);
        req.setServicioIds(List.of(1));
        req.setFecha(fecha);
        req.setHora("10:00");

        Profesional profesional = new Profesional();
        profesional.setId(1);
        profesional.setActivo(true);

        Servicio servicio = new Servicio();
        servicio.setId(1);
        servicio.setDuracionMin(45);
        servicio.setPrecio(new BigDecimal("25000.00"));
        servicio.setActivo(true);

        when(profesionalRepository.findById(1)).thenReturn(Optional.of(profesional));
        when(servicioRepository.findAllById(List.of(1))).thenReturn(List.of(servicio));
        when(citaRepository.findSolapadas(eq(1), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(List.of(new Cita()));

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () -> citaService.crearCita(req));
        assertTrue(ex.getMessage().contains("ya está ocupada"));
        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    @DisplayName("Unit 3 (AAA): No permite eliminar una cita con pago liquidado (RN-09)")
    void testEliminarCitaConPagoLanzaExcepcion() {
        // Arrange
        Cita cita = new Cita();
        cita.setId(50);
        cita.setPago(new Pago());

        when(citaRepository.findById(50)).thenReturn(Optional.of(cita));

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () -> citaService.eliminarCita(50));
        assertTrue(ex.getMessage().contains("pago liquidado"));
        verify(citaRepository, never()).delete(any(Cita.class));
    }
}
