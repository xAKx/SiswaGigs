# SiswaGigs (CSC584)

Java web application using manual JavaBean/JSP/Servlet MVC.

## Required software

- NetBeans 8.2 with Java EE support
- JDK 8
- GlassFish 4.1.1 with Java DB
- Java EE 7 Web
- Ant-based project with no selected frameworks

## Run locally

1. Clone the [SiswaGigs repository](https://github.com/xAKx/SiswaGigs).
2. In NetBeans, choose **File → Open Project** and open the cloned folder.
3. Select your local JDK 8 platform and GlassFish 4.1.1 server.
4. Confirm the context path is `/SiswaGigs`.
5. [Start Java DB in NetBeans](#start-java-db-in-netbeans). For a new local setup,
   [create the database and tables](#set-up-the-database-once) before running the app.
6. Run **Clean and Build**, then **Run**.
7. Open [SiswaGigs](http://localhost:8080/SiswaGigs/). Adjust the port if your
   GlassFish server uses a different one.

## Start Java DB in NetBeans

1. Open **Window → Services** and expand **Databases**.
2. Right-click **Java DB** and choose **Start Server**.
3. Run SiswaGigs once Java DB is running. Repeat this startup step after
   restarting your computer.

If NetBeans asks you to configure Java DB, right-click **Java DB** and open
**Properties**. Set **Java DB Installation** to the `javadb` folder inside your
GlassFish installation. Set **Database Location** to the parent folder of your
existing Derby database, or to the folder where you want NetBeans to create it.

## Set up the database once

The default database in this checkout is `SiswaGigsIntegratedDB` on port
`1527`. If your team already configured a database with a different name,
reuse that database and keep the NetBeans connection and GlassFish pool pointed
at the same name.

1. With Java DB running, right-click **Java DB → Create Database** if you need
   a new database. Use `SiswaGigsIntegratedDB` and the default project user
   `app`. Use the same local password in NetBeans and the GlassFish pool.
2. Under **Databases**, right-click the connection and choose **Connect**. If
   there is no connection, choose **New Connection** and use **Java DB (Network)**
   with `jdbc:derby://localhost:1527/SiswaGigsIntegratedDB`.
3. For an empty database, open [`database/full_schema.sql`](database/full_schema.sql)
   from NetBeans' **Files** tab. Select the database connection in the SQL
   editor and run the entire script once.
4. Refresh **APP → Tables**. Check that `USERS`, `EMPLOYER`, `JOB`,
   `APPLICATION`, and `WAGE` exist. The same script creates the skill tables.
   Use the existing tables if the database already has them.

### Check the GlassFish connection

The project declares `SiswaGigsPool` and `jdbc/SiswaGigs` in
[`glassfish-resources.xml`](web/WEB-INF/glassfish-resources.xml).

1. In NetBeans, start GlassFish under **Services → Servers**, then open the
   [GlassFish Admin Console](http://localhost:4848/). Use your configured admin
   port if it differs.
2. Under **Resources → JDBC → JDBC Connection Pools**, open `SiswaGigsPool` and
   click **Ping**. If the pool is missing, create it with resource type
   `javax.sql.DataSource` and datasource class
   `org.apache.derby.jdbc.ClientDataSource`. Set the host, port, database name,
   user and password to match the NetBeans database connection. If the pool has
   a `URL` property, use the same Derby URL as the NetBeans connection.
   For a local Derby database with authentication disabled, use a non-empty
   placeholder for the pool password.
3. Under **Resources → JDBC → JDBC Resources**, confirm `jdbc/SiswaGigs` points
   to `SiswaGigsPool`. Create that resource if it is missing.

## Test registration, login and logout

1. Open the [registration page](http://localhost:8080/SiswaGigs/register) and
   create a test account with a UiTM email address. A `STUDENT` account can
   both post and apply for gigs. SiswaGigs stores email addresses in lowercase.
2. On the [login page](http://localhost:8080/SiswaGigs/login), try an incorrect
   password, then sign in with the correct one. A successful student login opens
   **Dashboard**.
3. Click your name in the header to open **Your account** and check the saved
   details. Click **Log out**, then try opening `/account` again to confirm it
   redirects to login.

Servlets can read the signed-in user with
`UserSession.get(request.getSession(false))`. It returns a `SessionUser`
with the database user ID, name, email and role, or `null` for a signed-out
request. Use the ID for user-specific queries and check the role on the server
before allowing admin actions. Sessions expire after 30 idle minutes.

## Team workflow

Create a separate branch for each task. Build and test your changes locally,
then push your branch and open a pull request for teammate review.

Contributors

- Akmal
- Iqmal
- Dany
- Faiz
- Raziq
