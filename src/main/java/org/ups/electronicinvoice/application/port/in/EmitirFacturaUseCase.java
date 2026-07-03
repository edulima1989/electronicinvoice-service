package org.ups.electronicinvoice.application.port.in;

import org.ups.electronicinvoice.domain.model.Factura;

public interface EmitirFacturaUseCase {

  Factura emitir(EmitirFacturaCommand command);
}
