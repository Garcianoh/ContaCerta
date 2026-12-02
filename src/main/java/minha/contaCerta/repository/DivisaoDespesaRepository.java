package minha.contaCerta.repository;

import java.math.BigDecimal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import io.lettuce.core.dynamic.annotation.Param;
import minha.contaCerta.model.DivisaoDespesa;
import minha.contaCerta.model.Grupo;
import minha.contaCerta.model.User;

public interface DivisaoDespesaRepository extends JpaRepository<DivisaoDespesa, Long> {
    @Query("SELECT COALESCE(SUM(dd.valorDevido), 0) FROM DivisaoDespesa dd WHERE dd.despesa.grupo = :grupo AND dd.user = :user")
    BigDecimal somaDevidoPorUsuarioNoGrupo(@Param("grupo") Grupo grupo, @Param("user") User user);
}
