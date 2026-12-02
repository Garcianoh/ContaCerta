package minha.contaCerta.dto.grupos;

import minha.contaCerta.enun.GrupoMembroPapel;

public record MembroResponse(
    Long idUser,
    String nome,
    GrupoMembroPapel papel
) {}
