package com.uade.notacredito.service;

import com.uade.notacredito.application.port.in.NotaCreditoUseCase;
import com.uade.notacredito.application.port.out.NotaCreditoPersistencePort;
import com.uade.notacredito.model.NotaCredito;
import org.springframework.stereotype.Service;



import java.util.List;
import java.util.Optional;

@Service
public class NotaCreditoService {

    private final NotaCreditoPersistencePort persistencePort;

    public NotaCreditoService(NotaCreditoPersistencePort persistencePort) {
        this.persistencePort = persistencePort;
    }




    public NotaCredito save(NotaCredito notaCredito) {
        return persistencePort.save(notaCredito);
    }

    public List<NotaCredito> findAll() {
        return persistencePort.findAll();
    }


    public Optional<NotaCredito> findById(Long id) {
        return persistencePort.findById(id);
    }

    public Optional<NotaCredito> update(Long id, NotaCredito newData) {
        return persistencePort.update(id, newData);
    }

    public void deleteById(Long id) {
        persistencePort.deleteById(id);
    }

    public boolean existsById(Long id) {
        return persistencePort.existsById(id);
    }

}

