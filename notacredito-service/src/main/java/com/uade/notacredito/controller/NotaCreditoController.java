package com.uade.notacredito.controller;

import com.uade.notacredito.model.NotaCredito;
import com.uade.notacredito.service.NotaCreditoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notas-credito")
public class NotaCreditoController {

    private final NotaCreditoService service;

    public NotaCreditoController(NotaCreditoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<NotaCredito> create(@Valid @RequestBody NotaCredito notaCredito) {
        notaCredito.setId(null);
        NotaCredito saved = service.save(notaCredito);
        return ResponseEntity.status(201).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<NotaCredito>> list() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotaCredito> getById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotaCredito> update(@PathVariable Long id, @Valid @RequestBody NotaCredito notaCredito) {
        return service.update(id, notaCredito)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (service.existsById(id)) {
            service.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}

