package org.ups.electronicinvoice.application.port.out;

import java.util.Optional;
import org.ups.electronicinvoice.domain.model.Cliente;

public interface BuscarClientePort {

  Optional<Cliente> buscarPorId(Long clienteId);
}
