package org.ups.electronicinvoice.application.usecase;

import java.math.BigDecimal;
import java.util.List;
import org.ups.electronicinvoice.application.port.in.EmitirFacturaCommand;
import org.ups.electronicinvoice.application.port.in.EmitirFacturaUseCase;
import org.ups.electronicinvoice.application.port.in.LineaCommand;
import org.ups.electronicinvoice.application.port.out.BuscarClientePort;
import org.ups.electronicinvoice.application.port.out.BuscarProductoPort;
import org.ups.electronicinvoice.application.port.out.GuardarFacturaPort;
import org.ups.electronicinvoice.domain.exception.ClienteNoEncontradoException;
import org.ups.electronicinvoice.domain.exception.ProductoNoEncontradoException;
import org.ups.electronicinvoice.domain.model.Cliente;
import org.ups.electronicinvoice.domain.model.Factura;
import org.ups.electronicinvoice.domain.model.LineaFactura;
import org.ups.electronicinvoice.domain.model.Producto;

public class EmitirFacturaService implements EmitirFacturaUseCase {

  private final BuscarClientePort buscarClientePort;
  private final BuscarProductoPort buscarProductoPort;
  private final GuardarFacturaPort guardarFacturaPort;
  private final BigDecimal tasaIva;

  public EmitirFacturaService(BuscarClientePort buscarClientePort, BuscarProductoPort buscarProductoPort,
      GuardarFacturaPort guardarFacturaPort, BigDecimal tasaIva) {
    this.buscarClientePort = buscarClientePort;
    this.buscarProductoPort = buscarProductoPort;
    this.guardarFacturaPort = guardarFacturaPort;
    this.tasaIva = tasaIva;
  }

  @Override
  public Factura emitir(EmitirFacturaCommand command) {
    Cliente cliente = buscarClientePort.buscarPorId(command.clienteId())
        .orElseThrow(() -> new ClienteNoEncontradoException(
            "No se encontró el cliente con id " + command.clienteId()));

    List<LineaFactura> lineas = command.lineas().stream()
        .map(this::crearLinea)
        .toList();

    String numero = guardarFacturaPort.generarNumeroFactura();
    Factura factura = Factura.emitir(numero, cliente, lineas, tasaIva);
    return guardarFacturaPort.guardar(factura);
  }

  private LineaFactura crearLinea(LineaCommand lineaCommand) {
    Producto producto = buscarProductoPort.buscarPorId(lineaCommand.productoId())
        .orElseThrow(() -> new ProductoNoEncontradoException(
            "No se encontró el producto con id " + lineaCommand.productoId()));
    return LineaFactura.crearDesde(producto, lineaCommand.cantidad());
  }
}
