package com.uade.notacredito.infrastructure.adapter.out.persistence;

import com.uade.notacredito.application.port.out.NotaCreditoPersistencePort;
import com.uade.notacredito.model.NotaCredito;
import com.uade.notacredito.repository.NotaCreditoRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class NotaCreditoPersistenceAdapter implements NotaCreditoPersistencePort {

    private final NotaCreditoRepository repository;

    public NotaCreditoPersistenceAdapter(NotaCreditoRepository repository) {
        this.repository = repository;
    }

    @Override
    public NotaCredito save(NotaCredito notaCredito) {
        return repository.save(notaCredito);
    }

    @Override
    public List<NotaCredito> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<NotaCredito> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<NotaCredito> update(Long id, NotaCredito newData) {
        return repository.findById(id).map(existing -> {
            existing.setNumero(newData.getNumero());
            existing.setMotivo(newData.getMotivo());
            return repository.save(existing);
        });
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return repository.existsById(id);
    }
}

