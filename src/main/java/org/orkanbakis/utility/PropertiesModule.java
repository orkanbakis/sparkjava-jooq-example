package org.orkanbakis.utility;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class PropertiesModule extends AbstractModule {
    private static final Logger logger = LoggerFactory.getLogger(PropertiesModule.class);
    
    @Override
    protected void configure() {
        Properties properties = loadProperties();
        
        // Bind all properties so they can be injected with @Named
        Names.bindProperties(binder(), properties);
        
        // Alternatively, you can bind specific properties
        // bind(String.class).annotatedWith(Names.named("db.url")).toInstance(properties.getProperty("db.url"));
        
        logger.info("Loaded {} properties", properties.size());
    }
    
    private Properties loadProperties() {
        Properties properties = new Properties();

        // Load default properties from file
        loadFromFile(properties);

        // Override with environment variables - these take precedence over file properties
        // This allows for secure configuration in production without hardcoding credentials
        if (System.getenv("DB_URL") != null) {
            properties.setProperty("DB_URL", System.getenv("DB_URL"));
        }
        if (System.getenv("DB_USER") != null) {
            properties.setProperty("DB_USER", System.getenv("DB_USER"));
        }
        if (System.getenv("DB_PASSWORD") != null) {
            properties.setProperty("DB_PASSWORD", System.getenv("DB_PASSWORD"));
        }

        return properties;
    }
    
    private void loadFromFile(Properties properties) {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                logger.debug("Properties file not found: {}", "application.properties");
                return;
            }
            
            Properties fileProps = new Properties();
            fileProps.load(input);
            properties.putAll(fileProps);
            logger.debug("Loaded properties from {}", "application.properties");
        } catch (IOException e) {
            logger.warn("Failed to load properties from {}: {}", "application.properties", e.getMessage());
        }
    }
}