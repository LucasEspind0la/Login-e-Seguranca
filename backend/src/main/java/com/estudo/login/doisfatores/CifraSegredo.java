package com.estudo.login.doisfatores;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

/**
 * Cifra AES-256-GCM. Formato guardado: Base64( IV de 12 bytes + texto cifrado com tag ).
 * Um IV novo a cada cifragem; o GCM tambem detecta se o valor foi adulterado no banco.
 */
@Component
public class CifraSegredo {

    private static final String ALGORITMO = "AES/GCM/NoPadding";
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;

    private final SecretKeySpec chave;
    private final SecureRandom random = new SecureRandom();

    public CifraSegredo(DoisFatoresProperties props) {
        if (props.chave() == null || props.chave().isBlank()) {
            throw new IllegalStateException("TOTP_CHAVE nao configurada em segredos.properties");
        }
        byte[] bytes = Base64.getDecoder().decode(props.chave().trim());
        if (bytes.length != 32) {
            throw new IllegalStateException("TOTP_CHAVE precisa ter 32 bytes em Base64");
        }
        this.chave = new SecretKeySpec(bytes, "AES");
    }

    public String cifrar(String texto) {
        try {
            byte[] iv = new byte[IV_BYTES];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.ENCRYPT_MODE, chave, new GCMParameterSpec(TAG_BITS, iv));
            byte[] cifrado = cipher.doFinal(texto.getBytes(StandardCharsets.UTF_8));
            byte[] saida = ByteBuffer.allocate(iv.length + cifrado.length).put(iv).put(cifrado).array();
            return Base64.getEncoder().encodeToString(saida);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao cifrar o segredo", e);
        }
    }

    public String decifrar(String valor) {
        try {
            byte[] entrada = Base64.getDecoder().decode(valor);
            Cipher cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.DECRYPT_MODE, chave, new GCMParameterSpec(TAG_BITS, entrada, 0, IV_BYTES));
            byte[] texto = cipher.doFinal(entrada, IV_BYTES, entrada.length - IV_BYTES);
            return new String(texto, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao decifrar o segredo", e);
        }
    }
}
