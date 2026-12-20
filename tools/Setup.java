import edu.vitap.lostfound.Passwords;
import java.io.Console;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.SecureRandom;
import java.sql.*;
import java.util.*;

// Run locally from the project folder, outside Tomcat. This file is not in the WAR.
public class Setup {
    public static void main(String[] args) throws Exception {
        Console console = System.console();
        if (console == null) throw new IllegalStateException("Run in a terminal with keyboard input.");
        int port = Integer.parseInt(System.getProperty("mysql.port", "3306"));
        String base = "jdbc:mysql://127.0.0.1:" + port + "/";
        String options = "?sslMode=REQUIRED&connectTimeout=5000&socketTimeout=8000";
        String owner = console.readLine("MySQL administrator [root]: ").trim();
        char[] root = console.readPassword("MySQL administrator password: ");
        String email = console.readLine("New campus admin email (@vitap.ac.in): ")
                .trim().toLowerCase(Locale.ROOT);
        if (!email.matches("[a-z0-9._+-]+@vitap[.]ac[.]in") || email.length() > 254)
            throw new IllegalArgumentException("Enter an address ending in @vitap.ac.in.");
        char[] password = console.readPassword("New site password (12-128 characters): ");
        char[] repeat = console.readPassword("Confirm site password: ");
        if (password.length < 12 || password.length > 128 || !Arrays.equals(password, repeat))
            throw new IllegalArgumentException("Check password length and confirmation.");
        Arrays.fill(repeat, ' ');

        Path config = Path.of(System.getProperty("user.home"), ".vitap-lost-found.properties");
        Properties app = new Properties();
        boolean fresh = !Files.exists(config);
        if (fresh) {
            byte[] random = new byte[24];
            new SecureRandom().nextBytes(random);
            app.setProperty("url", base + "vitap_lost_found" + options);
            app.setProperty("user", "vitap_board");
            app.setProperty("password", "Lf!" + HexFormat.of().formatHex(random));
        } else {
            try (var in = Files.newInputStream(config)) { app.load(in); }
            if (!app.getProperty("url").equals(base + "vitap_lost_found" + options))
                throw new IllegalStateException("Existing setup uses a different MySQL port.");
        }
        try (var conn = DriverManager.getConnection(base + options,
                owner.isEmpty() ? "root" : owner, new String(root)); var stmt = conn.createStatement()) {
            Arrays.fill(root, ' ');
            for (String sql : Files.readString(Path.of("database/schema.sql")).split(";")) {
                if (!sql.isBlank()) stmt.execute(sql.trim());
            }
            if (fresh) {
                // Only generated hex and fixed characters occur in this account DDL.
                stmt.execute("CREATE USER 'vitap_board'@'localhost' IDENTIFIED BY '"
                        + app.getProperty("password") + "'");
                if (FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) {
                    Files.createFile(config, PosixFilePermissions.asFileAttribute(
                            PosixFilePermissions.fromString("rw-------")));
                } else {
                    Files.createFile(config);
                }
                try (var out = Files.newOutputStream(config)) { app.store(out, "Private Tomcat JDBC settings"); }
            }
            stmt.execute("GRANT SELECT ON vitap_lost_found.sample_items TO 'vitap_board'@'localhost'");
            stmt.execute("GRANT SELECT ON vitap_lost_found.admins TO 'vitap_board'@'localhost'");
            byte[] salt = Passwords.salt();
            byte[] hash = Passwords.hash(password, salt);
            Arrays.fill(password, ' ');
            String sql = "INSERT INTO admins(email,salt,password_hash) VALUES(?,?,?) "
                    + "ON DUPLICATE KEY UPDATE salt=?,password_hash=?";
            try (var q = conn.prepareStatement(sql)) {
                q.setString(1, email);
                q.setBytes(2, salt);
                q.setBytes(3, hash);
                q.setBytes(4, salt);
                q.setBytes(5, hash);
                q.executeUpdate();
            }
        }
        try (var check = DriverManager.getConnection(app.getProperty("url"), app);
             var stmt = check.createStatement(); var rs = stmt.executeQuery("SELECT COUNT(*) FROM sample_items")) {
            rs.next();
            System.out.println("MySQL ready. Sample reports: " + rs.getInt(1));
            System.out.println("Configuration saved outside project: " + config);
        }
    }
}
