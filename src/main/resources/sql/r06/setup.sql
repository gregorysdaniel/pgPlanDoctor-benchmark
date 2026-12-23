-- Recria o schema para manter a execução independente dos experimentos anteriores.
DROP SCHEMA IF EXISTS benchmark_r06 CASCADE;

CREATE SCHEMA benchmark_r06;

CREATE TABLE benchmark_r06.customers (
    id integer PRIMARY KEY,
    name text NOT NULL
) WITH (autovacuum_enabled = false);

CREATE TABLE benchmark_r06.orders (
    id bigint PRIMARY KEY,
    customer_id integer NOT NULL REFERENCES benchmark_r06.customers(id),
    amount numeric(12, 2) NOT NULL
) WITH (autovacuum_enabled = false);

-- Cada bloco de 1.000 pedidos destina target_slots pedidos aos clientes de 1 a 100.
-- O deslocamento por bloco equilibra a distribuição dos pedidos entre os clientes de cada grupo.
INSERT INTO benchmark_r06.customers (id, name)
SELECT n, 'Customer ' || n
FROM generate_series(1, 1000) AS series(n);

INSERT INTO benchmark_r06.orders (id, customer_id, amount)
SELECT n,
       CASE WHEN slot < ${target_slots}
            THEN 1 + ((block * ${target_slots} + slot) % 100)::integer
            ELSE 101 + ((block * (1000 - ${target_slots}) + slot - ${target_slots}) % 900)::integer END,
       ((n % 100000) + 1)::numeric / 100
FROM (
    SELECT n, (n - 1) / 1000 AS block, (n - 1) % 1000 AS slot
    FROM generate_series(1, 100000) AS series(n)
) AS orders;

-- Sem índice em customer_id, espera-se que cada busca interna percorra todos os pedidos.
ANALYZE benchmark_r06.customers;
ANALYZE benchmark_r06.orders;
