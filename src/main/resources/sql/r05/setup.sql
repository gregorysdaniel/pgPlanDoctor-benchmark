-- Recria o schema para manter a execução independente dos experimentos anteriores.
DROP SCHEMA IF EXISTS benchmark_r05 CASCADE;

CREATE SCHEMA benchmark_r05;

CREATE TABLE benchmark_r05.orders (
    id bigint PRIMARY KEY,
    customer_id integer NOT NULL,
    created_at timestamp NOT NULL,
    amount numeric(12, 2) NOT NULL
) WITH (autovacuum_enabled = false);

-- O multiplicador 7919 é coprimo a um milhão e permuta as datas distintas.
-- O divisor define a quantidade de pedidos por data.
INSERT INTO benchmark_r05.orders (id, customer_id, created_at, amount)
SELECT n,
       1 + (n % 10000)::integer,
       timestamp '2024-01-01 00:00:00'
           + (1 + (((n::bigint - 1) * ${date_multiplier}) % 1000000) / ${rows_per_timestamp}) * interval '1 second',
       ((n % 100000) + 1)::numeric / 100
FROM generate_series(1, 1000000) AS series(n)
ORDER BY n;

-- A coleta de estatísticas é explícita porque o autovacuum está desativado.
ANALYZE benchmark_r05.orders;
