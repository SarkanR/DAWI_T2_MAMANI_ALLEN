package com.cibertec.dawit2.controllers;

import com.cibertec.dawit2.models.LibroRequest;
import com.cibertec.dawit2.models.LibroResponse;
import com.cibertec.dawit2.models.ReservaRequest;
import com.cibertec.dawit2.services.ILibroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

    private final ILibroService libroService;

    @PostMapping
    public ResponseEntity<LibroResponse> crearLibro(@Valid @RequestBody LibroRequest datos) {
        LibroResponse libro = libroService.crearLibro(datos);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(libro.getId())
                .toUri();

        return ResponseEntity.created(ubicacion).body(libro);
    }

    @GetMapping
    public ResponseEntity<List<LibroResponse>> listarLibros() {
        return ResponseEntity.ok(libroService.listarLibros());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LibroResponse> buscarLibro(@PathVariable Long id) {
        return ResponseEntity.ok(libroService.buscarLibro(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LibroResponse> actualizarLibro(
            @PathVariable Long id, @Valid @RequestBody LibroRequest datos) {
        return ResponseEntity.ok(libroService.actualizarLibro(id, datos));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarLibro(@PathVariable Long id) {
        libroService.eliminarLibro(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reservas")
    public ResponseEntity<LibroResponse> reservarLibro(
            @PathVariable Long id, @Valid @RequestBody ReservaRequest reserva) {
        return ResponseEntity.ok(libroService.reservarLibro(id, reserva.getCantidad()));
    }
}
