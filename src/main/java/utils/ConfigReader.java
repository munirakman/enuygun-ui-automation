package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final Properties props = new Properties();

    static {
        try (InputStream is = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (is != null) {
                props.load(is);
                log.info("config.properties loaded.");
            } else {
                log.warn("config.properties not found on classpath; using system properties only.");
            }
        } catch (IOException e) {
            log.error("Failed to load config.properties: {}", e.getMessage());
        }
    }


    public static String get(String key) {
        return System.getProperty(key, props.getProperty(key, ""));
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }


    public static String getBrowser()           { return get("browser"); }
    public static String getOrigin()            { return get("flight.origin"); }
    public static String getDestination()       { return get("flight.destination"); }
    public static String getDepartureDate()     { return get("flight.departure.date"); }
    public static String getReturnDate()        { return get("flight.return.date"); }
    public static int    getTimeFilterStart()   { return getInt("filter.time.start"); }
    public static int    getTimeFilterEnd()     { return getInt("filter.time.end"); }
    public static String getAirlineFilter()     { return get("filter.airline"); }
}
