package com.dwsoergel.angler.testUtils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Properties;

/**
 * Provides a default method for loading a Properties object.
 *
 * @author Dawson Soergel
 */
public interface PropertiesLoader {

    /**
     * Loads a properties file into a Properties instance.
     *
     * @param propertiesFilePath path to a file on the Java classpath
     * @return a populated Properties instance, or an empty Properties
     * instance if the properties could not be loaded
     */
    default Properties loadProperties(String propertiesFilePath) {
        Logger logger = LogManager.getLogger(this.getClass());
        Properties properties = new Properties();

        try {
            properties.load(
                    this.getClass()
                            .getResourceAsStream(propertiesFilePath));
        } catch (IOException ioException) {
            logger.error("Can't load the properties file: {}", propertiesFilePath, ioException);
        } catch (Exception exception) {
            logger.error("Problem loading properties file: {}", propertiesFilePath, exception);
        }

        return properties;
    }
}