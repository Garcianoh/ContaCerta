package minha.contaCerta.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import minha.contaCerta.dto.grupos.CriarGrupoRequest;
import minha.contaCerta.dto.grupos.GrupoListResponse;
import minha.contaCerta.dto.grupos.GrupoResponse;
import minha.contaCerta.dto.grupos.GrupoStatusResponse;
import minha.contaCerta.dto.grupos.MembroResponse;
import minha.contaCerta.enun.GrupoMembroPapel;
import minha.contaCerta.enun.GrupoStatusEnum;
import minha.contaCerta.enun.TransferenciaStatusEnun;
import minha.contaCerta.exception.BusinessException;
import minha.contaCerta.model.Grupo;
import minha.contaCerta.model.GrupoMembro;
import minha.contaCerta.model.User;
import minha.contaCerta.repository.GrupoRepository;
import minha.contaCerta.repository.TransferenciaRepository;
import minha.contaCerta.repository.UserRepository;
import minha.contaCerta.repository.DespesaRepository;
import minha.contaCerta.repository.DivisaoDespesaRepository;
import minha.contaCerta.repository.GrupoMembroReposistory;

@Service
public class GrupoService {

    private final GrupoRepository grupoRepository;
    private final GrupoMembroReposistory grupoMembroRepository;
    private final UserRepository userRepository;
    private final DespesaRepository despesaRepository;
    private final DivisaoDespesaRepository divisaoDespesaRepository;
    private final TransferenciaRepository transferenciaRepository;

    public GrupoService(GrupoRepository grupoRepository,
                        GrupoMembroReposistory grupoMembroRepository,
                        UserRepository userRepository,
                        DespesaRepository despesaRepository,
                        DivisaoDespesaRepository divisaoDespesaRepository,
                        TransferenciaRepository transferenciaRepository
                    ) {
        this.grupoRepository = grupoRepository;
        this.grupoMembroRepository = grupoMembroRepository;
        this.userRepository = userRepository;
        this.despesaRepository = despesaRepository;
        this.divisaoDespesaRepository = divisaoDespesaRepository;
        this.transferenciaRepository = transferenciaRepository;
        }

    @Transactional
    public GrupoResponse criarGrupo(CriarGrupoRequest request, String emailCriador) {
        User criador = userRepository.findByEmail(emailCriador)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado", HttpStatus.NOT_FOUND));

        Grupo grupo = new Grupo();
        grupo.setNome(request.nome());
        grupo.setStatus(GrupoStatusEnum.ATIVO);
        Grupo salvo = grupoRepository.save(grupo);

        GrupoMembro membro = new GrupoMembro();
        membro.setGrupo(salvo);
        membro.setUser(criador);
        membro.setPapel(GrupoMembroPapel.ADMIN);
        membro.setDataEntrada(Instant.now());
        grupoMembroRepository.save(membro);

        return new GrupoResponse(salvo.getId(), salvo.getNome(), salvo.getStatus());
    }

    @Transactional(readOnly = true)
    public List<GrupoListResponse> listarGruposDoUsuario(String email){
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado", HttpStatus.NOT_FOUND));

        return grupoMembroRepository.findByUser(user).stream()
            .map(membro -> {
                Grupo grupo = membro.getGrupo();
                return new GrupoListResponse(
                    grupo.getId(), 
                    grupo.getNome(), 
                    grupo.getStatus(), 
                    calcularSaldoNoGrupo(grupo, user)
                );
            })
            .toList();
    }

    @Transactional (readOnly = true)
    public List<MembroResponse> visualizarMembros(Long idGrupo, String emailSolicitante) {
        User solicitante = userRepository.findByEmail(emailSolicitante)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado", HttpStatus.NOT_FOUND));

        Grupo grupo = grupoRepository.findById(idGrupo)
            .orElseThrow(() -> new BusinessException("Grupo não encontrado", HttpStatus.NOT_FOUND));

        if (!grupoMembroRepository.existsByGrupoAndUser(grupo, solicitante)) {
            throw new BusinessException("Você não pertence a este grupo", HttpStatus.FORBIDDEN);
        }

        return grupoMembroRepository.findByGrupo(grupo).stream()
            .map(m -> new MembroResponse(
                m.getUser().getId(),
                m.getUser().getNome(),
                m.getPapel()
            ))
            .toList();
    }

    @Transactional 
    public void removerMembro(Long idGrupo, Long idUser, String emailSolicitante) {
        Grupo grupo = grupoRepository.findById(idGrupo)
            .orElseThrow(() -> new BusinessException("Grupo não encontrado", HttpStatus.NOT_FOUND));

        User solicitante = userRepository.findByEmail(emailSolicitante)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado", HttpStatus.NOT_FOUND));

        exigirAdmin(grupo, solicitante);

        User alvo = userRepository.findById(idUser)
            .orElseThrow(() -> new BusinessException("Membro não encontrado", HttpStatus.NOT_FOUND));

        GrupoMembro membro = grupoMembroRepository.findByGrupoAndUser(grupo, alvo)
            .orElseThrow(() -> new BusinessException("Membro não encontrado", HttpStatus.NOT_FOUND));

        if (grupo.getStatus() != GrupoStatusEnum.ATIVO) {
            throw new BusinessException("Grupo arquivado não permite remover membros", HttpStatus.CONFLICT);
        }

        if (membro.getPapel() == GrupoMembroPapel.ADMIN) {
            throw new BusinessException("O admistrador não pode ser removido do grupo", HttpStatus.CONFLICT);
        }

        if (calcularSaldoNoGrupo(grupo, alvo).compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessException("Membro possui pendentes no grupo", HttpStatus.CONFLICT);
        }

        grupoMembroRepository.delete(membro);
    }


    @Transactional 
    public GrupoStatusResponse arquivarGrupo(Long idGrupo, String emailSolicitante) {
        Grupo grupo = grupoRepository.findById(idGrupo)
            .orElseThrow(() -> new BusinessException("Grupo não encontrado", HttpStatus.NOT_FOUND));
        User solicitante = userRepository.findByEmail(emailSolicitante)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado", HttpStatus.NOT_FOUND));

        exigirAdmin(grupo, solicitante);

        if (grupo.getStatus() == GrupoStatusEnum.ARQUIVADO) {
            return new GrupoStatusResponse(grupo.getId(), grupo.getStatus());
        }

        boolean temPendentes = transferenciaRepository.existsByGrupoAndStatusIn(
            grupo,
            List.of(TransferenciaStatusEnun.PENDENTE, TransferenciaStatusEnun.AGUARDANDO_CONFIRMACAO_CREDOR));
        if (temPendentes) {
            throw new BusinessException("Existem transferências pendentes não pagas", HttpStatus.CONFLICT);
        }

        grupo.setStatus(GrupoStatusEnum.ARQUIVADO);
        grupoRepository.save(grupo);

        return new GrupoStatusResponse(grupo.getId(), grupo.getStatus());
    }

    private void exigirAdmin(Grupo grupo, User user) {
        GrupoMembro membro = grupoMembroRepository.findByGrupoAndUser(grupo, user)
            .orElseThrow(() -> new BusinessException("Apenas o admistrador pode fazer isto", HttpStatus.FORBIDDEN));
        if (membro.getPapel() != GrupoMembroPapel.ADMIN) {
            throw new BusinessException("Apenas o admistrador pode fazer isso", HttpStatus.FORBIDDEN);
        }
    }

    private BigDecimal calcularSaldoNoGrupo(Grupo grupo, User user) {
        BigDecimal totalPago = despesaRepository.somaPagoPorUsuarioNoGrupo(grupo, user);
        BigDecimal totalDevido = divisaoDespesaRepository.somaDevidoPorUsuarioNoGrupo(grupo, user);
        return totalPago.subtract(totalDevido);
    }

}