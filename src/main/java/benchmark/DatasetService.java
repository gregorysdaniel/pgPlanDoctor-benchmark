package benchmark;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class DatasetService {
    private DatasetService() {}

    public record Scenario(int number, String description, Map<String, Integer> parameters) {
        public Scenario {
            parameters = Map.copyOf(parameters);
        }
    }

    public static List<Scenario> scenarios(String experiment) {
        return switch (experiment) {
            case "r01" -> List.of(
                    new Scenario(1, "1,000,000 customers; fully dependent country and currency; 10,000 matching rows",
                            Map.of("dependent_percent", 100)),
                    new Scenario(2, "1,000,000 customers; 50% dependent and 50% independent pairs; 5,050 matching rows",
                            Map.of("dependent_percent", 50)),
                    new Scenario(3, "1,000,000 customers; independent country and currency; 100 matching rows",
                            Map.of("dependent_percent", 0)));
            case "r02" -> List.of(
                    new Scenario(1, "1,000,000 orders; 100 for customer 1 and 500,000 for customer 2",
                            Map.of("target_rows", 100, "heavy_rows", 500000, "other_customers", 10000)),
                    new Scenario(2, "1,000,000 orders; 10,000 customers with 100 orders each",
                            Map.of("target_rows", 100, "heavy_rows", 100, "other_customers", 9998)),
                    new Scenario(3, "1,000,000 orders; 500,000 for customer 1 (50%), 250,000 for customer 2",
                            Map.of("target_rows", 500000, "heavy_rows", 250000, "other_customers", 10000)));
            case "r03" -> List.of(
                    new Scenario(1, "1,000,000 orders; 20,000 for customer 1; 20 pending (0.1%)",
                            Map.of("pending_rows", 20)),
                    new Scenario(2, "1,000,000 orders; 20,000 for customer 1; 2,000 pending (10%)",
                            Map.of("pending_rows", 2000)),
                    new Scenario(3, "1,000,000 orders; 20,000 for customer 1; 18,000 pending (90%)",
                            Map.of("pending_rows", 18000)));
            case "r04" -> List.of(
                    new Scenario(1, "1,000,000 customers; unique lowercase emails; 1 matching row",
                            Map.of("matching_emails", 1)),
                    new Scenario(2, "1,000,000 customers; 10,000 share the searched email (1%)",
                            Map.of("matching_emails", 10000)),
                    new Scenario(3, "1,000,000 customers; 100,000 share the searched email (10%)",
                            Map.of("matching_emails", 100000)));
            case "r05" -> List.of(
                    new Scenario(1, "1,000,000 orders; unique ascending timestamps",
                            Map.of("date_multiplier", 1, "rows_per_timestamp", 1)),
                    new Scenario(2, "1,000,000 orders; unique timestamps in permuted order",
                            Map.of("date_multiplier", 7919, "rows_per_timestamp", 1)),
                    new Scenario(3, "1,000,000 orders; 100 orders per timestamp",
                            Map.of("date_multiplier", 1, "rows_per_timestamp", 100)));
            case "r06" -> List.of(
                    new Scenario(1, "1,000 customers; 100,000 orders; 10,000 for customers 1 through 100 (10%)",
                            Map.of("target_slots", 100)),
                    new Scenario(2, "1,000 customers; 100,000 orders; 1,000 for customers 1 through 100 (1%)",
                            Map.of("target_slots", 10)),
                    new Scenario(3, "1,000 customers; 100,000 orders; 50,000 for customers 1 through 100 (50%)",
                            Map.of("target_slots", 500)));
            default -> throw new IllegalArgumentException("Unknown experiment: " + experiment);
        };
    }

    public static String prepareSetup(String experiment, Scenario scenario, Results results) throws IOException {
        if (!scenarios(experiment).contains(scenario)) {
            throw new IllegalArgumentException("Scenario does not belong to experiment: " + experiment);
        }
        results.record("scenario", Integer.toString(scenario.number()));
        results.record("dataset", scenario.description());
        results.record("dataset_parameters", new TreeMap<>(scenario.parameters()).toString());
        String setup = ExperimentUtils.readResource(DatasetService.class, "/sql/" + experiment + "/setup.sql");
        for (var parameter : scenario.parameters().entrySet()) {
            setup = setup.replace("${" + parameter.getKey() + "}", parameter.getValue().toString());
        }
        if (setup.contains("${")) {
            throw new IllegalArgumentException("Missing dataset parameter for " + experiment + ", scenario " + scenario.number());
        }
        return setup;
    }
}
