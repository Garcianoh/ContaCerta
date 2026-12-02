package minha.contaCerta.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import minha.contaCerta.model.Convite;

public interface ConviteRepository extends JpaRepository<Convite, Long> { 
    Optional<Convite> findByCodigo(String codigo);   
} 
