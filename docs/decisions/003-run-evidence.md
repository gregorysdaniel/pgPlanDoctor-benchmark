# 003 — Preservação das evidências de cada execução

**Estado** — Aceita

## Contexto

Uma mudança pode melhorar a estimativa de linhas e manter o tempo de execução. Um resumo de tempos omitiria detalhes dos operadores e dos buffers necessários para investigar esse resultado.

## Decisão

Guardar os planos completos em texto, os três scripts SQL executados e o contexto de execução em um novo diretório identificado pelo experimento, número do cenário, data e hora. Manter a hipótese separada das observações.

## Consequências

Cada execução preserva os scripts usados mesmo após mudanças nos arquivos originais. A análise manual permite investigar planos inesperados e variações de tempo. Como o Git ignora os diretórios de resultados locais, o acesso às evidências em outra máquina exige uma transferência separada.
