# 001 — Recriação dos dados de cada experimento

**Estado** — Aceita

## Contexto

Um índice ou objeto de estatísticas de uma execução anterior pode alterar a condição inicial do próximo experimento.

## Decisão

Cada script de preparação remove e recria o próprio schema, carrega dados sintéticos gerados de forma determinística e prepara os índices e as estatísticas iniciais. As duas condições usam os mesmos dados.

## Consequências

Os experimentos podem ser executados em qualquer ordem. Execuções simultâneas do mesmo experimento no mesmo banco podem invalidar os resultados uma da outra. Cada conjunto de dados favorece a hipótese estudada, o que limita as conclusões sobre outras distribuições.
