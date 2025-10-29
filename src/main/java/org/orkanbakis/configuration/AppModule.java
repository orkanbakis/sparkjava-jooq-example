package org.orkanbakis.configuration;

import com.google.gson.Gson;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.jooq.impl.DefaultConfiguration;
import org.orkanbakis.utility.GsonUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class AppModule extends AbstractModule {

    private static final Logger logger = LoggerFactory.getLogger(AppModule.class);

    @Override
    protected void configure() {
        // All bindings are done via @Provides methods below
        // This keeps the configuration clean and allows for more complex initialization
    }

    @Provides
    @Singleton
    public DataSource provideDataSource(
            @Named("DB_URL") String url,
            @Named("DB_USER") String username,
            @Named("DB_PASSWORD") String password
    ) {
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(url);
            config.setUsername(username);
            config.setPassword(password);

            // Pool settings
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setIdleTimeout(30000);
            config.setConnectionTimeout(10000);
            config.setLeakDetectionThreshold(60000);

            HikariDataSource dataSource = new HikariDataSource(config);

            // Test the connection to ensure it works
            try (Connection conn = dataSource.getConnection()) {
                logger.info("Database connection established successfully");
            }

            return dataSource;
        } catch (SQLException e) {
            logger.error("Failed to initialize database connection", e);
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    @Provides
    @Singleton
    public DSLContext provideDSLContext(DataSource dataSource) {
        DefaultConfiguration configuration = new DefaultConfiguration();
        configuration.set(SQLDialect.POSTGRES);
        configuration.set(dataSource);

        DSLContext dslContext = DSL.using(configuration);
        logger.info("jOOQ DSLContext created successfully");

        return dslContext;
    }

    @Provides
    @Singleton
    public Gson provideGson() {
        return GsonUtility.gson();
    }
}
