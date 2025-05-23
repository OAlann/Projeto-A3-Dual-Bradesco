# Bradesco SafeID API

## Resumo do Projeto

A **Bradesco SafeID API** é uma solução proposta para mitigar o golpe do "presente", um dos problemas elencados pelo Banco Central do Brasil. Este golpe envolve a obtenção fraudulenta de dados pessoais e selfies de vítimas, que são posteriormente utilizados para a abertura de contas bancárias ou contratação de empréstimos em nome da pessoa.

Nossa API atua como uma camada de segurança proativa, integrando-se aos processos de onboarding digital (abertura de conta, contratação de serviços) para realizar validações de identidade avançadas e detecção de fraudes em tempo real. O objetivo é identificar e bloquear tentativas fraudulentas antes que se concretizem, protegendo os usuários e o Bradesco.

## Funcionalidades Principais

* **Análise de Consistência de Dados Cadastrais:** Avalia a coerência entre CPF, nome, data de nascimento e outros dados fornecidos, buscando padrões de inconsistência que podem indicar fraude.
* **Detecção de Deepfake/Spoofing em Selfies:** Simula a análise de imagens (selfies) para identificar manipulações sofisticadas ou tentativas de uso de fotos estáticas para burlar o reconhecimento facial.
* **Análise Comportamental do Dispositivo/Rede:** Monitora o IP de origem e o User Agent para identificar anomalias (e.g., IPs suspeitos, uso de emuladores, inconsistências geográficas).
* **Sistema de Score de Risco Adaptativo:** Um algoritmo (simulado) calcula um score de risco em tempo real, combinando os resultados das análises individuais.
* **Status de Validação:** Retorna um status claro (APROVADO, REPROVADO_FRAUDE, REVISAO_MANUAL) com base no score de risco, acionando ações preventivas.
* **Persistência de Logs:** Registra todas as análises e resultados em um banco de dados MySQL para auditoria e aprimoramento futuro.

## Tecnologias Utilizadas

* **Linguagem de Programação:** Java 17+
* **Framework:** Spring Boot (v3.2.5)
* **APIs:** RESTful API
* **Persistência:** Spring Data JPA
* **Banco de Dados:** MySQL 8.0+
* **Construção:** Apache Maven
* **Conteinerização:** Docker
* **Orquestração (Desenvolvimento/Teste):** Docker Compose
* **Infraestrutura Cloud (Plano de Deploy):** Microsoft Azure (considerando Azure App Service ou Azure Kubernetes Service para deploy e Azure Database for MySQL)
* **Testes:** JUnit 5, Mockito
* **Produtividade:** Lombok

## Integrantes
- João Kanegae
- Pedro Rodrigues
- Rafael De Almeida
- Matheus Henrique
- Alan Araújo

## Como Configurar e Executar o Projeto

### Pré-requisitos

* Java Development Kit (JDK) 17 ou superior
* Apache Maven 3.6 ou superior
* Docker Desktop (inclui Docker Compose)
* (Opcional) Cliente MySQL ou MySQL Workbench para visualização do banco de dados

### Passos para Execução

1.  **Clone o Repositório:**
    ```bash
    git clone [https://github.com/seu-usuario/bradesco-safeid-api.git](https://github.com/seu-usuario/bradesco-safeid-api.git)
    cd bradesco-safeid-api
    ```
    *(**Nota:** Você precisará criar este repositório no GitHub e fazer o upload do seu código.)*

2.  **Construa o Projeto Maven:**
    ```bash
    mvn clean install
    ```
    Isso irá compilar o código e gerar o arquivo `safeid-0.0.1-SNAPSHOT.jar` na pasta `target/`.

3.  **Inicie a Aplicação com Docker Compose (Recomendado para Desenvolvimento):**
    Garanta que o Docker Desktop esteja em execução. O `docker-compose.yml` irá subir o MySQL e a aplicação API juntos.
    ```bash
    docker-compose up --build
    ```
    Isso construirá a imagem Docker da sua aplicação e iniciará ambos os contêineres (`db` e `app`).

    Você pode verificar o status dos contêineres com `docker-compose ps`.

4.  **Acesse a API:**
    A API estará disponível em `http://localhost:8080`.

## Endpoints da API

### **Validar Identidade**

Realiza a validação da identidade do usuário, aplicando diversas heurísticas de detecção de fraude.

* **URL:** `/api/v1/validar-identidade`
* **Método:** `POST`
* **Header:** `Content-Type: application/json`

**Corpo da Requisição (`ValidacaoRequestDTO`):**

```json
{
  "cpf": "12345678900",
  "nomeCompleto": "João Da Silva",
  "dataNascimento": "1980-01-15",
  "selfieBase64": "data:image/jpeg;base64,iVBORw0KGgoAAAANSUhEUgAABAAAAAMACAIAAABC...",
  "ipOrigem": "192.168.1.1",
  "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
  "telefoneContato": "11987654321",
  "cepEndereco": "01001-000",
  "email": "joao.silva@example.com"
}
