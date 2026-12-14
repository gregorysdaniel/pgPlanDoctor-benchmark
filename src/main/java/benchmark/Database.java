package benchmark;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class Database {
    public static Connection connect(Config config) throws SQLException {
        final Properties properties = new Properties();

        properties.setProperty("user", config.user());
        properties.setProperty("password", config.password());

        // Evita a troca automática para um plano genérico entre repetições.
        properties.setProperty("prepareThreshold", "0");

        return DriverManager.getConnection(config.jdbcUrl(), properties);
    }


    public static void executeScript(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    // Os dados formatados aqui compõem o contexto. Os planos de EXPLAIN são salvos separadamente.
    public static String queryText(Connection connection, String sql) throws SQLException {
        StringBuilder text = new StringBuilder();
        try (Statement statement = connection.createStatement(); var rows = statement.executeQuery(sql)) {
            int columns = rows.getMetaData().getColumnCount();
            while (rows.next()) {
                for (int column = 1; column <= columns; column++) {
                    if (column > 1) text.append(" | ");
                    text.append(rows.getString(column));
                }
                text.append('\n');
            }
        }
        return text.toString();
    }
}
