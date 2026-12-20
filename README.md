# Lost and Found · VIT-AP University

**Aakash P** · Advanced Server Side Programming · Winter 2026–27

**Week 1** · Wednesday, 6 January 2027

This student project shows a campus noticeboard and an administrator login. All six reports are fictional examples for the lab. The project is independent of university systems. Use a separate local demo password.

## What to demonstrate

- **Home** (`index.html`) reads sample reports from MySQL. Choose **I lost something** to see found items, or **I found something** to see lost items. Select a campus location, open a card, and switch between light and dark mode.
- **Admin login** (`admin.html`) checks a locally provisioned administrator account, shows the signed-in state on this same page, and supports sign-out. The board contains sample data only. Student accounts, posting, claims and admin management are outside this milestone.

## Set up in VS Code

Use JDK 17 or 21, Maven 3.9+, Apache Tomcat 11 and a running local MySQL 8.4 server with TLS enabled. This project uses Jakarta Servlet 6.1. Run Tomcat from the same operating-system user account as setup. The Java Extension Pack and Maven for Java are recommended in VS Code.

1. Open the folder containing `pom.xml`. Run `java -version` and `mvn -version` in the terminal. Both should use a JDK, version 17 or later.
2. In **Terminal → Run Task**, choose **Set up local MySQL and admin**. This first builds the WAR and runs the password test. If VS Code tasks are unavailable, use the commands below.
3. At the terminal prompts, use a local MySQL administrator with schema and user creation privileges. Enter an address such as `demo@vitap.ac.in` as a local account name. Choose a new 12–128 character password and confirm it. No university password or real mailbox is needed.
4. Stop your local Tomcat instance before replacing an earlier build. Copy **target/lost-and-found.war** into its **webapps** folder. Run **bin/startup.bat** on Windows or **bin/startup.sh** on Linux or macOS. The WAR includes the JDBC driver.
5. Open [Home](http://localhost:8080/lost-and-found/) or [Admin login](http://localhost:8080/lost-and-found/admin.html). If Tomcat uses another port, adjust the URL. Use the account you created in step 3.

### Manual terminal commands

From the project directory, run `mvn clean package`. Then run one of the following setup commands in an interactive terminal.

**Windows PowerShell or Command Prompt**

```powershell
java -cp "target/lost-and-found/WEB-INF/classes;target/lost-and-found/WEB-INF/lib/*" tools/Setup.java
```

**Linux or macOS**

```sh
java -cp "target/lost-and-found/WEB-INF/classes:target/lost-and-found/WEB-INF/lib/*" tools/Setup.java
```

For a local MySQL port other than 3306, insert `-Dmysql.port=33306` before `-cp`, replacing 33306 with your port. In PowerShell, quote the whole `"-Dmysql.port=33306"` argument.

### What setup changes

- `tools/Setup.java` reads `database/schema.sql`, creates the **vitap_lost_found** database and inserts six example items. Existing sample IDs are preserved. Re-running setup for the same email resets its local admin password.
- Setup creates the **vitap_board** MySQL account for localhost with SELECT access to the two project tables. It generates a random database password and saves the JDBC settings in **.vitap-lost-found.properties** in the current user's home folder. Keep the file private and outside the repository. The application never needs the MySQL administrator password.
- Sign-in uses a prepared SQL query, salted PBKDF2 password hashes, a session-specific CSRF token and an HTTP-only session cookie. Tomcat expires inactive sessions after 15 minutes. Six login attempts per minute per client address are permitted in this lab instance.
- The email suffix is a naming rule during local setup. It does not verify university enrolment. This version is intended for a local demo with sample data.

## How requests work

| Browser action | Server side | ASP concept |
| --- | --- | --- |
| Load the board | GET api/items → CampusServlet → Database | Servlet, JDBC, ResultSet, JSON |
| Open Admin login | GET api/admin | HttpSession and CSRF token |
| Sign in | POST api/admin → AdminServlet → Database | Form data, PreparedStatement and session ID rotation |
| Refresh or sign out | Read or invalidate the existing session | Session cookie and logout |
| Load either page | SecurityHeaders and WEB-INF/web.xml | Filter and deployment descriptor |
| Deploy or stop the application | DatabaseLifecycle | ServletContextListener and JDBC cleanup |

## Quick checks

1. Click **I lost something** and choose **Central Library**. Only the yellow headphones should appear. Open the item and press Escape.
2. Try an incorrect password once. The form should display a generic error. Sign in with the local site password, refresh, sign out and refresh again.
3. Open the browser's Network panel to see GET and POST requests. In MySQL Workbench, run the query below to confirm that the board reads the same data.

```sql
SELECT title, kind, location FROM vitap_lost_found.sample_items
ORDER BY reported_on DESC, id;
```

## Troubleshooting

- **Board unavailable** — Check that MySQL is running and setup succeeded under the same account that starts Tomcat. Use the Tomcat URL. Opening the HTML directly or using Live Server skips the Java backend.
- **404** — Check the WAR filename and the Tomcat deployment log. Tomcat expands the application under the filename's context path.
- **Database user already exists** — If the config file was lost, recover the existing settings or use a separate local MySQL instance for the demo. Avoid changing an unrelated database account.
- **Login limit** — Wait a minute before trying again. Reload the page if a session has expired.

The locally bundled DM Sans and Fraunces fonts include their SIL Open Font License files under `src/main/webapp/assets/fonts`.
