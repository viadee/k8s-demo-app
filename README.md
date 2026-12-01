# Simple demo app for k8s

The goal is to have a simple app that can be used to demonstrate some features you can use in k8s.

This demo app uses spring boot and a h2-database as technologies.

> **Demo use only:** The app has no authentication. `/env` displays all process
> environment variables, and Actuator exposes diagnostic endpoints and detailed
> health information. Use only in an isolated, trusted demo environment; do not
> expose it publicly or provide real secrets. The configured `welcome.text` is
> rendered as HTML and must therefore be trusted. Hibernate automatically
> updates the database schema for convenience, not for production use.

## Features

 - endpoint for a health check, which can be controlled via environment variable
 - endpoint for a readiness check, which can be controlled in a browser:
   `/ready?set=false` makes it return HTTP 503; `/ready?set=true` restores it
 - background-color and some text customizable via spring config

 ## Running

 Run with docker
 ```shell
 docker run -p 8080:8080 public.ecr.aws/viadee/k8s-demo-app:latest
 ```

 Then browse to `http://localhost:8080`

Or build and run with maven locally:

 ```shell
 mvn spring-boot:run
 ```

 ## Building

 This is a simple Maven project requiring Java 25. Run `mvn package`.

 After packaging, build the local Docker image with `docker build -t imagename .`.
 Alternatively, use `docker build -f Dockerfile.Multistage -t imagename .`
 to build the jar inside Docker.

## Native build using Docker Multistage
Use `docker build -f DockerfileNative.Multistage -t k8s-demo-app-native .`
to build the Spring Native application inside Docker.

## Native Build in github Codespaces

 ```shell
mvn clean
mvn native:compile -Pnative
# If "[1/8] Initializing..." fails, it might be due to a lag of resources. Try increasing the VM resources.
 ```

Alternatively, build the native executable and runtime image inside Docker:
`docker build -f DockerfileNative.Multistage -t k8s-demo-app-native .`.
The multistage build also runs the JVM and native tests.

### start native build
```shell
./target/k8s-demo-app
./target/k8s-demo-app --spring.profiles.active=red
```

## Connecting PostgreSQL DB

Overwrite application properties, e.g. via environment variables:
```
SPRING_DATASOURCE_URL             = "jdbc:postgresql://<url_to_postgres_server_instance>:5432/<database_name>"
SPRING_DATASOURCE_DRIVERCLASSNAME = "org.postgresql.Driver"
SPRING_DATASOURCE_USERNAME        = <postgres_user>
SPRING_DATASOURCE_PASSWORD        = <postgres_password>
```

For a shared PostgreSQL database, initialize the schema before starting multiple
replicas concurrently. The automatic Hibernate schema update is a demo
convenience and is not a coordinated database migration.
