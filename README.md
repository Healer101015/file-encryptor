# File Encryptor - Java Cybersecurity Tool

🔒 Criptografia de arquivos e texto desenvolvido em Java para fins educacionais em cybersecurity.

## 📋 Descrição

Ferramenta que implementa criptografia usando:
- **AES-256-CBC**: Criptografia simétrica para arquivos grandes
- **RSA-2048/4096**: Criptografia assimétrica para chaves e pequenos dados
- **Sistema Híbrido**: Combinação dos dois (como HTTPS/SSL)

## ⚠️ Aviso Legal

**Use apenas para fins educacionais e proteção de SEUS próprios dados.**
Nunca implemente criptografia caseira para dados críticos em produção.

## 🚀 Requisitos

- Java 11 ou superior
- Maven 3.6+

## 🛠️ Instalação

```bash
cd file-encryptor
mvn clean package
```

## 💻 Uso

### Demonstração Completa
```bash
java -jar target/file-encryptor-1.0.0.jar
```

### Criptografar Texto
```bash
java -jar target/file-encryptor-1.0.0.jar text Minha mensagem secreta
```

### Criptografar Arquivo
```bash
java -jar target/file-encryptor-1.0.0.jar file encrypt documento.txt documento.enc
```
**Importante:** Guarde a chave gerada!

### Descriptografar Arquivo
```bash
java -jar target/file-encryptor-1.0.0.jar file decrypt documento.enc documento.txt "CHAVE_BASE64_AQUI"
```

## 📚 Conceitos de Criptografia

### Criptografia Simétrica (AES)
- **Mesma chave** para criptografar e descriptografar
- **Rápida** - ideal para arquivos grandes
- **Desafio**: Como compartilhar a chave com segurança?

**Usos:**
- Criptografia de disco (BitLocker, FileVault)
- HTTPS (para dados da sessão)
- Bancos de dados criptografados

### Criptografia Assimétrica (RSA)
- **Par de chaves**: pública (criptografa) e privada (descriptografa)
- **Lenta** - apenas para pequenos dados
- **Solução**: Distribuição segura de chaves

**Usos:**
- SSL/TLS certificates
- Assinaturas digitais
- Exchange de chaves

### Sistema Híbrido (O Melhor dos Dois)

```
1. Gerar chave AES aleatória
2. Criptografar dados com AES (rápido)
3. Criptografar chave AES com RSA público
4. Enviar: [chave RSA] + [dados AES]
5. Recebedor descriptografa chave com RSA privado
6. Usa chave AES para descriptografar dados
```

**É assim que funciona HTTPS, Signal, WhatsApp!**

## 🔧 Modos de Operação AES

| Modo | Segurança | Uso |
|------|-----------|-----|
| ECB | ❌ Nunca use | Dados não repetitivos apenas |
| CBC | ✅ Bom | Uso geral (este projeto) |
| GCM | ✅✅ Melhor | Autenticação + criptografia |
| CTR | ✅ Bom | Parallelizável |

**Este projeto usa AES-CBC com IV aleatório** para máxima segurança.

## 📊 Comparação de Algoritmos

| Algoritmo | Chave | Segurança | Velocidade | Uso Ideal |
|-----------|-------|-----------|------------|-----------|
| AES-128 | 128 bits | ⭐⭐⭐⭐ | 🚀🚀🚀🚀🚀 | Dados gerais |
| AES-256 | 256 bits | ⭐⭐⭐⭐⭐ | 🚀🚀🚀🚀 | Dados sensíveis |
| RSA-2048 | 2048 bits | ⭐⭐⭐⭐ | 🚀 | Exchange de chaves |
| RSA-4096 | 4096 bits | ⭐⭐⭐⭐⭐ | 🚀 | Alta segurança |

## 💻 API em Java

```java
// Gerar chave AES
SecretKey aesKey = FileEncryptor.generateAESKey();

// Criptografar texto
String encrypted = FileEncryptor.encryptText("segredo", aesKey);
String decrypted = FileEncryptor.decryptText(encrypted, aesKey);

// Gerar par RSA
KeyPair rsaKeys = FileEncryptor.generateRSAKeyPair(2048);

// Criptografar com RSA
String rsaEncrypted = FileEncryptor.encryptRSA("dados", rsaKeys.getPublic());
String rsaDecrypted = FileEncryptor.decryptRSA(rsaEncrypted, rsaKeys.getPrivate());

// Criptografar arquivo
FileEncryptor.encryptFileAES(
    new File("documento.txt"),
    new File("documento.enc"),
    aesKey
);

// Salvar chave em Base64
String keyBase64 = FileEncryptor.keyToBase64(aesKey);
SecretKey key = FileEncryptor.base64ToAESKey(keyBase64);
```

## 📁 Estrutura do Projeto

```
file-encryptor/
├── src/main/java/com/healer/crypto/
│   └── FileEncryptor.java
├── pom.xml
└── README.md
```

## 🔐 Boas Práticas

### ✅ Faça
- Use AES-256 para dados sensíveis
- Use RSA-4096 para certificados importantes
- Armazene chaves em cofres (HSM, Azure Key Vault, AWS KMS)
- Use IV aleatório para cada criptografia
- Rotacione chaves periodicamente

### ❌ Não Faça
- Nunca use criptografia caseira em produção
- Nunca armazene chaves no código fonte
- Nunca use ECB mode
- Nunca reutilize IV com mesma chave
- Nunca use RSA para arquivos grandes

## 🤝 Contribuição

Ideias de melhoria:
- [ ] Suporte a AES-GCM (autenticação)
- [ ] Criptografia de pastas inteiras
- [ ] Integração com HSM/KMS
- [ ] Interface gráfica
- [ ] Criptografia com senha (PBKDF2)

## 📖 Recursos de Estudo

- [NIST Cryptographic Standards](https://csrc.nist.gov/projects/cryptographic-standards-and-guidelines)
- [Cryptographic Right Answers](https://latacora.micro.blog/2018/04/03/cryptographic-right-answers.html)
- [Real-World Cryptography](https://www.manning.com/books/real-world-cryptography)

## 📄 Licença

MIT License

## 👨‍💻 Autor

Desenvolvido por Healer para estudos em Java e Cybersecurity.