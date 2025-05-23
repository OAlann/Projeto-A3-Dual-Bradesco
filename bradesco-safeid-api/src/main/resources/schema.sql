-- src/main/resources/schema.sql
-- Este arquivo é opcional se spring.jpa.hibernate.ddl-auto=update estiver configurado.
-- Ele serve como uma referência visual da estrutura do banco de dados.

CREATE TABLE IF NOT EXISTS analise_fraude_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cpf_analisado VARCHAR(255) NOT NULL,
    tipo_analise VARCHAR(255) NOT NULL,
    resultado_analise VARCHAR(255) NOT NULL,
    score_risco_parcial DOUBLE NOT NULL,
    score_risco_final DOUBLE NOT NULL,
    detalhes TEXT,
    data_hora_analise DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS perfil_risco_usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cpf VARCHAR(255) NOT NULL UNIQUE,
    score_risco_atual DOUBLE NOT NULL,
    status_bloqueio BOOLEAN NOT NULL,
    ultima_atualizacao DATETIME NOT NULL
);
