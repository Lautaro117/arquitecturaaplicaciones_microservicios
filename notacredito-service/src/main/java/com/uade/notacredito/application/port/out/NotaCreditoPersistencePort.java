package com.uade.notacredito.application.port.out;

import com.uade.notacredito.model.NotaCredito;

import java.util.List;
import java.util.Optional;

public interface NotaCreditoPersistencePort {

    NotaCredito save(NotaCredito notaCredito);

    List<NotaCredito> findAll();

    Optional<NotaCredito> findById(Long id);

    Optional<NotaCredito> update(Long id, NotaCredito newData);

    void deleteById(Long id);

    boolean existsById(Long id);
}

