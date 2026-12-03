package com.cibertec.dawit2.models;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LibroResponse {

    private final Long id;
    private final String titulo;
    private final String autor;
    private final String isbn;
    private final int stock;
}
