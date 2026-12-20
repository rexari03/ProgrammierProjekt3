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

In the Bundesliga, a prepared QR-code case triggers a simulated terminal
disruption once per round. Start recovery and enter the displayed sequences
using the on-screen buttons or keyboard; a wrong or late input costs one life.
The effect is confined to the game and does not affect the operating system.

## Architecture

- `app`: standalone entry point and application composition
- `ui`: Swing panel and screen views
- `controller`: UI-facing application flow
- `domain`: stage and session state
- `service`: session creation boundary for future game services
- `repository`: persistence contract for the planned local leaderboard

The project intentionally has no web backend, HTTP health endpoint, separate
web frontend, or database: the project plan specifies an embeddable Swing
`JPanel`, local file-based leaderboard storage, and no online functions. The
leaderboard repository is only a contract at this stage; file serialization is
not implemented.
The host can return to its menu by supplying a `Runnable` to
`GatekeeperPanel`.
