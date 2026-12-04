\# Siswa-Gigs — CSC584



Java web application using manual JavaBean/JSP/Servlet MVC.



\## Required software



\- NetBeans 8.2 with Java EE support

\- JDK 8

\- GlassFish 4.1.1

\- Java EE 7 Web

\- Ant-based project with no selected frameworks



\## Run locally



1\. Clone https://github.com/xAKx/SiswaGigs.git.

2\. Open the cloned folder using File > Open Project in NetBeans.

3\. Select your local JDK 8 platform.

4\. Register and select your local GlassFish 4.1.1 server.

5\. Confirm the context path is /SiswaGigs.

6\. Run Clean and Build, then Run.

7\. Open http://localhost:8080/SiswaGigs/ (adjust the port if necessary).



\## Team workflow



Create a separate branch for each task.

Build and test your changes locally.

Push your branch and open a pull request for teammate review.

- contributor:
- akmal
- iqmal
- dany
- faiz
- raziq

## Registration setup

Start GlassFish. Run the `asadmin` commands from a Command Prompt in
`GLASSFISH_HOME/bin` or with that folder on your PATH. To start a local
Java DB network server, run the following command.

```text
asadmin start-database --dbhost 127.0.0.1
```

From the project folder, open Derby's `ij` tool with
`java -jar "GLASSFISH_HOME/javadb/lib/derbyrun.jar" ij` and replace
`GLASSFISH_HOME` with your install path. Use your team's local database name
in place of `SiswaGigsDB` if it differs. For a fresh database, connect as the
same user as the GlassFish pool and run `database/full_schema.sql` once. The
script creates all application tables in dependency order: `USERS`, then
`EMPLOYER`, then `JOB`, followed by `APPLICATION` and `WAGE`. It also creates
the skill tables after their prerequisite tables. Do not run the partial SQL
scripts on top of this schema.

```sql
CONNECT 'jdbc:derby://127.0.0.1:1527/SiswaGigsDB;create=true';
RUN 'database/full_schema.sql';
EXIT;
```

The schema uses `VARCHAR(4000)` for long text fields and applies to fresh
databases only. Existing databases are not migrated automatically. Create a
new database and run `full_schema.sql` to use the updated schema.

Create a GlassFish connection pool and bind it to `jdbc/SiswaGigs`. Use the
same host, port and database as the connection used to run the SQL. The
database name in the pool's `URL` and `DatabaseName` properties must match the
name in the `CONNECT` URL above. The commands below use Derby's default local
`APP` schema. Replace
`LOCAL_DERBY_PASSWORD` with your Derby password when authentication is enabled.
For a local-only Derby server with authentication disabled, GlassFish still
requires a non-empty placeholder for the pool password.

```text
asadmin create-jdbc-connection-pool --restype javax.sql.DataSource --datasourceclassname org.apache.derby.jdbc.ClientDataSource --property serverName=127.0.0.1:portNumber=1527:databaseName=SiswaGigsDB:user=APP:password=LOCAL_DERBY_PASSWORD SiswaGigsPool
asadmin create-jdbc-resource --connectionpoolid SiswaGigsPool jdbc/SiswaGigs
asadmin ping-connection-pool SiswaGigsPool
```

If you delete and recreate the database while GlassFish is running, flush the
`SiswaGigsPool` connection pool or restart GlassFish. This clears connections
that still point to the deleted database. Keep the pool's database name the
same as the one used in the `CONNECT` command.

Run the application from NetBeans and open
`http://localhost:8080/SiswaGigs/register`. Public registration creates a
`STUDENT` account for both posting and applying for gigs. Use a UiTM email
address. The application stores email addresses in lowercase.

## Test login and logout

Use the Derby connection from the registration setup. After registering a
test account, open `http://localhost:8080/SiswaGigs/login` and try its email
with an incorrect password, then with the correct password. A successful login
opens `/account` and shows the saved account details. Click **Log out**, then
open `/account` again to confirm it redirects to login.

Servlets can read the signed-in user with
`UserSession.get(request.getSession(false))`. It returns a `SessionUser`
with the database user ID, name, email and role, or `null` for a signed-out
request. Use the ID for user-specific queries and check the role on
the server before allowing admin actions. Sessions expire after 30 idle minutes.
