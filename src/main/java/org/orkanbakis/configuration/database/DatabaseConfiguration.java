package org.orkanbakis.configuration.database;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.zaxxer.hikari.HikariDataSource;
import org.jooq.DSLContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * DatabaseConfiguration now acts as a facade to the injected DataSource and DSLContext.
 * All actual initialization is done in AppModule via Guice providers.
 * This class is kept for backward compatibility and convenience methods.
 */
@Singleton
public class DatabaseConfiguration {

  private static final Logger logger = LoggerFactory.getLogger(DatabaseConfiguration.class);
  private final DataSource dataSource;
  private final DSLContext dslContext;

  @Inject
  public DatabaseConfiguration(DataSource dataSource, DSLContext dslContext) {
    this.dataSource = dataSource;
    this.dslContext = dslContext;
    logger.info("DatabaseConfiguration initialized with injected dependencies");
  }

  public DSLContext getDslContext() {
    return dslContext;
  }

  public Connection getConnection() throws SQLException {
    return dataSource.getConnection();
  }

  public DataSource getDataSource() {
    return dataSource;
  }

  public void shutdown() {
    if (dataSource instanceof HikariDataSource hikariDs) {
      if (!hikariDs.isClosed()) {
        hikariDs.close();
        logger.info("Database connection pool closed");
      }
    }
  }

  public boolean testConnection() {
    try (Connection conn = getConnection()) {
      return conn.isValid(1000); // 1 second timeout
    } catch (Exception e) {
      logger.error("Database connection test failed", e);
      return false;
    }
  }
}