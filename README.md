# Benchmark do PostgreSQL

Este programa em Java 17 avalia seis heurísticas de otimização de consultas no PostgreSQL. Cada experimento executa a mesma consulta antes e depois de uma mudança em índices ou estatísticas e salva os planos completos de `EXPLAIN (ANALYZE, BUFFERS)`.

O projeto reúne scripts, condições de execução e resultados para a análise experimental de um Trabalho de Conclusão de Curso. O [catálogo de heurísticas](core_heuristics.md) descreve os sinais a investigar nos planos e as recomendações avaliadas.

## Como executar

Instale o JDK 17, o Maven 3.8 ou superior e o Docker Compose. Se houver mais de um JDK instalado, configure `JAVA_HOME` para o JDK 17.

Na raiz do projeto, execute os comandos abaixo.

```bash
docker compose up -d --wait
mvn clean package
java -jar target/benchmark.jar
```

Escolha uma opção de **1 a 6** para executar um experimento ou **0** para sair. O programa prepara os dados e recria o schema do experimento escolhido. Use um banco dedicado ao benchmark.

Para parar o banco, execute `docker compose stop`.

## Experimentos

| Opção | Heurística | Dados | Condição inicial | Mudança |
|---|---|---|---|---|
| 1 | [R01 — estimativas de cardinalidade](core_heuristics.md#r01) | Um milhão de clientes e 100 pares correlacionados de país e moeda | Estatísticas padrão | Criar estatísticas de dependência e executar `ANALYZE` |
| 2 | [R02 — filtro seletivo](core_heuristics.md#r02) | Um milhão de pedidos, dos quais 100 pertencem ao cliente consultado | Sem índice por cliente | Criar um índice em `customer_id` |
| 3 | [R03 — filtro residual](core_heuristics.md#r03) | Um milhão de pedidos, dos quais 20.000 pertencem ao cliente consultado e 20 desses estão pendentes | Índice apenas em `customer_id` | Adicionar um índice composto em `customer_id` e `status`, mantendo o original |
| 4 | [R04 — função no filtro](core_heuristics.md#r04) | Um milhão de clientes com e-mails únicos | Índice em `email` | Adicionar um índice em `lower(email)`, manter o original e executar `ANALYZE` |
| 5 | [R05 — ordenação com LIMIT](core_heuristics.md#r05) | Um milhão de pedidos com datas e identificadores, dos quais a consulta retorna os 10 mais recentes | Sem índice compatível com a ordenação | Adicionar um índice na ordem solicitada |
| 6 | [R06 — buscas repetidas em uma junção](core_heuristics.md#r06) | 1.000 clientes e 100.000 pedidos, com totais para os 100 primeiros clientes | Sem índice em `orders.customer_id` | Adicionar um índice em `orders.customer_id` |

Cada heurística usa um conjunto fixo de dados sintéticos gerados de forma determinística. A distribuição dos dados favorece a mudança proposta e evidencia o problema em estudo.

R05 usa `ORDER BY created_at DESC, id DESC` e `LIMIT 10` nas duas condições. R06 calcula um total por cliente com `JOIN LATERAL` e mantém habilitados os métodos de junção do PostgreSQL.

## Protocolo de execução

1. Registrar a hipótese, os parâmetros, os scripts e as configurações do banco.
2. Recriar o schema do experimento com os dados, índices e estatísticas da condição inicial.
3. Executar a consulta uma vez para aquecimento e cinco vezes para medição.
4. Aplicar a mudança e registrar os índices ou as estatísticas resultantes.
5. Repetir a consulta com os mesmos parâmetros, novamente com um aquecimento e cinco medições.

Os dados permanecem iguais nas duas condições. As medições excluem a preparação dos dados, a criação de índices e a coleta de estatísticas. Cada experimento recria apenas o próprio schema, de `benchmark_r01` a `benchmark_r06`.

A sessão desativa o paralelismo das consultas e a compilação JIT. As tabelas experimentais têm `autovacuum` e `autoanalyze` desativados. Os scripts executam `ANALYZE` explicitamente. A conexão JDBC usa `prepareThreshold=0`. O programa registra a versão do PostgreSQL e as configurações de paralelismo e JIT junto aos resultados.

O cache permanece entre as condições. A preparação dos dados e a criação de índices também podem aquecê-lo.

## Resultados

Cada execução cria um diretório em `results/<experimento>-<data e hora em UTC>/` com seis arquivos.

- `context.txt` registra a hipótese, os dados, os parâmetros, a versão do banco, as configurações e os índices ou estatísticas de cada condição.
- `setup.sql`, `query.sql` e `optimization.sql` são cópias dos scripts utilizados.
- `before.txt` e `after.txt` contêm os planos completos antes e depois da mudança.

Cada arquivo de planos contém seis execuções, identificadas como `WARMUP 1` e `MEASUREMENT 1` a `MEASUREMENT 5`. O programa exibe os planos no terminal e os salva em UTF-8. Repetir um experimento cria outro diretório e preserva os resultados anteriores.

## Análise e limitações

A análise dos planos é manual. Compare as linhas estimadas e observadas, os filtros, os métodos de acesso, os tempos de execução e os buffers entre as condições. As cinco medições mostram a variação dos tempos em cada condição.

Considere o número de `loops` ao avaliar trabalho repetido. Os tempos dos nós pais incluem o trabalho dos filhos. Somá-los pode contar o mesmo tempo mais de uma vez. Em R06, confira também se houve reaproveitamento por `Memoize` ou `Materialize`.

Um resultado favorável vale para as condições estudadas. Repetir o experimento com os mesmos dados não demonstra que o benefício se estende a outras consultas ou distribuições. O benchmark não mede o custo de manutenção dos índices durante operações de escrita.

O programa registra os planos mesmo quando a mudança não melhora o desempenho. A avaliação do ganho e a comparação entre heurísticas ficam a cargo de quem analisa os resultados.

Consulte as referências no [catálogo de heurísticas](core_heuristics.md) e a documentação do PostgreSQL sobre [EXPLAIN](https://www.postgresql.org/docs/17/sql-explain.html) e [leitura de planos](https://www.postgresql.org/docs/17/using-explain.html).

## Configuração da conexão

O Compose inicia o PostgreSQL 17 em `localhost:55432`, com o banco `benchmark_experiments`, o usuário `benchmark` e a senha `benchmark_local`. A porta fica acessível apenas pela interface de loopback.

O programa Java aceita as seguintes variáveis de ambiente.

| Variável | Valor padrão |
|---|---|
| `BENCHMARK_DB_HOST` | `localhost` |
| `BENCHMARK_DB_PORT` | `55432` |
| `BENCHMARK_DB_USER` | `benchmark` |
| `BENCHMARK_DB_PASSWORD` | `benchmark_local` |
| `BENCHMARK_RESULTS_DIR` | `results` |

O nome do banco é fixo. Para personalizar a porta ou a senha do Compose, copie `.env.example` para `.env` e edite os valores. Exporte as mesmas variáveis antes de iniciar o programa Java.

```bash
set -a
. ./.env
set +a
```

O Compose lê `.env` automaticamente. Alterar a senha nesse arquivo não atualiza a senha de um banco em um volume já existente.

## Estrutura do projeto

- `src/main/java/benchmark/` reúne o menu, a conexão JDBC e a gravação dos resultados.
- `src/main/java/benchmark/experiments/` contém as classes de R01 a R06.
- `src/main/resources/sql/` contém os scripts de preparação, consulta e otimização de cada experimento. Refaça o build após editá-los.
- O [catálogo de heurísticas](core_heuristics.md) apresenta sinais, recomendações, limitações e referências.
- A [documentação de arquitetura](docs/architecture.md) descreve o fluxo de execução e as decisões que orientam o protocolo.
- A seção de [tarefas em andamento](docs/tasks/README.md) descreve os registros de tarefas e o isolamento do banco entre worktrees.
