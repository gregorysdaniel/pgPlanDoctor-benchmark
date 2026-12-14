-- Recria o schema para manter a execução independente dos experimentos anteriores.
DROP SCHEMA IF EXISTS benchmark_r03 CASCADE;

CREATE SCHEMA benchmark_r03;

CREATE TABLE benchmark_r03.orders (
    id bigint PRIMARY KEY,
    customer_id integer NOT NULL,
    status text NOT NULL,
    created_at timestamp NOT NULL,
    amount numeric(12, 2) NOT NULL
) WITH (autovacuum_enabled = false);

-- O cliente 1 tem 20.000 pedidos, dos quais apenas 20 estão pendentes.
-- Os demais pedidos ficam em blocos de 98, em ordem crescente de cliente.
-- Essa organização favorece um Index Scan por cliente com filtro residual em status.
INSERT INTO benchmark_r03.orders (id, customer_id, status, created_at, amount)
SELECT n,
       CASE WHEN n <= 20000 THEN 1 ELSE 2 + ((n - 20001) / 98)::integer END,
       CASE WHEN n <= 20 THEN 'pending' ELSE 'completed' END,
       timestamp '2024-01-01 00:00:00' + n * interval '1 second',
       ((n % 100000) + 1)::numeric / 100
FROM generate_series(1, 1000000) AS series(n);

-- Na condição inicial, o índice de uma coluna permite localizar os pedidos por cliente.
CREATE INDEX orders_customer_id_idx ON benchmark_r03.orders (customer_id);

-- A coleta de estatísticas é explícita porque o autovacuum está desativado.
ANALYZE benchmark_r03.orders;
