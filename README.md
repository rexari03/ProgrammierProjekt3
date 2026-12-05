# Gatekeeper

Gatekeeper is a Java 21 desktop game built with Swing. The project follows the
documented separation between presentation, controller, game model, and
services. `GatekeeperPanel` can be embedded by the darkIT host; the standalone
launcher wraps it in a local `JFrame`.

## Requirements and local development

- JDK 21 or newer
- Maven 3.8 or newer

Run the tests and package the standalone application:

```sh
mvn test
mvn package
java -jar target/gatekeeper-1.0-SNAPSHOT.jar
```

The current baseline contains the launch, menu, stage-selection, rules,
settings, and session shell, plus a stage-specific catalog of fictional ticket
cases and their validation rules. The catalog is loaded when a `GameRound` is
created. Interactive round-screen integration, audio playback, and leaderboard
persistence are not implemented yet.

## Architecture

- `app`: standalone entry point and application composition
- `ui`: Swing panel and screen views
- `controller`: UI-facing application flow
- `domain`: stage/session state, ticket cases, catalog, and validation rules
- `service`: session creation boundary for future game services
- `repository`: persistence contract for the planned local leaderboard

The project intentionally has no web backend, HTTP health endpoint, separate
web frontend, or database: the project plan specifies an embeddable Swing
`JPanel`, local file-based leaderboard storage, and no online functions. The
leaderboard repository is only a contract at this stage; file serialization is
not implemented.
The host can return to its menu by supplying a `Runnable` to
`GatekeeperPanel`.
