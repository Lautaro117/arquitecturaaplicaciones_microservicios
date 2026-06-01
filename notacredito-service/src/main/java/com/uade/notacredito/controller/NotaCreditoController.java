package com.uade.notacredito.controller;

import com.uade.notacredito.model.NotaCredito;
import com.uade.notacredito.application.port.in.NotaCreditoUseCase;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notas-credito")
public class NotaCreditoController {

    private final NotaCreditoUseCase useCase;

    public NotaCreditoController(NotaCreditoUseCase useCase) {
        this.useCase = useCase;
    }


    @PostMapping
    public ResponseEntity<NotaCredito> create(@Valid @RequestBody NotaCredito notaCredito) {
        notaCredito.setId(null);
        NotaCredito saved = useCase.create(notaCredito);
        return ResponseEntity.status(201).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<NotaCredito>> list() {
        return ResponseEntity.ok(useCase.list());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotaCredito> getById(@PathVariable Long id) {
        return useCase.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotaCredito> update(@PathVariable Long id, @Valid @RequestBody NotaCredito notaCredito) {
        return useCase.update(id, notaCredito)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean deleted = useCase.delete(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

}

