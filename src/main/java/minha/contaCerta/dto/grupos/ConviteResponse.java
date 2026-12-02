package minha.contaCerta.dto.grupos;

import minha.contaCerta.enun.ConviteStatusEnun;

public record ConviteResponse(
    Long idConvite,
    String codigo,
    String link,
    ConviteStatusEnun status
) {}
