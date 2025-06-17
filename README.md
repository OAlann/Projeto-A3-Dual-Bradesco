# Bradesco SafeID API (Microservices)

## Resumo do Projeto

A **Bradesco SafeID API** é uma solução de segurança que implementa autenticação de dois fatores (2FA) em uma arquitetura de microsserviços. O projeto foi reestruturado para separar as responsabilidades em serviços distintos, aumentando a escalabilidade, resiliência e manutenibilidade da aplicação.

O sistema utiliza um **API Gateway** como ponto único de entrada que centraliza o controle de acesso e roteia as requisições para os serviços apropriados. O **Serviço de Autenticação** gerencia o registro de usuários, a validação de credenciais (senha + código 2FA) e a emissão de tokens JWT. O **Serviço de Transferências**, por sua vez, lida com a lógica de negócio das transferências, sendo um recurso protegido que depende da validação de token feita pelo gateway.

Essa abordagem não apenas fortalece a segurança ao exigir "algo que o usuário sabe" (a senha) e "algo que o usuário tem" (um código TOTP de um app autenticador), mas também adota um padrão de arquitetura moderno e robusto.

---

## Arquitetura de Microsserviços

O projeto é composto por três serviços principais que trabalham em conjunto:

1.  **API Gateway (`api-gateway`)**
    * É o ponto de entrada para todas as requisições do cliente (`frontend`).
    * Roda na porta `8000`.
    * Responsável pelo roteamento das requisições para os serviços internos.
    * Intercepta requisições para rotas protegidas, valida o token JWT e, se válido, injeta os dados do usuário em headers (`X-Authenticated-User`, `X-User-Max-Value`) antes de encaminhar a requisição ao serviço correspondente.
    * Fornece uma configuração de CORS centralizada.

2.  **Serviço de Autenticação (`auth-service`)**
    * Gerencia toda a lógica de identidade e acesso.
    * Roda na porta `8080` (porta padrão do Spring Boot).
    * Expõe endpoints para registro (`/api/auth/register`) e login (`/api/auth/login`).
    * No registro, gera um segredo 2FA para o usuário e o fornece via QR Code.
    * No login, valida a senha e o código 2FA (TOTP) e, se bem-sucedido, gera um token JWT contendo as informações do usuário.
    * Utiliza sessão `STATELESS`.

3.  **Serviço de Transferência (`transfer-service`)**
    * Contém a lógica de negócio para realizar transferências.
    * Roda na porta `8081`.
    * Expõe um endpoint protegido (`/api/transfers`) que só pode ser acessado através do API Gateway.
    * Recebe os dados do usuário autenticado através dos headers injetados pelo gateway para autorizar e processar as transações.

4.  **Serviço de Interface Web (`front-end`)**
    * Microsserviço Spring Boot responsável por servir a interface web (Single Page Application) para o usuário final.
    * Atua como um servidor web, entregando um único arquivo (index.html) que contém toda a lógica de front-end, incluindo HTML, CSS e JavaScript.
    * A interface permite que o usuário interaja com o sistema para realizar operações como cadastro, login e transferências. Toda a comunicação com o backend é feita através de chamadas ao API Gateway.
    * Roda na Porta: `8082`.

---

## Fluxo da Aplicação

1.  **Registro**: O usuário preenche seus dados no frontend. A requisição é enviada para `POST /api/auth/register` no API Gateway, que a roteia para o **Auth Service**. O serviço cria o usuário, gera um segredo 2FA e retorna um QR Code.
2.  **Login**: O usuário insere suas credenciais e o código 2FA. A requisição vai para `POST /api/auth/login` no API Gateway, que a repassa ao **Auth Service**. O serviço valida as informações e retorna um token JWT.
3.  **Transferência**: O usuário logado realiza uma transferência. A requisição (`POST /api/transfers`), incluindo o `Bearer Token` JWT no header `Authorization`, é enviada ao API Gateway.
4.  **Validação no Gateway**: O **API Gateway** intercepta a requisição. Seu filtro de autenticação valida o token JWT. Se o token for válido, o gateway extrai o nome de usuário e o valor máximo de transferência dos *claims* do token e os adiciona como headers na requisição.
5.  **Processamento da Transferência**: O gateway encaminha a nova requisição (com os headers adicionais) para o **Transfer Service**, que a processa com base nos dados de usuário recebidos nos headers.

---

## Tecnologias Utilizadas

* **Linguagem**: Java 17.
* **Framework Principal**: Spring Boot 3.2.6.
* **Gerenciamento de Dependências**: Maven.

## Requisitos Atendidos
* **Desenvolvimento de aplicações:**: O projeto consiste em três aplicações Java funcionais e independentes.
* **Aplicação de lógica de programação:**: A lógica está bem aplicada em todos os serviços, desde a validação de segurança até as regras de negócio.
* **Uso da linguagem Java**: Todos os microsserviços usam Java 17 .
* **Aplicação de conceitos REST API's**: Os serviços se comunicam via REST, com controllers **(@RestController)** e endpoints bem definidos.
* **Spring boot**: É o framework central de todos os microsserviços.
* **Conexão a Base de Dados**: Os serviços de auth e transfer conectam-se a um banco de dados relacional (MySQL) usando Spring Data JPA.
* **Microsserviços**: A arquitetura é totalmente baseada em microsserviços **(api-gateway, auth-service, transfer-service)**.
* **Testes unitários**: O projeto possui arquivos de teste para cada microsserviço **(ex: AuthServiceApplicationTests.java)**.
* **Uso de pelo menos 2 tabelas relacionadas**: o projeto utiliza a tabela users (no auth-service) e transfer_logs (no transfer-service), que estão logicamente relacionadas pelo nome de usuário.
* **Cobertura de testes de unidade de pelo menos 80%**: Cobertura dos 4 microsserviços acima de 80%.
* **Containers Docker**: Aplicação está utilizando Docker compose como Container.
* **Hospedagem**: Azure

---

### Por Serviço:
* **`api-gateway`**:
    * Spring Cloud Gateway: para roteamento e filtros.
    * Spring Boot Starter Security: para a cadeia de filtros de segurança reativa.
    * JJWT: para validação de tokens JWT.
* **`auth-service`**:
    * Spring Boot Starter Web, Data JPA, Security, Validation.
    * JJWT: para geração de tokens JWT.
    * ZXing: para gerar QR Codes.
    * JOTP (Java One-Time Password): para a lógica de validação TOTP.
    * DotEnv Java: para carregar variáveis de ambiente.
* **`transfer-service`**:
    * Spring Boot Starter Web, Data JPA, Validation.
    * DotEnv Java: para carregar variáveis de ambiente.

### Banco de Dados:
* **MySQL**: Ambos `auth-service` e `transfer-service` são configurados para usar um banco de dados MySQL. A tabela de usuários é gerenciada pelo `auth-service`.
* **JPA**: Spring Data JPA com Hibernate é usado para o acesso aos dados, com a configuração `ddl-auto=update` para facilitar o desenvolvimento.

---

## Pré-requisitos

* Java JDK 17 ou superior.
* Apache Maven.
* Um servidor MySQL em execução.
* Um aplicativo autenticador 2FA no seu smartphone (ex: Google Authenticator, Authy).

---

## Como Configurar e Executar

1.  **Clone o repositório:**
    ```bash
    git clone <URL_DESTE_REPOSITORIO_GIT>
    cd 2fa-bradesco
    ```

2.  **Configuração do Banco de Dados:**
    * Crie um banco de dados no seu servidor MySQL. Por exemplo: `CREATE DATABASE 2fa;`.
    * Na raiz do projeto (`2fa-bradesco/`), crie um arquivo chamado `.env`.
    * Adicione as credenciais do seu banco de dados a este arquivo. Os serviços `auth-service` e `transfer-service` irão carregar essas variáveis na inicialização.
        ```env
        DB_URL=jdbc:mysql://localhost:3306/2fa
        DB_USERNAME=seu_usuario_mysql
        DB_PASSWORD=sua_senha_mysql
        ```

3.  **Execute os Microsserviços:**
    Abra três terminais separados, um para cada serviço, e execute-os na seguinte ordem:

    * **Terminal 1: Auth Service**
        ```bash
        cd auth-service
        mvn spring-boot:run
        ```
        (Aguarde até que o serviço inicie na porta 8080)

    * **Terminal 2: Transfer Service**
        ```bash
        cd ../transfer-service
        mvn spring-boot:run
        ```
        (Aguarde até que o serviço inicie na porta 8081)

    * **Terminal 3: API Gateway**
        ```bash
        cd ../api-gateway
        mvn spring-boot:run
        ```
        (Aguarde até que o serviço inicie na porta 8000)

4.  **Teste a Aplicação:**
    * Para testar a API, um frontend simples está disponível no arquivo `teste-frontend.html`.
    * Abra este arquivo diretamente em seu navegador (ex: Chrome, Firefox).
    * A página já está configurada para se comunicar com o API Gateway no endereço `http://localhost:8000`.
    * Utilize a interface para:
        1.  Registrar um novo usuário.
        2.  Escanear o QR Code gerado com seu app autenticador.
        3.  Fazer login com usuário, senha e o código 2FA.
        4.  Realizar uma transferência.

---

## Apresentação da API

* Link: https://youtu.be/gfWxVp_VQ6k?si=xPHWa9oKRPtcPafd

---

## Integrantes

* João Pedro Kanegae Ohonishi - RA: 12522218740
* Pedro Rodrigues de Oliveira Junior - RA: 12525138689
* Raphael De Almeida - RA: 1252326397
* Matheus Henrique Alves Silva - RA: 12525143183
* Alan Araújo Santos - RA: 12522221956
* Carlos Augusto Mantovani da Silva - RA: 12525174571
