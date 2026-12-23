-- Recria o schema para manter a execução independente dos experimentos anteriores.
DROP SCHEMA IF EXISTS benchmark_r01 CASCADE;

CREATE SCHEMA benchmark_r01;

CREATE TABLE benchmark_r01.customers (
    id bigint PRIMARY KEY,
    country_id integer NOT NULL,
    currency_id integer NOT NULL,
    name text NOT NULL
) WITH (autovacuum_enabled = false);

-- Cada bloco independente de 10.000 linhas contém todas as combinações de país e moeda.
-- Nos blocos dependentes, o identificador da moeda coincide com o do país.
INSERT INTO benchmark_r01.customers (id, country_id, currency_id, name)
SELECT n,
       1 + ((n - 1) % 100)::integer,
       CASE WHEN (n - 1) / 10000 < ${dependent_percent}
            THEN 1 + ((n - 1) % 100)::integer
            ELSE 1 + (((n - 1) / 100) % 100)::integer END,
       'Customer ' || n
FROM generate_series(1, 1000000) AS series(n);

-- A condição inicial usa apenas estatísticas padrão de cada coluna.
ANALYZE benchmark_r01.customers;
