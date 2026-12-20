package edu.vitap.lostfound;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.DriverManager;
import java.sql.SQLException;

@WebListener
public class DatabaseLifecycle implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL Connector/J is missing", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        // Release only drivers loaded by this WAR when Tomcat redeploys it.
        AbandonedConnectionCleanupThread.checkedShutdown();
        DriverManager.drivers()
                .filter(driver -> driver.getClass().getClassLoader() == getClass().getClassLoader())
                .forEach(driver -> {
                    try {
                        DriverManager.deregisterDriver(driver);
                    } catch (SQLException e) {
                        event.getServletContext().log("Could not deregister JDBC driver", e);
                    }
                });
    }
}
