package top.mengbaihe.langchainlearning.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** One-shot, opt-in importer. Enable with app.migration.sqlite-to-mysql=true. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnProperty(name = "app.migration.sqlite-to-mysql", havingValue = "true")
public class SqliteToMysqlMigration implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(SqliteToMysqlMigration.class);
    private static final List<String> TABLES = List.of(
            "users", "lessons", "quiz_questions", "quiz_answers", "learning_progress", "chat_messages",
            "forum_posts", "forum_replies");
    private final DataSource mysql;
    private final String sqlitePath;

    public SqliteToMysqlMigration(DataSource mysql,
                                  @org.springframework.beans.factory.annotation.Value("${app.migration.sqlite-path:langchain-learning.db}") String sqlitePath) {
        this.mysql = mysql;
        this.sqlitePath = sqlitePath;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Path source = Path.of(sqlitePath).toAbsolutePath();
        if (!Files.isRegularFile(source)) throw new IllegalStateException("SQLite source file does not exist: " + source);

        try (Connection sqlite = DriverManager.getConnection("jdbc:sqlite:" + source);
             Connection target = mysql.getConnection()) {
            target.setAutoCommit(false);
            try {
                for (String table : TABLES) {
                    if (!tableExists(sqlite, table) || !tableExists(target, table)) continue;
                    long copied = copyTable(sqlite, target, table);
                    log.info("SQLite migration copied {} rows from {}", copied, table);
                }
                target.commit();
                for (String table : TABLES) {
                    if (tableExists(target, table)) resetAutoIncrement(target, table);
                }
            } catch (Exception e) {
                target.rollback();
                throw e;
            }
        }
    }

    private boolean tableExists(Connection connection, String table) throws Exception {
        try (ResultSet rs = connection.getMetaData().getTables(null, null, table, new String[]{"TABLE"})) {
            if (rs.next()) return true;
        }
        // SQLite metadata drivers differ in case handling; this query remains restricted to the fixed allowlist.
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT 1 FROM `" + table + "` WHERE 1=0")) {
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private long copyTable(Connection sqlite, Connection target, String table) throws Exception {
        try (Statement sourceStatement = sqlite.createStatement();
             ResultSet sourceRows = sourceStatement.executeQuery("SELECT * FROM `" + table + "`")) {
            ResultSetMetaData metadata = sourceRows.getMetaData();
            int columnCount = metadata.getColumnCount();
            List<String> columns = new ArrayList<>(columnCount);
            for (int i = 1; i <= columnCount; i++) columns.add(metadata.getColumnLabel(i));

            String names = columns.stream().map(c -> "`" + c.replace("`", "``") + "`").reduce((a, b) -> a + "," + b).orElseThrow();
            int[] targetTypes = new int[columnCount];
            try (Statement metadataStatement = target.createStatement();
                 ResultSet targetColumns = metadataStatement.executeQuery("SELECT " + names + " FROM `" + table + "` WHERE 1=0")) {
                ResultSetMetaData targetMetadata = targetColumns.getMetaData();
                for (int i = 0; i < columnCount; i++) targetTypes[i] = targetMetadata.getColumnType(i + 1);
            }
            String placeholders = String.join(",", java.util.Collections.nCopies(columnCount, "?"));
            String updates = columns.stream().filter(c -> !c.equalsIgnoreCase("id"))
                    .map(c -> "`" + c.replace("`", "``") + "`=VALUES(`" + c.replace("`", "``") + "`)")
                    .reduce((a, b) -> a + "," + b).orElse("`id`=VALUES(`id`)");
            String sql = "INSERT INTO `" + table + "` (" + names + ") VALUES (" + placeholders + ") ON DUPLICATE KEY UPDATE " + updates;
            long copied = 0;
            try (PreparedStatement insert = target.prepareStatement(sql)) {
                while (sourceRows.next()) {
                    for (int i = 1; i <= columnCount; i++) {
                        Object value = sourceRows.getObject(i);
                        if (targetTypes[i - 1] == Types.TIMESTAMP && value instanceof Number) {
                            // SQLite's JDBC driver stores timestamps as epoch milliseconds by default.
                            value = sourceRows.getTimestamp(i).toLocalDateTime();
                        }
                        insert.setObject(i, value);
                    }
                    insert.addBatch();
                    if (++copied % 250 == 0) insert.executeBatch();
                }
                if (copied % 250 != 0) insert.executeBatch();
            }
            return copied;
        }
    }

    private void resetAutoIncrement(Connection target, String table) throws Exception {
        try (Statement statement = target.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COALESCE(MAX(id), 0) + 1 FROM `" + table + "`")) {
            if (rs.next()) {
                try (Statement alter = target.createStatement()) {
                    alter.execute("ALTER TABLE `" + table + "` AUTO_INCREMENT=" + rs.getLong(1));
                }
            }
        } catch (Exception ignored) {
            // Tables without generated numeric IDs do not need their sequence reset.
        }
    }
}
