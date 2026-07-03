package org.ups.electronicinvoice.application.port.out;

import org.ups.electronicinvoice.domain.model.Factura;

public interface GuardarFacturaPort {

  Factura guardar(Factura factura);

  String generarNumeroFactura();
}
