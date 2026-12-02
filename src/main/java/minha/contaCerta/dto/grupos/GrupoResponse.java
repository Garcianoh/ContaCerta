package minha.contaCerta.dto.grupos;

import minha.contaCerta.enun.GrupoStatusEnum;

public record GrupoResponse(
    Long id,
    String nome,
    GrupoStatusEnum status
) {}
