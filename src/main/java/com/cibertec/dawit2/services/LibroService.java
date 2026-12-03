package com.cibertec.dawit2.services;

import com.cibertec.dawit2.models.LibroEntity;
import com.cibertec.dawit2.models.LibroRequest;
import com.cibertec.dawit2.models.LibroResponse;
import com.cibertec.dawit2.repositories.ILibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LibroService implements ILibroService {

    private final ILibroRepository libroRepository;

    @Override
    @Transactional
    public LibroResponse crearLibro(LibroRequest datos) {
        validarIsbnDisponible(datos.getIsbn(), null);

        LibroEntity libro = LibroEntity.builder()
                .titulo(datos.getTitulo())
                .autor(datos.getAutor())
                .isbn(datos.getIsbn())
                .stock(datos.getStock())
                .build();

        return convertirRespuesta(libroRepository.save(libro));
    }

    @Override
    public List<LibroResponse> listarLibros() {
        return libroRepository.findAll(Sort.by("id"))
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Override
    public LibroResponse buscarLibro(Long id) {
        LibroEntity libro = libroRepository.findById(id)
                .orElseThrow(() -> libroNoEncontrado(id));

        return convertirRespuesta(libro);
    }

    @Override
    @Transactional
    public LibroResponse actualizarLibro(Long id, LibroRequest datos) {
        LibroEntity libro = obtenerParaModificar(id);
        validarIsbnDisponible(datos.getIsbn(), id);

        libro.setTitulo(datos.getTitulo());
        libro.setAutor(datos.getAutor());
        libro.setIsbn(datos.getIsbn());
        libro.setStock(datos.getStock());

        return convertirRespuesta(libro);
    }

    @Override
    @Transactional
    public void eliminarLibro(Long id) {
        libroRepository.delete(obtenerParaModificar(id));
    }

    @Override
    @Transactional
    public LibroResponse reservarLibro(Long id, int cantidad) {
        LibroEntity libro = obtenerParaModificar(id);

        if (libro.getStock() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El libro no tiene stock disponible.");
        }

        if (cantidad > libro.getStock()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "Stock insuficiente. Ejemplares disponibles: " + libro.getStock() + ".");
        }

        libro.setStock(libro.getStock() - cantidad);
        return convertirRespuesta(libro);
    }

    private LibroEntity obtenerParaModificar(Long id) {
        return libroRepository.buscarParaModificar(id)
                .orElseThrow(() -> libroNoEncontrado(id));
    }

    private void validarIsbnDisponible(String isbn, Long id) {
        boolean ocupado = libroRepository.buscarIdPorIsbn(isbn)
                .filter(idRegistrado -> !idRegistrado.equals(id))
                .isPresent();

        if (ocupado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El ISBN ya está registrado.");
        }
    }

    private ResponseStatusException libroNoEncontrado(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el libro con ID " + id + ".");
    }

    private LibroResponse convertirRespuesta(LibroEntity libro) {
        return LibroResponse.builder()
                .id(libro.getId())
                .titulo(libro.getTitulo())
                .autor(libro.getAutor())
                .isbn(libro.getIsbn())
                .stock(libro.getStock())
                .build();
    }
}
