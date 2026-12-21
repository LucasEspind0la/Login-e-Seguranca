package com.estudo.login.doisfatores;

import com.estudo.login.usuario.Usuario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/** Avisos de seguranca do 2FA. Falha no envio nunca derruba o login. */
@Slf4j
@Component
@RequiredArgsConstructor
public class DoisFatoresEmail {

    private static final String RODAPE =
            "\n\nSe nao foi voce, troque sua senha imediatamente.\n\nEquipe Portao";

    private final JavaMailSender mailSender;

    @Value("${app.email-remetente}")
    private String remetente;

    public void ativado(Usuario usuario) {
        enviar(usuario, "Verificacao em duas etapas ativada",
                "A verificacao em duas etapas foi ativada na sua conta." + RODAPE);
    }

    public void desativado(Usuario usuario) {
        enviar(usuario, "Verificacao em duas etapas desativada",
                "A verificacao em duas etapas foi DESATIVADA na sua conta." + RODAPE);
    }

    public void codigosGerados(Usuario usuario) {
        enviar(usuario, "Novos codigos de recuperacao",
                "Novos codigos de recuperacao foram gerados. Os anteriores deixaram de valer." + RODAPE);
    }

    public void codigoRecuperacaoUsado(Usuario usuario, long restantes) {
        enviar(usuario, "Codigo de recuperacao usado",
                "Um codigo de recuperacao foi usado para entrar na sua conta. Restam " + restantes
                        + " codigos. Se estiver acabando, gere novos no seu perfil." + RODAPE);
    }

    private void enviar(Usuario usuario, String assunto, String corpo) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(remetente);
            msg.setTo(usuario.getEmail());
            msg.setSubject(assunto);
            msg.setText("Ola, " + usuario.getNome() + ".\n\n" + corpo);
            mailSender.send(msg);
        } catch (MailException e) {
            log.warn("Falha ao enviar aviso de 2FA: {}", e.getMessage());
        }
    }
}
