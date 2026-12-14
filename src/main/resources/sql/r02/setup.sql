-- Recria o schema para manter a execução independente dos experimentos anteriores.
DROP SCHEMA IF EXISTS benchmark_r02 CASCADE;

CREATE SCHEMA benchmark_r02;

CREATE TABLE benchmark_r02.orders (
    id bigint PRIMARY KEY,
    customer_id integer NOT NULL,
    status text NOT NULL,
    created_at timestamp NOT NULL,
    amount numeric(12, 2) NOT NULL
) WITH (autovacuum_enabled = false);

-- A distribuição de um milhão de pedidos é determinística.
-- O cliente 1 tem apenas 100 pedidos e o cliente 2 tem 500.000.
-- Os demais pedidos são distribuídos entre os outros clientes.
INSERT INTO benchmark_r02.orders (id, customer_id, status, created_at, amount)
SELECT n,
       CASE WHEN n <= 100 THEN 1
            WHEN n <= 500100 THEN 2
            ELSE 3 + (n % 10000)::integer END,
       CASE WHEN n % 4 = 0 THEN 'pending' ELSE 'completed' END,
       timestamp '2024-01-01 00:00:00' + n * interval '1 second',
       ((n % 100000) + 1)::numeric / 100
FROM generate_series(1, 1000000) AS series(n);

-- A coleta de estatísticas é explícita porque o autovacuum está desativado.
ANALYZE benchmark_r02.orders;
