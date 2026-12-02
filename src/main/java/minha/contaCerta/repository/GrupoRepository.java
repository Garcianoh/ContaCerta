package minha.contaCerta.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import minha.contaCerta.model.Grupo;

public interface GrupoRepository extends JpaRepository<Grupo, Long> {
}
