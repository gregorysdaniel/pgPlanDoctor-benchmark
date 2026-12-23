package benchmark;

import benchmark.experiments.R01Experiment;
import benchmark.experiments.R02Experiment;
import benchmark.experiments.R03Experiment;
import benchmark.experiments.R04Experiment;
import benchmark.experiments.R05Experiment;
import benchmark.experiments.R06Experiment;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Config config = Config.fromEnvironment();

        try (final Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (true) {
                System.out.println("\nSelect an experiment:");
                System.out.println("1. R01 — cardinality estimates");
                System.out.println("2. R02 — selective filter: compare without/with a customer index");
                System.out.println("3. R03 — single-column versus composite index");
                System.out.println("4. R04 — function in a filter and expression index");
                System.out.println("5. R05 — sorting with LIMIT");
                System.out.println("6. R06 — repeated lookups in a join");
                System.out.println("0. Exit");
                System.out.print("> ");
                if (!input.hasNextLine()) return;
                String option = input.nextLine().trim();
                if (option.equals("0")) return;
                if (!option.matches("[1-6]")) {
                    System.out.println("Invalid option.");
                    continue;
                }

                DatasetService.Scenario scenario = selectScenario(input, "r0" + option);
                if (scenario == null) continue;
                System.out.println("\nRunning scenario " + scenario.number() + ": " + scenario.description());

                switch (option) {
                    case "1" -> new R01Experiment(config).run(scenario);
                    case "2" -> new R02Experiment(config).run(scenario);
                    case "3" -> new R03Experiment(config).run(scenario);
                    case "4" -> new R04Experiment(config).run(scenario);
                    case "5" -> new R05Experiment(config).run(scenario);
                    case "6" -> new R06Experiment(config).run(scenario);
                }
            }
        }
    }

    private static DatasetService.Scenario selectScenario(Scanner input, String experiment) {
        List<DatasetService.Scenario> scenarios = DatasetService.scenarios(experiment);
        while (true) {
            System.out.println("\nSelect a dataset scenario for " + experiment.toUpperCase(Locale.ROOT) + ":");
            for (DatasetService.Scenario scenario : scenarios) {
                System.out.println(scenario.number() + ". " + scenario.description());
            }
            System.out.println("0. Back");
            System.out.print("> ");
            if (!input.hasNextLine()) return null;

            int option;
            try {
                option = Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Invalid option.");
                continue;
            }
            if (option == 0) return null;
            if (option < 0 || option > scenarios.size()) {
                System.out.println("Invalid option.");
                continue;
            }

            return scenarios.get(option - 1);
        }
    }
}
