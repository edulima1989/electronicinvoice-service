package org.ups.electronicinvoice.infrastructure.adapter.in.rest;

import java.time.ZoneId;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.ups.electronicinvoice.application.port.in.EmitirFacturaCommand;
import org.ups.electronicinvoice.application.port.in.EmitirFacturaUseCase;
import org.ups.electronicinvoice.application.port.in.LineaCommand;
import org.ups.electronicinvoice.domain.model.Cliente;
import org.ups.electronicinvoice.domain.model.Factura;
import org.ups.electronicinvoice.domain.model.LineaFactura;
import org.ups.electronicinvoice.infrastructure.adapter.in.rest.generated.api.FacturasApi;
import org.ups.electronicinvoice.infrastructure.adapter.in.rest.generated.model.ClienteSnapshot;
import org.ups.electronicinvoice.infrastructure.adapter.in.rest.generated.model.EmitirFacturaRequest;
import org.ups.electronicinvoice.infrastructure.adapter.in.rest.generated.model.FacturaResponse;
import org.ups.electronicinvoice.infrastructure.adapter.in.rest.generated.model.LineaRequest;
import org.ups.electronicinvoice.infrastructure.adapter.in.rest.generated.model.LineaResponse;

@RestController
public class FacturaRestAdapter implements FacturasApi {

  private final EmitirFacturaUseCase emitirFacturaUseCase;

  public FacturaRestAdapter(EmitirFacturaUseCase emitirFacturaUseCase) {
    this.emitirFacturaUseCase = emitirFacturaUseCase;
  }

  @Override
  public ResponseEntity<FacturaResponse> emitirFactura(EmitirFacturaRequest emitirFacturaRequest) {
    EmitirFacturaCommand command = toCommand(emitirFacturaRequest);
    Factura factura = emitirFacturaUseCase.emitir(command);
    return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(factura));
  }

  @Override
  public ResponseEntity<FacturaResponse> obtenerFactura(Long id) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  private EmitirFacturaCommand toCommand(EmitirFacturaRequest request) {
    List<LineaCommand> lineas = request.getLineas().stream()
        .map(this::toLineaCommand)
        .toList();
    return new EmitirFacturaCommand(request.getClienteId(), lineas);
  }

  private LineaCommand toLineaCommand(LineaRequest lineaRequest) {
    return new LineaCommand(lineaRequest.getProductoId(), lineaRequest.getCantidad());
  }

  private FacturaResponse toResponse(Factura factura) {
    FacturaResponse response = new FacturaResponse()
        .id(factura.getId())
        .numero(factura.getNumero())
        .fechaEmision(factura.getFechaEmision().atZone(ZoneId.systemDefault()).toOffsetDateTime())
        .cliente(toClienteSnapshot(factura.getCliente()))
        .baseImponible(factura.getBaseImponible())
        .tasaIva(factura.getTasaIva())
        .iva(factura.getIva())
        .total(factura.getTotal());
    factura.getLineas().forEach(linea -> response.addLineasItem(toLineaResponse(linea)));
    return response;
  }

  private ClienteSnapshot toClienteSnapshot(Cliente cliente) {
    return new ClienteSnapshot()
        .id(cliente.getId())
        .nombre(cliente.getNombre())
        .identificacionFiscal(cliente.getIdentificacionFiscal())
        .direccion(cliente.getDireccion());
  }

  private LineaResponse toLineaResponse(LineaFactura linea) {
    return new LineaResponse()
        .productoId(linea.getProductoId())
        .descripcionProducto(linea.getDescripcionProducto())
        .cantidad(linea.getCantidad())
        .precioUnitario(linea.getPrecioUnitario())
        .descuentoAplicado(linea.getDescuentoAplicado())
        .subtotal(linea.getSubtotal());
  }
}
