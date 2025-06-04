# Bradesco SafeID API

## Resumo do Projeto

A **Bradesco SafeID API** demonstra uma solução de segurança robusta para fortalecer processos de autenticação digital, mitigando riscos associados ao acesso não autorizado a contas e serviços online. Em um cenário onde credenciais de login (usuário e senha) podem ser comprometidas através de diversas táticas fraudulentas (como phishing, vazamento de dados, ou engenharia social), a autenticação de dois fatores (2FA) implementada aqui adiciona uma camada crítica de verificação.

Nossa API atua como um componente essencial em processos de login e acesso seguro. Ao exigir não apenas "algo que o usuário sabe" (a senha), mas também "algo que o usuário tem" (um código temporário gerado por um aplicativo autenticador), ela dificulta significativamente que invasores, mesmo de posse de senhas roubadas, consigam acessar contas de forma ilegítima.

O objetivo é proteger tanto os usuários finais quanto as plataformas que a utilizam, garantindo que apenas o proprietário legítimo da conta consiga acessá-la, mesmo que suas credenciais primárias tenham sido expostas. A implementação utiliza o padrão TOTP (Time-based One-Time Password), amplamente adotado e compatível com os principais aplicativos autenticadores do mercado, e inclui um fluxo de registro seguro com configuração do 2FA via QR Code.

## Tecnologias Utilizadas

* **Framework Principal:** Spring Boot 3.2.6
* **Segurança:** Spring Security para autenticação e autorização.
* **Template Engine:** Thymeleaf para renderização de views no servidor.
* **Acesso a Dados:** Spring Data JPA.
* **Linguagem:** Java 17
* **Gerenciamento de Dependências:** Maven
* **Banco de Dados:**
    * Configurado para MySQL (ver `application.properties`).
    * H2 Database (em memória, dependência presente no `pom.xml` e `data.sql` inicial).
* **Utilitários:**
    * Lombok para redução de código boilerplate.
    * ZXing para geração de QR Code.
    * JOTP (Java One-Time Password Library) para geração de códigos TOTP.

## Pré-requisitos

* Java JDK 17 ou superior instalado.
* Apache Maven (testado com a versão 3.6.0, mas versões mais recentes devem funcionar).
* Uma IDE Java de sua preferência (ex: IntelliJ IDEA, VSCode com extensões Java, Eclipse).
* Um servidor MySQL em execução, caso mantenha a configuração padrão do `application.properties`.
* Um aplicativo autenticador 2FA no seu smartphone (ex: Google Authenticator, Authy, Microsoft Authenticator).

## Como Configurar e Executar

1.  **Clone o repositório:**
    ```bash
    git clone <URL_DO_SEU_REPOSITORIO_GIT>
    cd spring-2FA-demo
    ```

2.  **Configuração do Banco de Dados:**
    * O projeto está configurado por padrão para usar MySQL. As credenciais e URL de conexão podem ser encontradas e ajustadas no arquivo `src/main/resources/application.properties`.
        * Certifique-se de que o banco de dados `2fa` (ou o nome que você configurar) exista no seu servidor MySQL.
    * O arquivo `src/main/resources/data.sql` contém a DDL para criar a tabela `user_dto` e é geralmente utilizado pelo H2 para inicialização. Se estiver usando MySQL, o Hibernate (JPA provider) pode ser configurado para criar/atualizar as tabelas automaticamente (ex: `spring.jpa.hibernate.ddl-auto=update` em `application.properties`), ou você pode precisar criar a estrutura da tabela manualmente.

3.  **Para executar a aplicação:**

    * **Via linha de comando Maven:**
        ```bash
        mvn clean spring-boot:run
        ```
       
    * **Via sua IDE:**
        Importe o projeto como um projeto Maven e execute a classe principal `com.springdemo2fa.Spring2FADemoApplication`.

4.  **Acesse a aplicação:**
    Abra seu navegador e acesse: `http://localhost:8080`

## Fluxo da Aplicação

1.  **Registro de Usuário:**
    * Acesse a página de registro: `http://localhost:8080/user/register`
    * Preencha o nome de usuário, senha e, opcionalmente, uma descrição para o MFA.
    * A senha deve ter no mínimo 8 caracteres.

2.  **Configuração do 2FA:**
    * Após o registro bem-sucedido, você será redirecionado para uma página exibindo um QR Code.
    * Escaneie este QR Code com seu aplicativo autenticador 2FA (como Google Authenticator, Authy, etc.).
    * **Importante:** Guarde este QR Code ou a chave secreta em local seguro, ou certifique-se de tê-lo escaneado corretamente antes de sair da página, pois ele não será exibido novamente.

3.  **Login:**
    * Acesse a página de login: `http://localhost:8080/login`
    * Insira seu nome de usuário e senha.
    * Insira o código numérico de 6 dígitos gerado pelo seu aplicativo autenticador 2FA no campo "Autenticação 2FA".
    * Ao submeter, se as credenciais e o código 2FA estiverem corretos, você será redirecionado para a página inicial autenticada.

## Acesso ao Banco de Dados

* **MySQL:** Utilize sua ferramenta de gerenciamento de banco de dados preferida (DBeaver, MySQL Workbench, phpMyAdmin, etc.) para conectar-se ao servidor MySQL e inspecionar o schema e os dados, usando as credenciais de `application.properties`.
* **H2 (se configurado):**
    * Se você alterar a configuração em `application.properties` para usar H2 e habilitar o console (`spring.h2.console.enabled=true` e `spring.h2.console.path=/h2-console`), poderá acessar o console do H2 em `http://localhost:8080/h2-console`.
    * As credenciais e a URL JDBC para o H2 também seriam definidas em `application.properties`.

## Integrantes
- João Kanegae
- Pedro Rodrigues
- Rafael De Almeida
- Matheus Henrique
- Alan Araújo

## Screenshots

Você pode ver capturas de tela da aplicação [aqui](screenshots.md).
