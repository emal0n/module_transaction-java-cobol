# Module Transaction - Java COBOL Integration

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Swagger](https://img.shields.io/badge/Swagger-2.3.0-green.svg)](https://swagger.io/)
[![Maven](https://img.shields.io/badge/Maven-3.6+-blue.svg)](https://maven.apache.org/)
[![COBOL](https://img.shields.io/badge/COBOL-GnuCOBOL-lightgrey.svg)](https://gnucobol.sourceforge.io/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Build Status](https://img.shields.io/badge/Build-Passing-brightgreen.svg)]()

Módulo robusto demonstrando a integração entre COBOL, Java e Spring Boot para processamento de transações financeiras.

## Características

- **Spring Boot 3.2.0** - Framework moderno para aplicações Java
- **COBOL** - Processamento de transações em COBOL
- **REST API** - Endpoints RESTful para integração
- **Validação** - Validação de dados de entrada
- **Logging** - Sistema de logs estruturado
- **Actuator** - Monitoramento e health checks

## Estrutura do Projeto

```
module_transaction-java-cobol/
├── src/
│   └── main/
│       ├── java/com/example/coboljava/
│       │   ├── CobolJavaApplication.java
│       │   ├── controller/
│       │   │   ├── TransactionController.java
│       │   │   └── GlobalExceptionHandler.java
│       │   ├── service/
│       │   │   ├── TransactionService.java
│       │   │   └── CobolIntegrationService.java
│       │   ├── model/
│       │   │   ├── Transaction.java
│       │   │   └── Account.java
│       │   └── dto/
│       │       ├── TransactionRequest.java
│       │       └── TransactionResponse.java
│       └── resources/
│           └── application.properties
├── cobol/
│   ├── transaction_processor.cob
│   ├── Makefile
│   ├── bin/
│   └── data/
├── pom.xml
└── README.md
```

## Pré-requisitos

- **Java 17+**
- **Maven 3.6+**
- **GnuCOBOL** (opcional, para compilar o programa COBOL)

### Instalação do GnuCOBOL

**Ubuntu/Debian:**
```bash
sudo apt-get update
sudo apt-get install gnucobol
```

**Fedora:**
```bash
sudo dnf install gnucobol
```

**macOS:**
```bash
brew install gnucobol
```

## Compilação e Execução

### 1. Compilar o Programa COBOL (Opcional)

```bash
cd cobol
make compile
```

Ou manualmente:
```bash
cobc -x -free -std=default -o bin/transaction_processor transaction_processor.cob
```

### 2. Compilar e Executar a Aplicação Spring Boot

```bash
# Compilar
mvn clean package

# Executar
mvn spring-boot:run
```

Ou executar o JAR:
```bash
java -jar target/module_transaction-java-cobol-1.0.0.jar
```

A aplicação estará disponível em: `http://localhost:8080`

## Documentação da API (Swagger)

A documentação interativa da API está disponível através do Swagger UI:

- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **API Docs (JSON)**: `http://localhost:8080/api-docs`

O Swagger fornece uma interface interativa onde você pode:
- Visualizar todos os endpoints disponíveis
- Testar as requisições diretamente no navegador
- Ver exemplos de requisições e respostas
- Entender os modelos de dados utilizados

## API Endpoints

### Processar Transação

**POST** `/api/transactions`

**Request Body:**
```json
{
  "accountNumber": "12345678901234567890",
  "transactionType": "CREDIT",
  "amount": 100.50,
  "description": "Depósito em conta"
}
```

**Response:**
```json
{
  "transactionId": "550e8400-e29b-41d4-a716-446655440000",
  "accountNumber": "12345678901234567890",
  "transactionType": "CREDIT",
  "amount": 100.50,
  "newBalance": 1100.50,
  "status": "SUCCESS",
  "message": "Transação processada com sucesso",
  "timestamp": "2024-01-01T12:00:00"
}
```

### Health Check

**GET** `/api/transactions/health`

**Response:**
```
Serviço de transações está operacional
```

## Testando a API

### Usando cURL

```bash
# Processar crédito
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "accountNumber": "12345678901234567890",
    "transactionType": "CREDIT",
    "amount": 100.50,
    "description": "Depósito"
  }'

# Processar débito
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "accountNumber": "12345678901234567890",
    "transactionType": "DEBIT",
    "amount": 50.25,
    "description": "Saque"
  }'
```

### Usando Postman ou Insomnia

Importe a collection ou crie uma requisição POST para:
- URL: `http://localhost:8080/api/transactions`
- Method: POST
- Headers: `Content-Type: application/json`
- Body: JSON conforme exemplo acima

## Configuração

As configurações podem ser ajustadas em `src/main/resources/application.properties`:

```properties
# Porta do servidor
server.port=8080

# Caminho do programa COBOL
cobol.program.path=./cobol/bin/transaction_processor

# Diretório de dados COBOL
cobol.data.directory=./cobol/data

# SpringDoc OpenAPI (Swagger)
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
```

## Como Funciona

1. **Cliente** envia requisição REST para o Spring Boot
2. **TransactionController** recebe e valida a requisição
3. **TransactionService** processa a transação
4. **CobolIntegrationService** integra com o programa COBOL:
   - Cria arquivo de entrada no formato esperado pelo COBOL
   - Executa o programa COBOL como processo externo
   - Lê o arquivo de saída gerado pelo COBOL
   - Retorna o resultado processado
5. **Resposta** é retornada ao cliente via JSON

## Modo de Simulação

Se o programa COBOL não estiver compilado ou disponível, o sistema automaticamente usa um modo de simulação que processa as transações sem executar o programa COBOL real. Isso permite testar a aplicação Java mesmo sem ter o COBOL instalado.

## Testes

O projeto inclui testes automatizados usando JUnit 5 e Spring Boot Test.

### Executando os Testes

Para executar todos os testes:

```bash
mvn test
```

Para executar testes específicos:

```bash
# Executar apenas testes do controller
mvn test -Dtest=TransactionControllerTest

# Executar com cobertura de código (requer plugin jacoco)
mvn clean test jacoco:report
```

Para executar testes durante o build (sem executar a aplicação):

```bash
mvn clean package
```

### Testes Disponíveis

O projeto inclui os seguintes testes:

#### TransactionControllerTest

Testes de integração para o controller de transações:

- **testProcessCreditTransaction**: Testa o processamento de uma transação de crédito
  - Valida que a transação é processada com sucesso
  - Verifica a existência do transactionId e status na resposta
  
- **testProcessDebitTransaction**: Testa o processamento de uma transação de débito
  - Valida que a transação é processada com sucesso
  - Verifica a existência do transactionId na resposta
  
- **testInvalidTransactionType**: Testa validação de tipo de transação inválido
  - Verifica que requisições com tipo inválido retornam status 400 (Bad Request)

### Estrutura de Testes

```
src/test/java/com/example/coboljava/
└── TransactionControllerTest.java
```

### Executando Testes Individuais

Você pode executar testes individuais usando sua IDE ou via linha de comando:

```bash
# Executar um teste específico
mvn test -Dtest=TransactionControllerTest#testProcessCreditTransaction
```

### Cobertura de Testes

Para verificar a cobertura de testes, você pode usar ferramentas como:

- **JaCoCo**: Plugin Maven para análise de cobertura
- **IntelliJ IDEA**: Ferramenta integrada de cobertura
- **Eclipse**: EclEmma plugin

### Adicionando Novos Testes

Para adicionar novos testes:

1. Crie uma classe de teste na pasta `src/test/java`
2. Use as anotações `@SpringBootTest` e `@AutoConfigureMockMvc`
3. Injete `MockMvc` para testar endpoints REST
4. Use `@Test` do JUnit 5 para marcar métodos de teste

Exemplo:

```java
@SpringBootTest
@AutoConfigureMockMvc
class MyServiceTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testMyEndpoint() throws Exception {
        mockMvc.perform(get("/api/myendpoint"))
            .andExpect(status().isOk());
    }
}
```

## Tecnologias Utilizadas

- **Spring Boot 3.2.0** - Framework de aplicação
- **Spring Web** - REST API
- **Spring Validation** - Validação de dados
- **SpringDoc OpenAPI 2.3.0** - Documentação da API (Swagger)
- **Lombok** - Redução de boilerplate
- **GnuCOBOL** - Compilador COBOL
- **Maven** - Gerenciamento de dependências

## Segurança

**Nota:** Este é um projeto de demonstração. Para uso em produção, considere:

- Autenticação e autorização (Spring Security)
- Criptografia de dados sensíveis
- Validação adicional de entrada
- Rate limiting
- Logging de auditoria
- Tratamento robusto de erros

## Contribuindo

Sinta-se à vontade para fazer fork, criar branches e enviar pull requests!

## Contato

Para dúvidas ou sugestões, abra uma issue no repositório.
