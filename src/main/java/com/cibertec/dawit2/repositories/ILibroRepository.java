package com.cibertec.dawit2.repositories;

import com.cibertec.dawit2.models.LibroEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ILibroRepository extends JpaRepository<LibroEntity, Long> {

    @Query("select l.id from LibroEntity l where l.isbn = :isbn")
    Optional<Long> buscarIdPorIsbn(@Param("isbn") String isbn);

    @Query(value = "select * from libros where id = :id for update", nativeQuery = true)
    Optional<LibroEntity> buscarParaModificar(@Param("id") Long id);
}
