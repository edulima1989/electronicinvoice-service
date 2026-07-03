package org.ups.electronicinvoice.application.port.out;

import java.util.Optional;
import org.ups.electronicinvoice.domain.model.Producto;

public interface BuscarProductoPort {

  Optional<Producto> buscarPorId(Long productoId);
}
