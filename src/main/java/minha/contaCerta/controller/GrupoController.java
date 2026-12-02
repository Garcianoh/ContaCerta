package minha.contaCerta.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import minha.contaCerta.Service.GrupoService;
import minha.contaCerta.dto.grupos.CriarGrupoRequest;
import minha.contaCerta.dto.grupos.GrupoListResponse;
import minha.contaCerta.dto.grupos.GrupoResponse;
import minha.contaCerta.dto.grupos.GrupoStatusResponse;
import minha.contaCerta.dto.grupos.MembroResponse;

@RestController 
@RequestMapping("/grupos")
public class GrupoController {
    
    private final GrupoService grupoService;

    public GrupoController(GrupoService grupoService) {
        this.grupoService = grupoService;
    }

    @PostMapping 
    public ResponseEntity<GrupoResponse> criarGrupo (
        @Valid @RequestBody CriarGrupoRequest request,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(grupoService.criarGrupo(request, userDetails.getUsername()));
    }

    @GetMapping 
    public ResponseEntity<List<GrupoListResponse>> listarGruposDoUsuario (
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(grupoService.listarGruposDoUsuario(userDetails.getUsername()));
    }

    @GetMapping("/{id}/membros")
    public ResponseEntity<List<MembroResponse>> visualizarMembros(
        @PathVariable Long id,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(grupoService.visualizarMembros(id, userDetails.getUsername()));
    }

    @DeleteMapping("/{id}/membros/{idUser}")
    public ResponseEntity<Void> removerMembro (
        @PathVariable Long id,
        @PathVariable Long idUser,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        grupoService.removerMembro(id, idUser, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/arquivar")
    public ResponseEntity<GrupoStatusResponse> arquivarGrupo(
        @PathVariable Long id,
        @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(grupoService.arquivarGrupo(id, userDetails.getUsername()));
    }
}
