package org.ups.electronicinvoice.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.ups.electronicinvoice.application.port.in.EmitirFacturaCommand;
import org.ups.electronicinvoice.application.port.in.LineaCommand;
import org.ups.electronicinvoice.application.port.out.BuscarClientePort;
import org.ups.electronicinvoice.application.port.out.BuscarProductoPort;
import org.ups.electronicinvoice.application.port.out.GuardarFacturaPort;
import org.ups.electronicinvoice.domain.exception.ClienteNoEncontradoException;
import org.ups.electronicinvoice.domain.exception.ProductoNoEncontradoException;
import org.ups.electronicinvoice.domain.model.Cliente;
import org.ups.electronicinvoice.domain.model.Descuento;
import org.ups.electronicinvoice.domain.model.DescuentoTipo;
import org.ups.electronicinvoice.domain.model.Factura;
import org.ups.electronicinvoice.domain.model.Producto;

@ExtendWith(MockitoExtension.class)
class EmitirFacturaServiceTest {

  @Mock
  private BuscarClientePort buscarClientePort;

  @Mock
  private BuscarProductoPort buscarProductoPort;

  @Mock
  private GuardarFacturaPort guardarFacturaPort;

  private EmitirFacturaService service;

  @BeforeEach
  void setUp() {
    service = new EmitirFacturaService(buscarClientePort, buscarProductoPort, guardarFacturaPort, new BigDecimal("0.15"));
  }

  @Test
  @DisplayName("Dado cliente y producto validos, cuando emitir, entonces busca cliente y guarda la factura")
  void emiteFacturaConDatosValidos() {
    Cliente cliente = new Cliente(1L, "Empresa XYZ S.A.", "1790012345001", "Av. Principal 123, Quito");
    Descuento descuento = new Descuento(1L, DescuentoTipo.PORCENTAJE, new BigDecimal("16"),
        LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
    Producto producto = new Producto(10L, "Laptop Dell XPS 15", new BigDecimal("50.00"), descuento);

    when(buscarClientePort.buscarPorId(1L)).thenReturn(Optional.of(cliente));
    when(buscarProductoPort.buscarPorId(10L)).thenReturn(Optional.of(producto));
    when(guardarFacturaPort.generarNumeroFactura()).thenReturn("F-2026-000001");
    when(guardarFacturaPort.guardar(any(Factura.class))).thenAnswer(invocation -> invocation.getArgument(0));

    EmitirFacturaCommand command = new EmitirFacturaCommand(1L, List.of(new LineaCommand(10L, 2)));

    Factura resultado = service.emitir(command);

    verify(buscarClientePort, times(1)).buscarPorId(1L);
    verify(guardarFacturaPort, times(1)).guardar(any(Factura.class));
    assertThat(resultado).isNotNull();
  }

  @Test
  @DisplayName("Dado cliente inexistente, cuando emitir, entonces lanza ClienteNoEncontradoException")
  void lanzaExcepcionSiClienteNoExiste() {
    when(buscarClientePort.buscarPorId(9999L)).thenReturn(Optional.empty());

    EmitirFacturaCommand command = new EmitirFacturaCommand(9999L, List.of(new LineaCommand(10L, 1)));

    assertThatThrownBy(() -> service.emitir(command)).isInstanceOf(ClienteNoEncontradoException.class);
  }

  @Test
  @DisplayName("Dado producto inexistente, cuando emitir, entonces lanza ProductoNoEncontradoException")
  void lanzaExcepcionSiProductoNoExiste() {
    Cliente cliente = new Cliente(1L, "Empresa XYZ S.A.", "1790012345001", "Av. Principal 123, Quito");
    when(buscarClientePort.buscarPorId(1L)).thenReturn(Optional.of(cliente));
    when(buscarProductoPort.buscarPorId(99L)).thenReturn(Optional.empty());

    EmitirFacturaCommand command = new EmitirFacturaCommand(1L, List.of(new LineaCommand(99L, 1)));

    assertThatThrownBy(() -> service.emitir(command)).isInstanceOf(ProductoNoEncontradoException.class);
  }
}
