package com.xray;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;
import org.jboss.logging.Logger;

/**
 * Main application starter for X-Ray Classification Backend.
 * 
 * This class provides a main method entry point for running the Quarkus application
 * directly from an IDE or as a standard Java application.
 * 
 * Usage:
 * - Run from IDE: Right-click and select "Run XrayBackendApplication.main()"
 * - Run from command line: java -cp target/classes com.xray.XrayBackendApplication
 * - Or use: mvn compile exec:java -Dexec.mainClass="com.xray.XrayBackendApplication"
 */
@QuarkusMain
public class XrayBackendApplication implements QuarkusApplication {

    private static final Logger LOG = Logger.getLogger(XrayBackendApplication.class);

    /**
     * Main entry point for the application
     */
    public static void main(String... args) {
        System.out.println("Starting X-Ray Classification Backend Application...");
        Quarkus.run(XrayBackendApplication.class, args);
    }

    /**
     * Application run method called by Quarkus
     */
    @Override
    public int run(String... args) throws Exception {
        LOG.info("===========================================");
        LOG.info("  X-Ray Classification Backend Started");
        LOG.info("===========================================");
        LOG.info("  Server: http://localhost:3001");
        LOG.info("  Health: http://localhost:3001/q/health");
        LOG.info("  API Docs: http://localhost:3001/q/swagger-ui");
        LOG.info("  H2 Console: http://localhost:3001/h2-console");
        LOG.info("===========================================");
        
        // Keep the application running
        Quarkus.waitForExit();
        return 0;
    }
}