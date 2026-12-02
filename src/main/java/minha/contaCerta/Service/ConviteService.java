package minha.contaCerta.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import org.springframework.stereotype.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;

import lombok.extern.slf4j.Slf4j;
import minha.contaCerta.dto.grupos.AceitarConviteResponse;
import minha.contaCerta.dto.grupos.ConviteResponse;
import minha.contaCerta.dto.grupos.GerarConviteRequest;
import minha.contaCerta.enun.ConviteStatusEnun;
import minha.contaCerta.enun.GrupoMembroPapel;
import minha.contaCerta.enun.GrupoStatusEnum;
import minha.contaCerta.exception.BusinessException;
import minha.contaCerta.model.Convite;
import minha.contaCerta.model.Grupo;
import minha.contaCerta.model.GrupoMembro;
import minha.contaCerta.model.User;
import minha.contaCerta.repository.ConviteRepository;
import minha.contaCerta.repository.GrupoMembroReposistory;
import minha.contaCerta.repository.GrupoRepository;
import minha.contaCerta.repository.UserRepository;

@Slf4j 
@Service 
public class ConviteService {
    
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Duration VALIDADE_CONVITE = Duration.ofDays(7);

    private final GrupoRepository grupoRepository;
    private final GrupoMembroReposistory grupoMembroRepository;
    private final UserRepository userRepository;
    private final ConviteRepository conviteRepository;
    private final EmailService emailService;
    private final String frontendUrl;

    public ConviteService(
        GrupoRepository grupoRepository,
        GrupoMembroReposistory grupoMembroReposistory,
        UserRepository userRepository,
        ConviteRepository conviteRepository,
        EmailService emailService,
        @Value("${app.frontend-url}") String frontendUrl
    ) {
        this.grupoRepository = grupoRepository;
        this.grupoMembroRepository = grupoMembroReposistory;
        this.userRepository = userRepository;
        this.conviteRepository = conviteRepository;
        this.emailService = emailService;
        this.frontendUrl = frontendUrl;
    }

    public ConviteResponse gerarConvite(Long idGrupo, String emailSolicitante, GerarConviteRequest request) {
        Grupo grupo = grupoRepository.findById(idGrupo)
            .orElseThrow(() -> new BusinessException("Grupo não encontrado", HttpStatus.NOT_FOUND));

        User solicitante = userRepository.findByEmail(emailSolicitante)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado", HttpStatus.NOT_FOUND));

        GrupoMembro membro = grupoMembroRepository.findByGrupoAndUser(grupo, solicitante)
            .orElseThrow(() -> new BusinessException("Apenas o admistrador pode gerar convites", HttpStatus.FORBIDDEN));

        if (membro.getPapel() != GrupoMembroPapel.ADMIN) {
            throw new BusinessException("Apenas o administrador pode gerar convites", HttpStatus.FORBIDDEN);
        }

        if (grupo.getStatus() != GrupoStatusEnum.ATIVO) {
            throw new BusinessException("Grupo arquivato não aceita novos convites", HttpStatus.CONFLICT);
        }

        boolean enviar = request.enviarPorEmail();
        String destinatario = request.emailDestinatario();
        if (enviar && (destinatario == null || destinatario.isBlank())) {
            throw new BusinessException("Informe o email do destinatário para enviar o convite", HttpStatus.BAD_REQUEST);
        }

        Convite convite = new Convite();
        convite.setCodigo(gerarCodigo());
        convite.setStatus(ConviteStatusEnun.ATIVO);
        convite.setGrupo_id(grupo);
        Convite salvo = conviteRepository.save(convite);

        String link = frontendUrl + "/convite/" + salvo.getCodigo();

        if (enviar) {
            try {
                emailService.enviarConvite(destinatario, solicitante.getNome(), grupo.getNome(), link);
            } catch (MailException e) {
                log.warn("Falha ao enviar convite por email para o grupo {}", idGrupo, e);
            }
        }

        return new ConviteResponse(salvo.getId(), salvo.getCodigo(), link, salvo.getStatus());
    }

    public AceitarConviteResponse aceitarConvite(String codigo, String emailUsuario) {
        Convite convite = conviteRepository.findByCodigo(codigo)
            .orElseThrow(() -> new BusinessException("Convite não encontrado", HttpStatus.NOT_FOUND));

        User user = userRepository.findByEmail(emailUsuario)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado", HttpStatus.NOT_FOUND));

        Grupo grupo = convite.getGrupo_id();

        if (grupoMembroRepository.existsByGrupoAndUser(grupo, user)) {
            return respostaJaMembro(grupo);
        }

        boolean expirado = convite.getDataCriacao().plus(VALIDADE_CONVITE).isBefore(Instant.now());
        if (convite.getStatus() != ConviteStatusEnun.ATIVO || expirado) {
            throw new BusinessException("Convite expirado ou inválido", HttpStatus.GONE);
        }

        if (grupo.getStatus() != GrupoStatusEnum.ATIVO) {
            throw new BusinessException("Grupo arquivado não aceita novos membros", HttpStatus.CONFLICT);
        }
        
        GrupoMembro membro = new GrupoMembro();
        membro.setGrupo(grupo);
        membro.setUser(user);
        membro.setPapel(GrupoMembroPapel.MEMBRO);
        membro.setDataEntrada(Instant.now());

        try {
            grupoMembroRepository.save(membro);
        } catch (DataIntegrityViolationException e) {
            //dois pedidos simultâneos, o outro ganhou a corrida
            if (grupoMembroRepository.existsByGrupoAndUser(grupo, user)) {
                return respostaJaMembro(grupo);
            }
            throw e;
        }

        return new AceitarConviteResponse(grupo.getId(), grupo.getNome(), "Você agora já faz parte deste grupo.");
    }
    

    private AceitarConviteResponse respostaJaMembro(Grupo grupo) {
        return new AceitarConviteResponse(grupo.getId(), grupo.getNome(), "Você já faz parte deste grupo.");
    }

    private String gerarCodigo() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
 }

