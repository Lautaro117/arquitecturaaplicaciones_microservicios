package com.uade.notacredito.application.usecase;

import com.uade.notacredito.application.port.in.NotaCreditoUseCase;
import com.uade.notacredito.application.port.out.NotaCreditoPersistencePort;
import com.uade.notacredito.model.NotaCredito;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NotaCreditoUseCaseImpl implements NotaCreditoUseCase {

    private final NotaCreditoPersistencePort persistencePort;

    public NotaCreditoUseCaseImpl(NotaCreditoPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }

    @Override
    public NotaCredito create(NotaCredito notaCredito) {
        // id lo gestiona H2; el controller sigue seteándolo a null como ya estaba
        return persistencePort.save(notaCredito);
    }

    @Override
    public List<NotaCredito> list() {
        return persistencePort.findAll();
    }

    @Override
    public Optional<NotaCredito> getById(Long id) {
        return persistencePort.findById(id);
    }

    @Override
    public Optional<NotaCredito> update(Long id, NotaCredito notaCredito) {
        return persistencePort.update(id, notaCredito);
    }

    @Override
    public boolean delete(Long id) {
        if (!persistencePort.existsById(id)) {
            return false;
        }
        persistencePort.deleteById(id);
        return true;
    }
}

