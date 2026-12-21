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
        enviar(email, "Tentativa de uso do seu e-mail", """
                Alguém tentou usar este e-mail em uma conta, mas ele já está cadastrado.
                Se foi você, use a opção "Esqueci minha senha". Se não foi, pode ignorar esta mensagem.
                """);
    }

    public void enviarRedefinicaoSenha(Usuario usuario, String token) {
        String link = props.urlFrontend() + "/redefinir-senha?token=" + token;
        enviar(usuario.getEmail(), "Redefinição de senha", """
                Olá, %s!

                Recebemos um pedido para redefinir a sua senha.
                Acesse o link abaixo (válido por %d minutos e uma única vez):
                %s

                Se você não pediu, ignore este e-mail: sua senha continua a mesma.
                """.formatted(usuario.getNome(), props.redefinirSenha().validade().toMinutes(), link));
    }

    public void enviarAvisoSenhaAlterada(Usuario usuario) {
        enviar(usuario.getEmail(), "Sua senha foi alterada", """
                Olá, %s!

                A senha da sua conta acabou de ser alterada, e todas as sessões abertas foram encerradas.
                Se não foi você, use "Esqueci minha senha" imediatamente.
                """.formatted(usuario.getNome()));
    }

    /** Vai para o e-mail NOVO: só ele pode confirmar a troca. */
    public void enviarConfirmacaoTrocaEmail(Usuario usuario, String token) {
        String link = props.urlFrontend() + "/confirmar-email?token=" + token;
        enviar(usuario.getEmailPendente(), "Confirme seu novo e-mail", """
                Olá, %s!

                Recebemos um pedido para usar este endereço na sua conta.
                Para confirmar, acesse o link abaixo (válido por %d horas):
                %s

                Se você não pediu, ignore este e-mail.
                """.formatted(usuario.getNome(), props.verificacaoEmail().validadeHoras(), link));
    }

    /** Vai para o e-mail ATUAL: o dono fica sabendo do pedido. */
    public void enviarAvisoTrocaSolicitada(Usuario usuario) {
        enviar(usuario.getEmail(), "Pedido de troca de e-mail", """
                Olá, %s!

                Foi pedida a troca do e-mail da sua conta para %s.
                A troca só acontece depois da confirmação no novo endereço.
                Se não foi você, troque sua senha imediatamente.
                """.formatted(usuario.getNome(), mascarar(usuario.getEmailPendente())));
    }

    /** Vai para o e-mail ANTIGO, depois da troca confirmada. */
    public void enviarAvisoEmailAlterado(String emailAntigo, Usuario usuario) {
        enviar(emailAntigo, "O e-mail da sua conta foi alterado", """
                Olá, %s!

                O e-mail da sua conta foi alterado para %s, e todas as sessões foram encerradas.
                Se não foi você, entre em contato com o suporte imediatamente.
                """.formatted(usuario.getNome(), mascarar(usuario.getEmail())));
    }

    /** lucas@teste.com -> l***@teste.com */
    static String mascarar(String email) {
        int arroba = email.indexOf('@');
        if (arroba <= 1) {
            return "***" + email.substring(Math.max(arroba, 0));
        }
        return email.charAt(0) + "***" + email.substring(arroba);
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
