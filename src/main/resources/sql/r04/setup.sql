-- Recria o schema para manter a execução independente dos experimentos anteriores.
DROP SCHEMA IF EXISTS benchmark_r04 CASCADE;

CREATE SCHEMA benchmark_r04;

CREATE TABLE benchmark_r04.customers (
    id bigint PRIMARY KEY,
    name text NOT NULL,
    email text NOT NULL
) WITH (autovacuum_enabled = false);

-- Os nomes e e-mails de um milhão de clientes são únicos e determinísticos.
INSERT INTO benchmark_r04.customers (id, name, email)
SELECT n,
       'Customer ' || n,
       'user' || n || '@example.com'
FROM generate_series(1, 1000000) AS series(n);

-- O índice em email não atende diretamente ao filtro em lower(email).
CREATE INDEX customers_email_idx ON benchmark_r04.customers (email);

-- A coleta de estatísticas é explícita porque o autovacuum está desativado.
ANALYZE benchmark_r04.customers;
