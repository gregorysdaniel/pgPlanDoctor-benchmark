# Heurísticas selecionadas

As seis heurísticas ajudam a investigar estimativas, métodos de acesso, filtros, ordenação e trabalho repetido em junções no PostgreSQL. Cada uma associa um sinal do plano a uma mudança que pode ser avaliada. O ganho de desempenho depende das condições de execução.

<a id="r01"></a>

## R01 — Divergência na estimativa de linhas

**Sinal** — Há uma diferença grande entre as quantidades estimada e observada de linhas por execução. Por exemplo, um operador retorna 100 vezes a quantidade estimada.

**O que investigar** — Atualizar as estatísticas e criar estatísticas estendidas para colunas correlacionadas.

**Limitações** — Uma estimativa mais precisa pode manter o mesmo plano e tempo de execução. Avalie separadamente operadores cuja saída foi consumida apenas em parte, como alguns filhos de `Limit`.

[Estatísticas do planejador](https://www.postgresql.org/docs/17/planner-stats.html)

<a id="r02"></a>

## R02 — Leitura ampla com filtro seletivo

**Sinal** — Um `Seq Scan` descarta uma quantidade grande de linhas, tanto em números absolutos quanto em proporção. Por exemplo, examina um milhão de linhas para retornar 100.

**O que investigar** — Avaliar um índice compatível com o filtro. Comparar o trabalho de acesso às linhas, o tempo de execução e os buffers.

**Limitações** — Tabelas pequenas podem se beneficiar de uma leitura sequencial. Confira os índices existentes antes de concluir que falta um índice. Índices ocupam espaço e aumentam o custo das escritas.

[Introdução aos índices](https://www.postgresql.org/docs/17/indexes-intro.html)

<a id="r03"></a>

## R03 — Muitas linhas descartadas por um filtro residual após acesso por índice

**Sinal** — Um `Index Scan` usa uma condição em `Index Cond` e descarta muitos candidatos por outra condição em `Filter`.

**O que investigar** — Avaliar um índice composto que atenda às duas condições, como cliente e status.

**Limitações** — A ordem das colunas depende dos predicados e dos índices existentes. A presença de um filtro residual, por si só, não justifica uma mudança. Índices compostos têm custos de armazenamento e manutenção.

[Índices com várias colunas](https://www.postgresql.org/docs/17/indexes-multicolumn.html)

<a id="r04"></a>

## R04 — Expressão no filtro de uma leitura ampla

**Sinal** — O filtro usa uma expressão como `lower(email)` em uma leitura ampla que descarta muitas linhas.

**O que investigar** — Avaliar um índice sobre a expressão usada no filtro. Um índice em `email` e um índice em `lower(email)` armazenam chaves diferentes.

**Limitações** — A presença de uma função, por si só, não indica um problema. Removê-la pode mudar o resultado da consulta. Índices sobre expressões têm custos de armazenamento, avaliação da expressão e manutenção.

[Índices sobre expressões](https://www.postgresql.org/docs/17/indexes-expressional.html)

<a id="r05"></a>

## R05 — Ordenação de muitas linhas para retornar poucas

**Sinal** — Um `Limit` está acima de um `Sort` que recebe muito mais linhas do que o limite solicitado.

**O que investigar** — Avaliar um índice compatível com a ordenação e os filtros, que permita encerrar a leitura mais cedo.

**Limitações** — O benefício depende dos filtros e da quantidade solicitada de linhas. Preserve o resultado esperado da consulta ao avaliar o uso de `LIMIT`. O índice também aumenta o custo de armazenamento e escrita.

[Índices e ORDER BY](https://www.postgresql.org/docs/17/indexes-ordering.html)

<a id="r06"></a>

## R06 — Acessos repetidos e custosos no ramo interno de uma junção

**Sinal** — O ramo interno de um `Nested Loop` apresenta muitos `loops` e trabalho acumulado significativo.

**O que investigar** — Avaliar um índice compatível com a condição de junção para reduzir o custo de cada busca.

**Limitações** — Muitas buscas rápidas podem ser eficientes. `Memoize` e `Materialize` podem reaproveitar resultados. Confira o trabalho efetivamente repetido antes de recomendar outro algoritmo de junção. Novos índices também têm custo de manutenção.

[Junções e métricas de execução](https://www.postgresql.org/docs/17/using-explain.html)
