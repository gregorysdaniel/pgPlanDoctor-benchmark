-- Recria o schema para manter a execução independente dos experimentos anteriores.
DROP SCHEMA IF EXISTS benchmark_r01 CASCADE;

CREATE SCHEMA benchmark_r01;

CREATE TABLE benchmark_r01.customers (
    id bigint PRIMARY KEY,
    country_id integer NOT NULL,
    currency_id integer NOT NULL,
    name text NOT NULL
) WITH (autovacuum_enabled = false);

-- Um milhão de clientes distribuídos igualmente entre 100 países.
-- Cada país usa uma única moeda, o que correlaciona country_id e currency_id.
-- A consulta com o par (1, 1) retorna 10.000 linhas.
INSERT INTO benchmark_r01.customers (id, country_id, currency_id, name)
SELECT n,
       1 + ((n - 1) % 100)::integer,
       1 + ((n - 1) % 100)::integer,
       'Customer ' || n
FROM generate_series(1, 1000000) AS series(n);

-- A condição inicial usa apenas estatísticas padrão de cada coluna.
ANALYZE benchmark_r01.customers;
