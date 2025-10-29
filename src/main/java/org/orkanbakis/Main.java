package org.orkanbakis;

import static spark.Spark.get;
import static spark.Spark.port;
import static spark.Spark.stop;
import static spark.Spark.threadPool;

import com.google.inject.Guice;
import com.google.inject.Injector;
import org.orkanbakis.configuration.AppModule;
import org.orkanbakis.configuration.database.DatabaseConfiguration;
import org.orkanbakis.configuration.database.DatabaseMigration;
import org.orkanbakis.utility.PropertiesModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

  private static final Logger log = LoggerFactory.getLogger(Main.class);

  public static void main(String[] args) {
    // Create Guice injector with all modules
    Injector injector = Guice.createInjector(
        new PropertiesModule(),
        new AppModule()
    );

    // Run database migration
    DatabaseMigration migration = injector.getInstance(DatabaseMigration.class);
    migration.migrate();

    // Configure Spark
    int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "4567"));
    port(port);
    threadPool(8);

    // Get injected instances
//    StudentRoutes studentRoutes = injector.getInstance(StudentRoutes.class);
//    studentRoutes.registerRoutes();

    // Get database configuration for shutdown
    DatabaseConfiguration databaseConfiguration = injector.getInstance(DatabaseConfiguration.class);

    // Add shutdown hook
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      log.info("Shutting down application...");
      stop();
      databaseConfiguration.shutdown();
      log.info("Application stopped successfully");
    }));

    log.info("Server started on port {}", port);
    get("/healthcheck", (req, res) -> "Server is running");

  }
}
