package com.uade.notacredito.application.port.in;

import com.uade.notacredito.model.NotaCredito;

import java.util.List;
import java.util.Optional;

public interface NotaCreditoUseCase {

    NotaCredito create(NotaCredito notaCredito);

    List<NotaCredito> list();

    Optional<NotaCredito> getById(Long id);

    Optional<NotaCredito> update(Long id, NotaCredito notaCredito);

    boolean delete(Long id);
}

