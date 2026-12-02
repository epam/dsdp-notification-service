# ddm-notification-service

## Overview

The main purpose of the service is to send notifications to recipients. The application listens
kafka topic and sends notification to a recipient using allowed available channels such as email
etc.

The workflow:

* Get Kafka record
* Get recipient user settings to figure out which channels are available for notification
* Get notification template and fill it by received model
* Send notification using filled template to an appropriate channel

## Local development:

### Installation

#### Prerequisites

1. Installed [Java OpenJDK 21](https://openjdk.org/install/), [Maven](https://maven.apache.org/)
   and [Docker](https://www.docker.com/).
2. Maven is configured to use Nexus repository with all needed dependencies.

#### Configuring

* Configuration can be changed
  here [application-local.yml](ddm-notification-service/src/main/resources/application-local.yml).

Available properties are following:

```yaml
notifications:
  channel:
    enabled: (boolean) - whether notifications to specific channel should be enabled or not

data-platform:
  kafka:
  #properties according to ddm-starter-kafka
  datasource:
  #properties according to ddm-starter-database

spring:
  mail: # spring mail properties for email notification
    host: localhost
    port: 3025
    username: username
    password: password
    protocol: smtp
    properties:
      mail:
        smtp:
          auth: true
          connectiontimeout: 5000
          timeout: 5000
          writetimeout: 5000
          starttls:
            enable: true

user-settings-service:
  url: base user settings url

keycloak:
  url: base keycloak url
  system-user:
    realm: system user realm name
    client-id: system user client identifier
    client-secret: system user client secret
```
* Any jvm attributes can be added to JAVA_OPTS environment variable in
  **notification-service** in [docker-compose.yml](docker-compose.yml).
* In case if you don't need any service-mock just delete it from [docker-compose.yml](docker-compose.yml).

#### Quick installation

1. Build the service
    ```shell
    mvn package
    ```
2. Run Docker-compose
    ```shell
    docker-compose up -d
    ```
3. Go to http://localhost:8001/openapi to open services Swagger, or connect to localhost:5005 with
   remote debug.
4. In case if you need to rebuild the service you also need to remove service docker image:
   ```shell
   docker rmi ddm-notification-service -f
   ```
5. Mock every request that will be needed using Wiremock UI:
   1. [user-settings-service-mock](http://localhost:8300/__admin/webapp/mappings)
   2. [external-system-mock](http://localhost:5000/__admin/webapp/mappings)
   3. [keycloak-mock](http://localhost:8200/__admin/webapp/mappings)
6. Go to http://localhost:3030 to open Kafka UI
7. Go to http://localhost:5555 to open pgAdmin and login with:
  * `email: admin@email.com`
  * `password: root`
   > **_NOTE:_**  if you need data for development, you can add it to [init.sql](docker-local/postgres/init.sql)
   before running the **docker-compose** command.

### Test execution

* Stop the docker-compose if it's running:
    ```shell
    docker-compose stop
    ```

* Tests could be run via maven command:
    * `mvn verify -P test` OR using appropriate functions of your IDE.

## Optional Libraries

Here is a flow to include the add-on libraries:

1. Add jar file with the library to folder `./docker-local/add-on-jars`
2. In docker-compose.yml add the following line to the `notification-service` service 'JAVA_OPTS' config:
```yaml
  -Dloader.path=/home/add-on-jars/jar-name.jar
```


## License

The ddm-notification-service is Open Source software released under
the [Apache 2.0 license](https://www.apache.org/licenses/LICENSE-2.0).
