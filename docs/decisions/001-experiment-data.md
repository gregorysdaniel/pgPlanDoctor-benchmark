# 001 — Recriação dos dados de cada experimento

**Estado** — Aceita

## Contexto

Um índice ou objeto de estatísticas de uma execução anterior pode alterar a condição inicial do próximo experimento.

## Decisão

Cada script de preparação remove e recria o próprio schema, carrega dados sintéticos gerados de forma determinística e prepara os índices e as estatísticas iniciais. O catálogo define três cenários por heurística com o mesmo volume de dados e diferentes distribuições. Cada cenário tem sua própria preparação e as duas condições usam os mesmos dados.

## Consequências

Os experimentos podem ser executados em qualquer ordem. Execuções simultâneas do mesmo experimento no mesmo banco podem invalidar os resultados uma da outra. Os cenários permitem comparar distribuições controladas dentro da mesma heurística, com os parâmetros registrados no contexto.
