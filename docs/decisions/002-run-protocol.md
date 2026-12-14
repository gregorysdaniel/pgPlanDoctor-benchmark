# 002 — Comparação de duas condições na mesma sessão

**Estado** — Aceita

## Contexto

Diferenças nos parâmetros da consulta, nas configurações da sessão ou no custo da preparação podem dificultar a identificação do efeito da mudança proposta.

## Decisão

Executar a mesma consulta com os mesmos parâmetros antes e depois da mudança, em uma única conexão. Separar a preparação e a otimização da execução da consulta. Registrar um aquecimento e cinco medições por condição.

## Consequências

As medições mostram a variação dos tempos em cada condição. A ordem fixa e o cache compartilhado podem favorecer a segunda condição. Os tempos da consulta excluem o custo de criação e manutenção dos índices. O [protocolo](../../README.md#protocolo-de-execução) documenta as configurações da sessão.
