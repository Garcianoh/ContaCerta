package minha.contaCerta.repository;

import minha.contaCerta.model.Despesa;
import minha.contaCerta.model.Grupo;
import minha.contaCerta.model.User;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import io.lettuce.core.dynamic.annotation.Param;

public interface DespesaRepository extends JpaRepository<Despesa, Long> {
    
    @Query("SELECT COALESCE(SUM(d.valorTotal), 0) FROM Despesa d WHERE d.grupo = :grupo AND d.user = :user")
    BigDecimal somaPagoPorUsuarioNoGrupo(@Param("grupo") Grupo grupo, @Param("user") User user);

    List<Despesa> findByGrupo(Grupo grupo);
}
