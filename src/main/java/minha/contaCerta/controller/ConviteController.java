package minha.contaCerta.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import minha.contaCerta.Service.ConviteService;
import minha.contaCerta.dto.grupos.AceitarConviteResponse;
import minha.contaCerta.dto.grupos.ConviteResponse;
import minha.contaCerta.dto.grupos.GerarConviteRequest;

@RestController 
public class ConviteController {
    
    private final ConviteService conviteService;
    
    public ConviteController(ConviteService conviteService){
        this.conviteService = conviteService;
    }

    @PostMapping("/grupos/{id}/convites")
    public ResponseEntity<ConviteResponse> gerarConvite(
        @PathVariable Long id,
        @Valid @RequestBody GerarConviteRequest request,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(conviteService.gerarConvite(id, userDetails.getUsername(), request));
    }

    @PostMapping("/convites/{codigo}/aceitar")
    public ResponseEntity<AceitarConviteResponse> aceitarConvite(
        @PathVariable String codigo,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(conviteService.aceitarConvite(codigo, userDetails.getUsername()));
    }
}
