package com.huertos.repository;

import com.huertos.model.ForoMensaje;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ForoMensajeRepository extends JpaRepository<ForoMensaje, Long> {

    @EntityGraph(attributePaths = "autor")
    List<ForoMensaje> findByHiloIdAndOcultoFalseOrderByCreadoEnAscIdAsc(Long hiloId);

    @Query("""
            SELECT m.hilo.id, COUNT(m) FROM ForoMensaje m
            WHERE m.hilo.id IN :hiloIds AND m.oculto = false
            GROUP BY m.hilo.id
            """)
    List<Object[]> contarVisiblesPorHiloIds(@Param("hiloIds") List<Long> hiloIds);
}
