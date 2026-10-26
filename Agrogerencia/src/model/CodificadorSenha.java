package model;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Responsável pela derivação criptográfica segura (Hash + Salt) e verificação de senhas.
 *
 * Requisitos atendidos:
 * - RF1.6 / RNF1.2: Armazenamento de senhas do produtor rural em formato protegido com hash criptográfico seguro.
 *
 * Padrões GRASP aplicados:
 * - Pure Fabrication (Invenção Pura): Classe que não representa um conceito do domínio agropecuário,
 *   criada especificamente para isolar o algoritmo de criptografia.
 * - High Cohesion (Alta Coesão) e Low Coupling (Baixo Acoplamento): Evita acoplar lógica criptográfica
 *   dentro de ProdutorRural ou dos Controladores.
 */
public class CodificadorSenha {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACOES = 65536;
    private static final int TAMANHO_CHAVE_BITS = 256;
    private static final int TAMANHO_SALT_BYTES = 16;

    /**
     * Gera o hash seguro da senha informada (Diagrama de Classes e Diagrama de Comunicação 01 - 1.2.2).
     *
     * @param senha Senha em texto plano
     * @return Hash criptográfico contendo o salt e o digest em Base64 (formato salt:hash)
     */
    public String gerarHash(String senha) {
        if (senha == null || senha.isEmpty()) {
            throw new IllegalArgumentException("A senha não pode ser nula ou vazia para geração de hash.");
        }
        try {
            byte[] salt = new byte[TAMANHO_SALT_BYTES];
            new SecureRandom().nextBytes(salt);

            byte[] hash = calcularPbkdf2(senha.toCharArray(), salt);
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Erro ao gerar hash seguro da senha.", e);
        }
    }

    /**
     * Verifica se a senha em texto plano corresponde ao hash armazenado
     * (Diagrama de Classes e Diagrama de Comunicação 02 - 1.1.2).
     *
     * @param senha     Senha informada na autenticação
     * @param senhaHash Hash armazenado no registro do ProdutorRural
     * @return {@code true} se a senha for válida; {@code false} caso contrário
     */
    public boolean verificarSenha(String senha, String senhaHash) {
        if (senha == null || senhaHash == null || !senhaHash.contains(":")) {
            return false;
        }
        try {
            String[] partes = senhaHash.split(":");
            if (partes.length != 2) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(partes[0]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[1]);

            byte[] hashCalculado = calcularPbkdf2(senha.toCharArray(), salt);
            return MessageDigest.isEqual(hashEsperado, hashCalculado);
        } catch (IllegalArgumentException | NoSuchAlgorithmException | InvalidKeySpecException e) {
            return false;
        }
    }

    private byte[] calcularPbkdf2(char[] senha, byte[] salt)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(senha, salt, ITERACOES, TAMANHO_CHAVE_BITS);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO);
            return skf.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}

