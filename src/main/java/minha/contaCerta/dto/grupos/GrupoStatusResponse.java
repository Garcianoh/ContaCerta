package minha.contaCerta.dto.grupos;

import minha.contaCerta.enun.GrupoStatusEnum;

public record GrupoStatusResponse(
    Long idGrupo,
    GrupoStatusEnum status
) {}
