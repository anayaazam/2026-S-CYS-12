# Cosmos
Desktop astronomy companion (Java 17, JavaFX, MySQL). Current build: core + Module 1 (visible-tonight planner).

## Setup
1. Create the database with one command: `sudo mysql < db/cosmos_full.sql` (fresh install; it contains every script below in order). The individual `schema_vN.sql` files are kept as the versioned history. `db/demo_queries.sql` shows how to use the views and procedures; the ERD is in `docs/ERD.md`.
2. Copy `config.example.properties` to `config.properties` and set your password (this file is gitignored).
3. Import the catalog: `mvn compile exec:java -Dexec.mainClass=com.cosmos.tools.CatalogImporter -Dexec.args="db/data/NGC.csv"` (needs the `org.codehaus.mojo:exec-maven-plugin:3.1.1:java` goal; if Maven complains, run `mvn compile org.codehaus.mojo:exec-maven-plugin:3.1.1:java -Dexec.mainClass=com.cosmos.tools.CatalogImporter`).
4. `mvn test` to run the calculation tests, `mvn javafx:run` to launch.

## Structure
`model` (SkyObject hierarchy) / `calc` (hand-written astronomy maths) / `dao` (interface + JDBC) / `service` / `Main` (UI).
Patterns: DAO, Factory. Catalog: OpenNGC (CC BY-SA 4.0, github.com/mattiaverga/OpenNGC), kept in the gitignored `db/data/`. Equipment check (telescope/eyepiece/mount) is in; cameras are not. Accounts (BCrypt) and the observation logbook are in. Sky-quality mapper is in. Variable star tracker with light curves is in. Meteor counter (ZHR) is in. Club management (events, attendance, equipment loans) is in. Database layer (views, functions, procedures, triggers) is in. Not yet built: satellites.
