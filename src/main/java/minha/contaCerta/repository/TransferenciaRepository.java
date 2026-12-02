package minha.contaCerta.repository;

import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;

import minha.contaCerta.enun.TransferenciaStatusEnun;
import minha.contaCerta.model.Grupo;
import minha.contaCerta.model.Transferencia;

public interface TransferenciaRepository extends JpaRepository<Transferencia, Long> {
    boolean existsByGrupoAndStatusIn(Grupo grupo, Collection<TransferenciaStatusEnun> status);
}
