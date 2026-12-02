package minha.contaCerta.dto.grupos;

import jakarta.validation.constraints.NotBlank;

public record CriarGrupoRequest(
    @NotBlank (message = "O nome do grupo é obrigatorio")
    String nome
) {}
