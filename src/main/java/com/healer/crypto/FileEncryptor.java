package com.healer.crypto;

import javax.crypto.*;
import javax.crypto.spec.*;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.security.spec.*;
import java.util.Base64;

/**
 * File Encryptor - Criptografia de Arquivos e Texto
 * 
 * Ferramenta educacional para criptografia usando:
 * - AES-256 (simétrica, rápida, para arquivos grandes)
 * - RSA (assimétrica, para chaves e pequenos dados)
 * 
 * @author Healer
 * @version 1.0.0
 */
public class FileEncryptor {
    
    private static final String AES_ALGORITHM = "AES";
    private static final String AES_TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final String RSA_ALGORITHM = "RSA";
    private static final String RSA_TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    
    /**
     * Gera uma chave AES-256 aleatória
     */
    public static SecretKey generateAESKey() throws NoSuchAlgorithmException {
        KeyGenerator keyGen = KeyGenerator.getInstance(AES_ALGORITHM);
        keyGen.init(256); // AES-256
        return keyGen.generateKey();
    }
    
    /**
     * Gera par de chaves RSA
     * @param keySize 2048 ou 4096 (recomendado)
     */
    public static KeyPair generateRSAKeyPair(int keySize) throws NoSuchAlgorithmException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance(RSA_ALGORITHM);
        keyGen.initialize(keySize);
        return keyGen.generateKeyPair();
    }
    
    /**
     * Criptografa arquivo usando AES-256
     */
    public static void encryptFileAES(File inputFile, File outputFile, SecretKey key) 
            throws Exception {
        
        Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
        IvParameterSpec ivSpec = new IvParameterSpec(generateIV());
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);
        
        try (FileInputStream fis = new FileInputStream(inputFile);
             CipherInputStream cis = new CipherInputStream(fis, cipher);
             FileOutputStream fos = new FileOutputStream(outputFile)) {
            
            // Salva IV no início do arquivo (necessário para descriptografar)
            fos.write(ivSpec.getIV());
            
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = cis.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
        
        System.out.println("✓ Arquivo criptografado: " + outputFile.getName());
    }
    
    /**
     * Descriptografa arquivo usando AES-256
     */
    public static void decryptFileAES(File inputFile, File outputFile, SecretKey key) 
            throws Exception {
        
        // Lê o IV do início do arquivo
        byte[] iv = new byte[16];
        try (FileInputStream fis = new FileInputStream(inputFile)) {
            fis.read(iv);
        }
        
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);
        
        try (FileInputStream fis = new FileInputStream(inputFile);
             CipherInputStream cis = new CipherInputStream(fis.skip(16) > 0 ? 
                 new FilterInputStream(fis) { public int read() throws IOException { return fis.read(); } } : fis, cipher);
             FileOutputStream fos = new FileOutputStream(outputFile)) {
            
            // Pula os primeiros 16 bytes (IV) já lidos
            fis.skip(16);
            
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                byte[] decrypted = cipher.update(buffer, 0, bytesRead);
                if (decrypted != null) {
                    fos.write(decrypted, 0, decrypted.length);
                }
            }
            byte[] finalBlock = cipher.doFinal();
            if (finalBlock.length > 0) {
                fos.write(finalBlock);
            }
        }
        
        System.out.println("✓ Arquivo descriptografado: " + outputFile.getName());
    }
    
    /**
     * Criptografa texto usando AES
     */
    public static String encryptText(String text, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
        IvParameterSpec ivSpec = new IvParameterSpec(generateIV());
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);
        
        byte[] encrypted = cipher.doFinal(text.getBytes("UTF-8"));
        
        // Retorna IV + texto criptografado em Base64
        byte[] combined = new byte[ivSpec.getIV().length + encrypted.length];
        System.arraycopy(ivSpec.getIV(), 0, combined, 0, ivSpec.getIV().length);
        System.arraycopy(encrypted, 0, combined, ivSpec.getIV().length, encrypted.length);
        
        return Base64.getEncoder().encodeToString(combined);
    }
    
    /**
     * Descriptografa texto usando AES
     */
    public static String decryptText(String encryptedBase64, SecretKey key) throws Exception {
        byte[] combined = Base64.getDecoder().decode(encryptedBase64);
        
        // Extrai IV
        byte[] iv = new byte[16];
        System.arraycopy(combined, 0, iv, 0, 16);
        
        // Extrai texto criptografado
        byte[] encrypted = new byte[combined.length - 16];
        System.arraycopy(combined, 16, encrypted, 0, encrypted.length);
        
        Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);
        
        byte[] decrypted = cipher.doFinal(encrypted);
        return new String(decrypted, "UTF-8");
    }
    
    /**
     * Criptografa usando RSA (apenas para pequenos dados)
     */
    public static String encryptRSA(String text, PublicKey publicKey) throws Exception {
        Cipher cipher = Cipher.getInstance(RSA_TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] encrypted = cipher.doFinal(text.getBytes("UTF-8"));
        return Base64.getEncoder().encodeToString(encrypted);
    }
    
    /**
     * Descriptografa usando RSA
     */
    public static String decryptRSA(String encryptedBase64, PrivateKey privateKey) throws Exception {
        Cipher cipher = Cipher.getInstance(RSA_TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedBase64));
        return new String(decrypted, "UTF-8");
    }
    
    /**
     * Gera IV aleatório para AES-CBC
     */
    private static byte[] generateIV() {
        SecureRandom random = new SecureRandom();
        byte[] iv = new byte[16];
        random.nextBytes(iv);
        return iv;
    }
    
    /**
     * Converte chave para Base64 (para salvar/arquivar)
     */
    public static String keyToBase64(Key key) {
        return Base64.getEncoder().encodeToString(key.getEncoded());
    }
    
    /**
     * Recupera chave de Base64
     */
    public static SecretKey base64ToAESKey(String base64) throws Exception {
        byte[] decoded = Base64.getDecoder().decode(base64);
        return new SecretKeySpec(decoded, AES_ALGORITHM);
    }
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   FILE ENCRYPTOR - Cybersecurity Tool");
        System.out.println("========================================\n");
        
        try {
            if (args.length == 0) {
                // Modo demonstração
                demoEncryption();
                
            } else if (args[0].equalsIgnoreCase("file") && args.length >= 4) {
                // Modo: file <encrypt|decrypt> <input> <output> [key]
                String mode = args[1];
                String inputFile = args[2];
                String outputFile = args[3];
                
                if (mode.equalsIgnoreCase("encrypt")) {
                    SecretKey key = generateAESKey();
                    encryptFileAES(new File(inputFile), new File(outputFile), key);
                    System.out.println("\n⚠️  GUARDE ESTA CHAVE (necessária para descriptografar):");
                    System.out.println(keyToBase64(key));
                    
                } else if (mode.equalsIgnoreCase("decrypt") && args.length >= 5) {
                    String keyBase64 = args[4];
                    SecretKey key = base64ToAESKey(keyBase64);
                    decryptFileAES(new File(inputFile), new File(outputFile), key);
                }
                
            } else if (args[0].equalsIgnoreCase("text") && args.length >= 2) {
                // Modo: text <texto>
                String text = String.join(" ", args).substring(5);
                
                SecretKey key = generateAESKey();
                String encrypted = encryptText(text, key);
                String decrypted = decryptText(encrypted, key);
                
                System.out.println("Original:  " + text);
                System.out.println("Criptografado: " + encrypted);
                System.out.println("Descriptografado: " + decrypted);
                System.out.println("\nChave AES (Base64): " + keyToBase64(key));
                
            } else {
                System.out.println("Uso:");
                System.out.println("  java -jar file-encryptor.jar");
                System.out.println("  java -jar file-encryptor.jar text <mensagem>");
                System.out.println("  java -jar file-encryptor.jar file encrypt <input> <output>");
                System.out.println("  java -jar file-encryptor.jar file decrypt <input> <output> <key>");
            }
            
        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n========================================");
        System.out.println("📚 CONCEITOS DE CRIPTOGRAFIA:");
        System.out.println("  🔒 AES-256: Criptografia simétrica");
        System.out.println("     - Mesma chave para encriptar/decriptar");
        System.out.println("     - Rápida, ideal para arquivos grandes");
        System.out.println("     - Usada em: HTTPS, VPNs, disk encryption");
        System.out.println();
        System.out.println("  🔑 RSA: Criptografia assimétrica");
        System.out.println("     - Par de chaves (pública/privada)");
        System.out.println("     - Mais lenta, para pequenas quantidades");
        System.out.println("     - Usada em: SSL/TLS, assinaturas digitais");
        System.out.println();
        System.out.println("  ⚠️  NUNCA:");
        System.out.println("     - Use criptografia caseira em produção");
        System.out.println("     - Armazene chaves junto com dados");
        System.out.println("     - Use ECB mode (sempre use CBC ou GCM)");
        System.out.println("========================================");
    }
    
    /**
     * Demonstração completa de criptografia
     */
    private static void demoEncryption() throws Exception {
        System.out.println("🔐 DEMONSTRAÇÃO DE CRIPTOGRAFIA\n");
        
        // 1. Geração de chaves
        System.out.println("1. GERANDO CHAVES");
        System.out.println("-".repeat(50));
        
        SecretKey aesKey = generateAESKey();
        KeyPair rsaKeyPair = generateRSAKeyPair(2048);
        
        System.out.println("✓ Chave AES-256 gerada");
        System.out.println("  Tamanho: " + (aesKey.getEncoded().length * 8) + " bits");
        System.out.println();
        System.out.println("✓ Par de chaves RSA-2048 gerado");
        System.out.println("  Chave pública: " + rsaKeyPair.getPublic().getAlgorithm());
        System.out.println("  Chave privada: " + rsaKeyPair.getPrivate().getAlgorithm());
        
        // 2. Criptografia de texto com AES
        System.out.println("\n2. CRIPTOGRAFIA DE TEXTO (AES)");
        System.out.println("-".repeat(50));
        
        String originalText = "Dados confidenciais de Cybersecurity!";
        String encryptedText = encryptText(originalText, aesKey);
        String decryptedText = decryptText(encryptedText, aesKey);
        
        System.out.println("Original:      " + originalText);
        System.out.println("Criptografado: " + encryptedText);
        System.out.println("Descriptografado: " + decryptedText);
        System.out.println("✓ Verdadeiro: " + originalText.equals(decryptedText));
        
        // 3. Criptografia com RSA
        System.out.println("\n3. CRIPTOGRAFIA ASSIMÉTRICA (RSA)");
        System.out.println("-".repeat(50));
        
        String smallText = "Chave secreta: 12345";
        String rsaEncrypted = encryptRSA(smallText, rsaKeyPair.getPublic());
        String rsaDecrypted = decryptRSA(rsaEncrypted, rsaKeyPair.getPrivate());
        
        System.out.println("Original:      " + smallText);
        System.out.println("Criptografado: " + rsaEncrypted.substring(0, 50) + "...");
        System.out.println("Descriptografado: " + rsaDecrypted);
        System.out.println("✓ Verdadeiro: " + smallText.equals(rsaDecrypted));
        
        // 4. Explicação de uso híbrido
        System.out.println("\n4. SISTEMA HÍBRIDO (AES + RSA)");
        System.out.println("-".repeat(50));
        System.out.println("Na prática, usamos os dois juntos:");
        System.out.println("  1. RSA criptografa a chave AES");
        System.out.println("  2. AES criptografa os dados (rápido)");
        System.out.println("  3. Envia chave RSA + dados AES");
        System.out.println();
        System.out.println("Isso combina segurança (RSA) + performance (AES)");
        System.out.println("É assim que funciona HTTPS/SSL! 🔒");
        
        // 5. Chaves em Base64
        System.out.println("\n5. CHAVES EM BASE64 (para armazenamento)");
        System.out.println("-".repeat(50));
        System.out.println("Chave AES:");
        System.out.println("  " + keyToBase64(aesKey));
        System.out.println();
        System.out.println("Chave Pública RSA:");
        System.out.println("  " + keyToBase64(rsaKeyPair.getPublic()));
    }
}