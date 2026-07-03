package org.ups.electronicinvoice.infrastructure.adapter.out.jpa;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@TestPropertySource(properties = "spring.sql.init.mode=never")
@Import(FacturaJpaAdapter.class)
@Sql({"/db/schema.sql", "/db/data.sql"})
class FacturaJpaAdapterConcurrencyIT {

  @Autowired
  private FacturaJpaAdapter adapter;

  @Test
  @DisplayName("Dado 20 llamadas concurrentes a generarNumeroFactura, cuando se recolectan, entonces no hay duplicados (SC-004)")
  void generaNumerosUnicosBajoConcurrencia() throws Exception {
    int hilos = 20;
    ExecutorService executor = Executors.newFixedThreadPool(hilos);
    try {
      List<Callable<String>> tareas = java.util.stream.IntStream.range(0, hilos)
          .<Callable<String>>mapToObj(i -> adapter::generarNumeroFactura)
          .toList();

      List<Future<String>> resultados = executor.invokeAll(tareas);
      List<String> numeros = resultados.stream()
          .map(this::obtenerResultado)
          .toList();

      Set<String> unicos = numeros.stream().collect(Collectors.toSet());

      assertThat(numeros).hasSize(hilos);
      assertThat(unicos).hasSize(hilos);
    } finally {
      executor.shutdown();
    }
  }

  private String obtenerResultado(Future<String> future) {
    try {
      return future.get();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}
