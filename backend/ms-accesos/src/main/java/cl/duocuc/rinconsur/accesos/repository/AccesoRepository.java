package cl.duocuc.rinconsur.accesos.repository;

import cl.duocuc.rinconsur.accesos.model.Acceso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a datos de "conteo_accesos".
 * Spring Data genera el SQL a partir del NOMBRE del método (query methods).
 */
@Repository
public interface AccesoRepository extends JpaRepository<Acceso, Long> {

    /** SELECT * FROM conteo_accesos ORDER BY fecha_registro DESC */
    List<Acceso> findAllByOrderByTimestampDesc();

    /** Filtra por tipo de cliente (comprador / tránsito). */
    List<Acceso> findByEsCompradorOrderByTimestampDesc(Boolean esComprador);

    long countByEsComprador(Boolean esComprador);

    long countByAccesoId(Integer accesoId);

    long countByAccesoIdAndEsComprador(Integer accesoId, Boolean esComprador);
    Optional<Acceso> findByCodigoCliente(String codigoCliente);
    List<Acceso> findByTimestampGreaterThanEqual(Long desde);
    List<Acceso> findByAccesoIdAndTimestampGreaterThanEqual(Integer accesoId, Long desde);
}
