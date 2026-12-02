package minha.contaCerta.Service;

import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;


import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service 
public class EmailService {
    
    private final String REMETENTE = "contacerta68@gmail.com";
    private final String ASSUNTO = "Recuperação de Senha — ContaCerta";

    private final JavaMailSender mailSender;

    public EmailService (JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async 
    public void enviarCodigoRecuperacao(String destinatario, String nome, String codigo) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

            helper.setFrom(REMETENTE);
            helper.setTo(destinatario);
            helper.setSubject(ASSUNTO);
            helper.setText(construirCorpoHtml(nome, codigo), true);

            mailSender.send(mimeMessage);
        } catch (MessagingException e) {
            throw new RuntimeException("Falha ao enviar email de recuperação", e);
        }
    }


    private String construirCorpoHtml (String nome, String codigo) {
        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0; padding:0; background-color:#FFFAFA; font-family:Arial, Helvetica, sans-serif;">
                    <table width="100%%" cellpadding="0" cellspacing="0" style="padding:32px 0;">
                    <tr>
                        <td align="center">
                            <table width="480" cellpadding="0" cellspacing="0" style="background-color:#ffffff; border-radius:10px; overflow:hidden; box-shadow:0 2px 12px rgba(92,74,77,0.10); border-top:4px solid #5C4A4D;">
                                <tr>
                                    <td style="padding:28px 32px 8px;">
                                        <span style="color:#5C4A4D; font-size:19px; font-weight:bold; letter-spacing:0.3px;">ContaCerta</span>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="padding:8px 32px 32px;">
                                        <p style="font-size:16px; color:#5C4A4D; margin:16px 0;">Olá %s,</p>
                                        <p style="font-size:15px; color:#8a7a7d; margin:0 0 24px; line-height:1.6;">
                                            Recebemos um pedido de recuperação de senha para a tua conta.
                                            Usa o código abaixo para continuar:
                                        </p>
                                        <table width="100%%" cellpadding="0" cellspacing="0">
                                            <tr>
                                                <td align="center" style="padding:20px; background-color:#FFF5F6; border-radius:10px;">
                                                    <span style="font-size:30px; font-weight:bold; letter-spacing:8px; color:#5C4A4D;">%s</span>
                                                </td>
                                            </tr>
                                        </table>
                                        <p style="font-size:13px; color:#b3a3a6; margin:24px 0 0; line-height:1.5;">
                                            Válido por <strong style="color:#5C4A4D;">10 minutos</strong>. Se não foste tu, ignora este email com segurança.
                                        </p>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="background-color:#FBECEF; padding:14px; text-align:center;">
                                        <span style="font-size:11px; color:#a08e91;">Conta Certa — Angola, Luanda</span>
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                    </table>
                </body>
                </html>
                """.formatted(nome, codigo);
    }


    @Async
    public void enviarConvite(String destinatario, String nomeConvidante, String nomeGrupo, String link) {
        String html = """
                <!DOCTYPE html>
                <html>
                <body style="margin:0; padding:0; background-color:#FFFAFA; font-family:Arial, Helvetica, sans-serif;">
                    <table width="100%%" cellpadding="0" cellspacing="0" style="padding:32px 0;">
                    <tr>
                        <td align="center">
                            <table width="480" cellpadding="0" cellspacing="0" style="background-color:#ffffff; border-radius:8px; overflow:hidden; box-shadow:0 2px 10px rgba(92,74,77,0.12);">
                                <tr>
                                    <td style="background-color:#5C4A4D; padding:28px; text-align:center;">
                                        <span style="color:#FFFAFA; font-size:22px; font-weight:bold; letter-spacing:0.5px;">ContaCerta</span>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="padding:32px;">
                                        <p style="font-size:16px; color:#5C4A4D; margin:0 0 16px;">Olá,</p>
                                        <p style="font-size:15px; color:#7a6a6d; margin:0 0 24px; line-height:1.5;">
                                            <strong style="color:#5C4A4D;">%s</strong> convidou-te para o grupo
                                            <strong style="color:#5C4A4D;">%s</strong>, para dividirem as despesas de forma simples e justa.
                                        </p>
                                        <table width="100%%" cellpadding="0" cellspacing="0">
                                            <tr>
                                                <td align="center" style="padding:8px 0 16px;">
                                                    <a href="%s" style="display:inline-block; padding:14px 28px; background-color:#5C4A4D; color:#FFFAFA; text-decoration:none; font-size:15px; font-weight:bold; border-radius:8px;">Entrar no grupo</a>
                                                </td>
                                            </tr>
                                        </table>
                                        <p style="font-size:13px; color:#a08e91; margin:16px 0 0; line-height:1.5;">
                                            Se o botão não funcionar, copia este endereço para o navegador:<br>
                                            <span style="color:#5C4A4D; word-break:break-all;">%s</span>
                                        </p>
                                        <p style="font-size:13px; color:#a08e91; margin:16px 0 0; line-height:1.5;">
                                            Se não esperavas este convite, podes ignorar este email com segurança.
                                        </p>
                                    </td>
                                </tr>
                                <tr>
                                    <td style="background-color:#FFF5F6; padding:16px; text-align:center; border-top:1px solid #F8DDE2;">
                                        <span style="font-size:12px; color:#a08e91;">Conta Certa — Angola, Luanda</span>
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                    </table>
                </body>
                </html>
            """.formatted(
                HtmlUtils.htmlEscape(nomeConvidante),
                HtmlUtils.htmlEscape(nomeGrupo),
                HtmlUtils.htmlEscape(link),
                HtmlUtils.htmlEscape(link)
            );

        try {
            MimeMessage mensagem = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensagem, "UTF-8");
            helper.setFrom(REMETENTE);
            helper.setTo(destinatario);
            helper.setSubject("Convite para o grupo " + nomeGrupo + " — ContaCerta");
            helper.setText(html, true);
            mailSender.send(mensagem);
        } catch (MessagingException | MailException e) {
            log.warn("Falha ao enviar convite por email do grupo {}", nomeGrupo, e);
        }
    }
}
