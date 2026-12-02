package minha.contaCerta.dto.grupos;

import java.math.BigDecimal;

import minha.contaCerta.enun.GrupoStatusEnum;

public record GrupoListResponse(
    Long id,
    String nome,
    GrupoStatusEnum status,
    BigDecimal meuSaldo
) {}
