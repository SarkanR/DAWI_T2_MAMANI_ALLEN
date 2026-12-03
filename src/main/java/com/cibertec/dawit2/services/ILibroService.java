package com.cibertec.dawit2.services;

import com.cibertec.dawit2.models.LibroRequest;
import com.cibertec.dawit2.models.LibroResponse;

import java.util.List;

public interface ILibroService {

    LibroResponse crearLibro(LibroRequest libro);

    List<LibroResponse> listarLibros();

    LibroResponse buscarLibro(Long id);

    LibroResponse actualizarLibro(Long id, LibroRequest libro);

    void eliminarLibro(Long id);

    LibroResponse reservarLibro(Long id, int cantidad);
}
