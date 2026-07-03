package org.ups.electronicinvoice.application.port.in;

import java.util.List;

public record EmitirFacturaCommand(Long clienteId, List<LineaCommand> lineas) {
}
