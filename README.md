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
