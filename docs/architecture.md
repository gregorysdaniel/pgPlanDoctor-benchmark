# Arquitetura do benchmark

O benchmark é um programa independente em Java 17. Ele executa experimentos no PostgreSQL 17 e grava os planos em texto e em JSON para análise. Os identificadores R01 a R06 são os mesmos do [pgPlanDoctor](https://github.com/gregorysdaniel/pgPlanDoctor). A aplicação web analisa planos em JSON. Os planos em texto salvos pelo benchmark servem para leitura direta e os planos em JSON, para processamento por ferramentas.

## Da seleção no menu à gravação dos resultados

1. [Main](../src/main/java/benchmark/Main.java) lê a configuração em [Config](../src/main/java/benchmark/Config.java) uma vez, na inicialização. Depois de escolher um [experimento](../src/main/java/benchmark/experiments/), o usuário seleciona um dos três cenários predefinidos em [DatasetService](../src/main/java/benchmark/DatasetService.java). Os cenários de cada heurística têm o mesmo volume de dados e variam a distribuição.
2. O experimento cria um diretório por meio de [Results](../src/main/java/benchmark/Results.java) e registra a hipótese, os parâmetros e o protocolo. O serviço registra o cenário e substitui os parâmetros numéricos do catálogo no modelo de `setup.sql`. O experimento carrega também os scripts de consulta e otimização e salva cópias dos três [scripts SQL](../src/main/resources/sql/) que serão executados. Mudanças nos scripts originais entram em vigor após um novo build.
3. [Database](../src/main/java/benchmark/Database.java) abre uma conexão JDBC com `prepareThreshold=0`. [ExperimentUtils](../src/main/java/benchmark/ExperimentUtils.java) define `max_parallel_workers_per_gather = 0` e `jit = off` e registra a versão do servidor e as configurações da sessão.
4. O experimento executa `setup.sql`, registra o estado inicial e passa `query.sql` e seus parâmetros para `runCondition`. Depois executa `optimization.sql`, registra o novo estado e repete a consulta na mesma conexão. R01 registra os objetos de estatísticas. R02 a R06 registram os índices da tabela em estudo.
5. O aquecimento e as medições de cada condição usam um único `PreparedStatement`. O programa exibe e salva cada linha retornada por `EXPLAIN (ANALYZE, BUFFERS)`. Depois das medições, `runCondition` acrescenta `FORMAT JSON` ao `EXPLAIN` de `query.sql`, executa a consulta mais uma vez com os mesmos parâmetros e salva o plano em um arquivo próprio. O [protocolo de execução](../README.md#protocolo-de-execução) define quais execuções contam como medições.

## Como conferir uma execução

O caminho `<experimento>/scenario-<número>/<data>_<hora>/` identifica cada execução dentro do diretório de resultados. Como a gravação começa antes da abertura da conexão, uma falha pode deixar um diretório incompleto.

Uma execução completa inclui os [oito arquivos de resultados](../README.md#resultados), os registros do cenário e das duas condições em `context.txt`, seis planos completos em cada arquivo de texto, `before.txt` e `after.txt`, e um plano em cada arquivo JSON, `before.json` e `after.json`. Confira o conteúdo de cada plano. O programa grava o cabeçalho antes de executar a consulta.

## Decisões arquiteturais

- [001 — Recriação dos dados de cada experimento](decisions/001-experiment-data.md)
- [002 — Comparação de duas condições na mesma sessão](decisions/002-run-protocol.md)
- [003 — Preservação das evidências de cada execução](decisions/003-run-evidence.md)
