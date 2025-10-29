package org.orkanbakis.configuration.database;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;

@Singleton
public class DatabaseMigration {

  private static final Logger logger = LoggerFactory.getLogger(DatabaseMigration.class);
  private final DataSource dataSource;

  @Inject
  public DatabaseMigration(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  public void migrate() {
    try (Connection connection = dataSource.getConnection()) {
      // Set up Liquibase
      Database database = DatabaseFactory.getInstance()
          .findCorrectDatabaseImplementation(new JdbcConnection(connection));
      Liquibase liquibase = new Liquibase(
          "db/changelog/db.changelog-master.yaml",
          new ClassLoaderResourceAccessor(),
          database
      );
      // Run the migration
      liquibase.update("");
      logger.info("Database migration completed successfully");
    } catch (Exception e) {
      logger.error("Database migration failed", e);
      throw new RuntimeException("Database migration failed: " + e.getMessage(), e);
    }
  }
}