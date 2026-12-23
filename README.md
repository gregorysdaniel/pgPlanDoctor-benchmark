# Benchmark do PostgreSQL

Este programa em Java 17 avalia seis heurísticas de otimização de consultas no PostgreSQL. Cada experimento executa a mesma consulta antes e depois de uma mudança em índices ou estatísticas e salva os planos completos de `EXPLAIN (ANALYZE, BUFFERS)` em texto e em JSON.

O projeto reúne scripts, condições de execução e resultados para a análise experimental de um Trabalho de Conclusão de Curso. O [catálogo de heurísticas](core_heuristics.md) descreve os sinais a investigar nos planos e as recomendações avaliadas.

## Como executar

Instale o JDK 17, o Maven 3.8 ou superior e o Docker Compose. Se houver mais de um JDK instalado, configure `JAVA_HOME` para o JDK 17.

Na raiz do projeto, execute os comandos abaixo.

```bash
docker compose up -d --wait
mvn clean package
java -jar target/benchmark.jar
```

Escolha uma opção de **1 a 6** para selecionar um experimento ou **0** para sair. Em seguida, selecione uma das três opções de cenário para executar ou **0** para voltar. O programa prepara os dados e recria o schema a cada cenário. Use um banco dedicado ao benchmark.

Para parar o banco, execute `docker compose stop`.

## Experimentos

| Opção | Heurística | Volume de dados | Condição inicial | Mudança |
|---|---|---|---|---|
| 1 | [R01 — estimativas de cardinalidade](core_heuristics.md#r01) | Um milhão de clientes | Estatísticas padrão | Criar estatísticas de dependência e executar `ANALYZE` |
| 2 | [R02 — filtro seletivo](core_heuristics.md#r02) | Um milhão de pedidos | Sem índice por cliente | Criar um índice em `customer_id` |
| 3 | [R03 — filtro residual](core_heuristics.md#r03) | Um milhão de pedidos | Índice apenas em `customer_id` | Adicionar um índice composto em `customer_id` e `status`, mantendo o original |
| 4 | [R04 — função no filtro](core_heuristics.md#r04) | Um milhão de clientes | Índice em `email` | Adicionar um índice em `lower(email)`, manter o original e executar `ANALYZE` |
| 5 | [R05 — ordenação com LIMIT](core_heuristics.md#r05) | Um milhão de pedidos | Sem índice compatível com a ordenação | Adicionar um índice na ordem solicitada |
| 6 | [R06 — buscas repetidas em uma junção](core_heuristics.md#r06) | 1.000 clientes e 100.000 pedidos | Sem índice em `orders.customer_id` | Adicionar um índice em `orders.customer_id` |

Os cenários usam dados sintéticos gerados de forma determinística e variam as características relevantes para avaliar a recomendação sob diferentes condições.

R05 usa `ORDER BY created_at DESC, id DESC` e `LIMIT 10` nas duas condições. R06 calcula um total por cliente com `JOIN LATERAL` e mantém habilitados os métodos de junção do PostgreSQL.

### Cenários de dados

O menu oferece 18 cenários predefinidos, três por heurística. O `DatasetService` define os parâmetros passados ao `setup.sql`. Dentro de cada heurística, o volume de dados, a consulta, seus parâmetros e a otimização são os mesmos nos três cenários. R01 a R05 usam um milhão de registros cada. R06 usa 1.000 clientes e 100.000 pedidos.

| Heurística | Cenário 1 | Cenário 2 | Cenário 3 |
|---|---|---|---|
| R01 | Dependência completa entre país e moeda (10.000 correspondências) | Metade dos dados com dependência completa (5.050 correspondências) | Distribuição independente (100 correspondências) |
| R02 | 100 pedidos do cliente 1 e 500.000 do cliente 2 | 10.000 clientes com 100 pedidos cada | 500.000 pedidos do cliente 1 e 250.000 do cliente 2 |
| R03 | 20 pedidos pendentes entre os 20.000 do cliente (0,1%) | 2.000 pendentes (10%) | 18.000 pendentes (90%) |
| R04 | E-mails únicos, com uma correspondência | 10.000 correspondências (1%) | 100.000 correspondências (10%) |
| R05 | Datas distintas em ordem crescente | Mesmas datas em ordem permutada | 100 pedidos por data |
| R06 | 10.000 pedidos dos clientes consultados (10%) | 1.000 pedidos dos clientes consultados (1%) | 50.000 pedidos dos clientes consultados (50%) |

As variações avaliam a dependência entre colunas (R01), a seletividade e a assimetria das frequências (R02), a proporção de linhas descartadas pelo filtro residual (R03), a frequência do valor normalizado pesquisado (R04), a organização e a repetição das datas (R05) e a concentração de pedidos nos clientes consultados (R06). Em R04, os endereços compartilhados são sintéticos e permitem variar a seletividade do filtro `lower(email)`. Em R05, a permutação das datas é determinística.

## Protocolo de execução

1. Registrar a hipótese, o cenário, os parâmetros, os scripts e as configurações do banco.
2. Recriar o schema do experimento com os dados, índices e estatísticas da condição inicial.
3. Executar a consulta uma vez para aquecimento e cinco vezes para medição. Em seguida, executá-la mais uma vez, fora das medições, para obter o plano em JSON.
4. Aplicar a mudança e registrar os índices ou as estatísticas resultantes.
5. Repetir a consulta com os mesmos parâmetros, novamente com um aquecimento, cinco medições e a execução em JSON.

Os dados permanecem iguais nas duas condições. As medições excluem a preparação dos dados, a criação de índices e a coleta de estatísticas. Cada experimento recria apenas o próprio schema, de `benchmark_r01` a `benchmark_r06`.

A sessão desativa o paralelismo das consultas e a compilação JIT. As tabelas experimentais têm `autovacuum` e `autoanalyze` desativados. Os scripts executam `ANALYZE` explicitamente. A conexão JDBC usa `prepareThreshold=0`. O programa registra a versão do PostgreSQL e as configurações de paralelismo e JIT junto aos resultados.

O cache permanece entre as condições. A preparação dos dados e a criação de índices também podem aquecê-lo.

## Resultados

Os resultados são agrupados por experimento e cenário. Cada execução cria um diretório em `results/<experimento>/scenario-<número>/<data>_<hora>/` com oito arquivos. Os nomes seguem a ordem cronológica. A data e a hora usam o fuso da máquina, e o `context.txt` registra o início exato em UTC.

```text
results/
└── r02/
    └── scenario-1/
        └── 2026-12-23_15h19m12s/
            ├── context.txt
            ├── setup.sql
            ├── query.sql
            ├── optimization.sql
            ├── before.txt
            ├── before.json
            ├── after.txt
            └── after.json
```

- `context.txt` registra a hipótese, o cenário, os parâmetros de geração e de consulta, a versão do banco, as configurações e os índices ou estatísticas de cada condição.
- `setup.sql`, `query.sql` e `optimization.sql` são cópias dos scripts utilizados, com os parâmetros de geração já substituídos no `setup.sql`.
- `before.txt` e `after.txt` contêm os planos completos antes e depois da mudança.
- `before.json` e `after.json` contêm um plano completo por condição, na saída original de `EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON)`.

Cada arquivo de planos em texto contém seis execuções, identificadas como `WARMUP 1` e `MEASUREMENT 1` a `MEASUREMENT 5`. O programa exibe os planos no terminal e os salva em UTF-8. No caso do JSON, o terminal mostra apenas o nome do arquivo. Repetir um experimento cria outro diretório e preserva os resultados anteriores.

## Análise e limitações

A análise dos planos é manual. Compare as linhas estimadas e observadas, os filtros, os métodos de acesso, os tempos de execução e os buffers entre as condições. As cinco medições mostram a variação dos tempos em cada condição.

O plano em JSON vem de uma execução própria, e seus tempos diferem dos registrados em texto. Use-o para examinar a estrutura do plano ou processá-lo em outras ferramentas. Compare os tempos entre as condições pelas cinco medições.

Considere o número de `loops` ao avaliar trabalho repetido. Os tempos dos nós pais incluem o trabalho dos filhos. Somá-los pode contar o mesmo tempo mais de uma vez. Em R06, confira também se houve reaproveitamento por `Memoize` ou `Materialize`.

Um resultado favorável vale para as condições estudadas. Compare o efeito da otimização em cada cenário para avaliar sua sensibilidade às distribuições de dados. Os cenários cobrem um conjunto limitado de distribuições sintéticas. Em R02, R03 e R04, as linhas que atendem ao filtro ficam contíguas na tabela, o que reduz os buffers lidos pelo índice. Com linhas dispersas, o ganho pode ser menor. O benchmark não mede o custo de manutenção dos índices durante operações de escrita.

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

- `src/main/java/benchmark/` reúne o menu, o catálogo de cenários e a parametrização da geração de dados, a conexão JDBC e a gravação dos resultados.
- `src/main/java/benchmark/experiments/` contém as classes de R01 a R06.
- `src/main/resources/sql/` contém os scripts de preparação, consulta e otimização de cada experimento. Refaça o build após editá-los.
- O [catálogo de heurísticas](core_heuristics.md) apresenta sinais, recomendações, limitações e referências.
- A [documentação de arquitetura](docs/architecture.md) descreve o fluxo de execução e as decisões que orientam o protocolo.
- A seção de [tarefas em andamento](docs/tasks/README.md) descreve os registros de tarefas e o isolamento do banco entre worktrees.
