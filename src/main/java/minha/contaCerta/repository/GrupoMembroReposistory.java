package minha.contaCerta.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import minha.contaCerta.model.Grupo;
import minha.contaCerta.model.GrupoMembro;
import minha.contaCerta.model.User;

public interface GrupoMembroReposistory extends JpaRepository<GrupoMembro, Long> {
    List<GrupoMembro> findByUser(User user);
    List<GrupoMembro> findByGrupo(Grupo grupo);
    boolean existsByGrupoAndUser(Grupo grupo, User user);
    Optional<GrupoMembro> findByGrupoAndUser(Grupo grupo, User user);
}
