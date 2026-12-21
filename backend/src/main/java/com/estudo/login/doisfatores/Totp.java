package com.estudo.login.doisfatores;

import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

/**
 * TOTP (RFC 6238): HMAC-SHA1 do numero do bloco de 30 segundos, reduzido a 6 digitos.
 * O app do celular e o servidor fazem a mesma conta com o mesmo segredo.
 */
@Component
public class Totp {

    private static final int PASSO_SEGUNDOS = 30;
    private static final int JANELA = 1; // aceita 1 bloco antes e 1 depois (relogio do celular adiantado ou atrasado)
    private static final int BYTES_SEGREDO = 20;

    private final SecureRandom random = new SecureRandom();

    public String novoSegredo() {
        byte[] bytes = new byte[BYTES_SEGREDO];
        random.nextBytes(bytes);
        return Base32.codificar(bytes);
    }

    /**
     * Devolve o bloco aceito, ou -1 se o codigo for invalido.
     * Blocos iguais ou anteriores ao ultimo usado sao recusados (anti-reuso).
     */
    public long validar(String segredoBase32, String codigo, long ultimoPassoUsado) {
        if (codigo == null || !codigo.matches("\\d{6}")) {
            return -1;
        }
        byte[] chave = Base32.decodificar(segredoBase32);
        byte[] recebido = codigo.getBytes(StandardCharsets.US_ASCII);
        long atual = Instant.now().getEpochSecond() / PASSO_SEGUNDOS;
        for (long passo = atual - JANELA; passo <= atual + JANELA; passo++) {
            if (passo <= ultimoPassoUsado) {
                continue;
            }
            byte[] esperado = gerar(chave, passo).getBytes(StandardCharsets.US_ASCII);
            if (MessageDigest.isEqual(esperado, recebido)) {
                return passo;
            }
        }
        return -1;
    }

    public String uri(String emissor, String email, String segredo) {
        String rotulo = codificar(emissor + ":" + email);
        return "otpauth://totp/" + rotulo
                + "?secret=" + segredo
                + "&issuer=" + codificar(emissor)
                + "&algorithm=SHA1&digits=6&period=" + PASSO_SEGUNDOS;
    }

    private String gerar(byte[] chave, long passo) {
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(chave, "HmacSHA1"));
            byte[] h = mac.doFinal(ByteBuffer.allocate(8).putLong(passo).array());
            int deslocamento = h[h.length - 1] & 0x0F;
            int binario = ((h[deslocamento] & 0x7F) << 24)
                    | ((h[deslocamento + 1] & 0xFF) << 16)
                    | ((h[deslocamento + 2] & 0xFF) << 8)
                    | (h[deslocamento + 3] & 0xFF);
            return String.format("%06d", binario % 1_000_000);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao gerar o codigo TOTP", e);
        }
    }

    private static String codificar(String texto) {
        return URLEncoder.encode(texto, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
