# Tarefas em andamento

Os [registros ativos](active/) descrevem o trabalho que passa de uma sessão para outra. O [modelo](template.md) identifica os experimentos afetados, as evidências disponíveis e o próximo passo. Uma pasta com apenas `.gitkeep` indica que não há tarefas registradas nesta cópia.

A branch contém as alterações e os registros incluídos em commits. Arquivos sem commit permanecem na cópia de trabalho original. O identificador de uma execução corresponde a um diretório local em `BENCHMARK_RESULTS_DIR`. Os resultados ficam fora do histórico do Git.

## Trabalho em paralelo

Worktrees distintas separam o código e os diretórios locais padrão de build e resultados. Por padrão, a [configuração do Compose](../../compose.yaml) usa o mesmo nome de projeto, porta e volume de banco em todas as cópias. Executar novamente a preparação no mesmo schema remove os dados da execução anterior.

Uma segunda worktree pode usar um projeto Compose distinto e uma porta livre na máquina. O exemplo usa as [configurações locais padrão](../../README.md#configuração-da-conexão), exceto pela porta, e o JDK 17.

```bash
git worktree add -b review/r03 ../benchmark-r03 HEAD
cd ../benchmark-r03
export BENCHMARK_DB_PORT=55433
docker compose -p benchmark-r03 up -d --wait
mvn package
java -jar target/benchmark.jar
docker compose -p benchmark-r03 stop
```

O nome do projeto isola o volume do Compose. A porta exportada direciona o Compose e o programa Java para a mesma instância. Ao retomar o trabalho em outro terminal, use a mesma porta e o mesmo nome de projeto. Como os bancos ainda disputam os recursos da máquina, faça as medições de tempo em momentos distintos.
