package com.huertos.repository;

import com.huertos.model.Siembra;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface SiembraRepository extends JpaRepository<Siembra, Long> {

    List<Siembra> findBySubhuertoIdOrderByFechaSiembraDesc(Long subhuertoId);

    List<Siembra> findBySubhuertoHuertoComunidadIdOrderByFechaSiembraDescIdDesc(Long comunidadId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Siembra> findByIdAndSubhuertoHuertoComunidadId(Long id, Long comunidadId);
}

