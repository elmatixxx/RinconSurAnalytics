package cl.duocuc.rinconsur.usuarios.repository;

import cl.duocuc.rinconsur.usuarios.model.TipoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Acceso a datos de la tabla "tipo_usuarios". */
@Repository
public interface TipoUsuarioRepository extends JpaRepository<TipoUsuario, Integer> {
    List<TipoUsuario> findAllByOrderByIdAsc();
}
