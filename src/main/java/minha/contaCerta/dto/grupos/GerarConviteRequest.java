package minha.contaCerta.dto.grupos;

import jakarta.validation.constraints.Email;

public record GerarConviteRequest(
    boolean enviarPorEmail,

    @Email (message = "Formato do email inválido!")
    String emailDestinatario
){}
