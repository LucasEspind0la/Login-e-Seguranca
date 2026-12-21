package com.estudo.login.email;

import com.estudo.login.config.AppProperties;
import com.estudo.login.usuario.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final AppProperties props;

    public void enviarVerificacao(Usuario usuario, String token) {
        String link = props.urlFrontend() + "/verificar-email?token=" + token;
        enviar(usuario.getEmail(), "Confirme seu e-mail", """
                Olá, %s!

                Para ativar sua conta, acesse o link abaixo (válido por %d horas):
                %s

                Se você não criou esta conta, ignore este e-mail.
                """.formatted(usuario.getNome(), props.verificacaoEmail().validadeHoras(), link));
    }

    public void enviarAvisoContaExistente(String email) {
        enviar(email, "Tentativa de cadastro com seu e-mail", """
                Alguém tentou criar uma conta com este e-mail, mas você já tem cadastro.
                Se foi você, use a opção "Esqueci minha senha". Se não foi, pode ignorar esta mensagem.
                """);
    }

    private void enviar(String para, String assunto, String texto) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(props.emailRemetente());
        msg.setTo(para);
        msg.setSubject(assunto);
        msg.setText(texto);
        mailSender.send(msg);
    }
}
