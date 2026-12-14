# Orientações para agentes

## Projeto

Este benchmark usa Java 17 e PostgreSQL 17 para comparar planos de execução antes e depois de mudanças em índices ou estatísticas.

Consulte o `README.md` para configurar e executar o programa, `docs/architecture.md` para entender o fluxo de execução e `core_heuristics.md` para conferir a justificativa dos experimentos. Concentre as instruções neste arquivo. O Codex o lê diretamente e o Claude Code o importa por meio de `CLAUDE.md`.

## Idioma

- Use inglês para novos identificadores de código e mensagens de commit. Mantenha os commits curtos e em minúsculas.
- Preserve a grafia dos termos técnicos, nomes de APIs e operadores do PostgreSQL.
- Mantenha em inglês as mensagens do programa, os rótulos das execuções e o contexto gravado com os resultados. Preserve a saída original do PostgreSQL.

## Continuidade entre sessões

- Comece com `git status --short --branch` neste repositório. Confira as mudanças existentes e preserve o trabalho de outras sessões.
- Ao retomar uma tarefa, confira o registro em `docs/tasks/active/`, o código atual e os arquivos de resultados disponíveis. Uma execução interrompida pode deixar um diretório incompleto.
- Se o trabalho precisar passar para outra sessão, copie `docs/tasks/template.md` para `docs/tasks/active/<tarefa>.md` ou atualize o registro existente. Inclua o próximo passo, as verificações realizadas e as medições pendentes. Dispense o registro para mudanças concluídas na mesma sessão.
- Ao trocar de máquina ou de cópia de trabalho, confira se o registro e as alterações estão disponíveis no destino. O Git não transfere resultados ignorados nem configurações locais. Mantenha credenciais, planos completos e conversas fora dos registros.
- Para tarefas simultâneas, prefira uma branch e uma worktree por tarefa. O projeto Compose padrão é compartilhado. Coordene o uso do banco antes de executar experimentos ou parar serviços. Consulte `docs/tasks/README.md` para isolar os ambientes.
- Ao concluir uma tarefa, retire seu registro de `active/` e preserve decisões arquiteturais duradouras em `docs/decisions/`.

## Código e experimentos

- Mantenha a correspondência de R01 a R06 entre o menu, as classes, os diretórios SQL, o README, o catálogo de heurísticas e o pgPlanDoctor. A aplicação web define os limiares de detecção. O benchmark avalia as mudanças propostas.
- Confira o destino da conexão antes de executar. Cada script de preparação remove o schema do experimento com `CASCADE`. Use o banco dedicado ao benchmark e limite a recriação ao schema do experimento.
- Mantenha as consultas e os scripts SQL em `src/main/resources/sql/r01` a `r06`.
- Preserve a geração determinística dos dados, a recriação do schema e os mesmos parâmetros nas duas condições.
- Mantenha um aquecimento e cinco medições por condição. Registre mudanças no protocolo tanto no README quanto no contexto salvo a cada execução.
- Preserve os planos completos de `EXPLAIN (ANALYZE, BUFFERS)` e os resultados existentes.
- Diferencie a hipótese do experimento dos resultados medidos.

## Documentação e comentários

- Descreva o comportamento atual, as instruções de execução e as limitações experimentais.
- Reserve os comentários para decisões ou condições experimentais que o código não explica por si só.
- Mantenha as referências técnicas junto às heurísticas correspondentes.

## Validação

- Execute `git diff --check` e informe quais verificações realizou. Mantenha `target/`, os resultados locais e o arquivo `.env` fora do versionamento.
- Execute `mvn package` com o JDK 17. Refaça o build após editar scripts SQL, pois eles fazem parte do JAR.
- Ao alterar um experimento, execute-o no banco do Compose e confira os scripts, o contexto e os seis planos por condição no diretório de resultados.
