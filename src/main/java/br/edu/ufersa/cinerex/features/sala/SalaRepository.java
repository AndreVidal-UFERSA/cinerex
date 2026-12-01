package br.edu.ufersa.cinerex.features.sala;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
interface SalaRepository extends JpaRepository<Sala, Long>{
    boolean existsByNumero(Integer numero);

    @Query("SELECT COALESCE(MAX(s.numero), 0) FROM Sala s")
    Integer findMaxNumero();
}
