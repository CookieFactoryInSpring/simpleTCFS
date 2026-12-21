# The Cookie Factory... in Spring (aka the simple TCFS)

  * Author: Philippe Collet
  * Author: Nassim Bounouas
  * Reviewer: Mireille Blay-Fornarino
  * Reviewer: Anne-Marie Déry
  * Reviewer: Nikita Rousseau
  * some code and doc borrowed from the original Cookie Factory by Sebastien Mosser, last fork being [https://github.com/collet/4A_ISA_TheCookieFactory](https://github.com/collet/4A_ISA_TheCookieFactory)

This case study is used to illustrate the different technologies involved in the _Introduction to Software Architecture_  course given at Polytech Nice - Sophia Antipolis at the graduate level. This demonstration code requires the following software to run properly:

  * Build & Spring environment configuration: Maven (provided Maven wrappers use 3.10.3)
  * Spring/Java implementation language: Java 25 (the Maven compiler release is set to 25), Spring Boot 4.2.0 for the backend and CLI
  * Spring Shell 4.0.4 with JLine for the CLI (command history and tab completion)
  * OpenAPI documentation for the backend: springdoc-openapi 3.3.0 (compatible with Spring Boot 4.2)
  * Backend behavior tests: Cucumber JVM 8.1.0 on JUnit Platform 6.1.3
  * NestJS 12.6.3 (Node.js 26.15+ LTS, npm 11+)
  * Docker Engine (with compose) >= 29.x

## Product vision

_The Cookie Factory_ (TCF) is a major bakery brand in the USA. The _Cookie on Demand_ (CoD) system is an innovative service offered by TCF to its customer. They can order cookies online thanks to an application, and select when they'll pick-up their order in a given shop. The CoD system ensures to TCF's happy customers that they'll always retrieve their pre-paid warm cookies on time.

## Chapters

  1. [Architecture and deployment](chapters/Architecture.md)
  2. [Business components](chapters/BusinessComponents.md)
  3. [Controllers](chapters/Controllers.md)
  4. [Testing](chapters/Testing.md)
  5. [Persistence](chapters/Persistence.md)
  6. [AOP, logging, and monitoring](chapters/AOPLogging.md)
  7. [Known limitations and production considerations](chapters/Limitations.md)

## How to use this repository

The following "build and run" documentation is divided in two versions from "everything in a container" to a bare run. The second part helps in understanding each compilation and running steps.

### Everything containerized

While the details and separate build of each subsystem can be found in the following section, we run here the Spring backend with postgres, the CLI, and the external system into docker. It requires to build the three images while the `docker compose` will take care of retrieving an official postgres image and compose everything from the `compose.yaml` configuration.

To build all three images, you can directly run the `build-all.sh` script. It actually goes in each of the three directory and runs the corresponding `build.sh` script, which invokes `docker build`. For example the build of the CLI Docker image corresponds to the command `docker build --build-arg JAR_FILE=cli-0.0.1-SNAPSHOT.jar -t pcollet/tcf-spring-cli .` The Dockerfile receives the JAR file name, not a path prefixed with `target/`.

The backend and CLI Dockerfiles build and verify their applications in a JDK stage, then use Spring Boot's layer index to place dependencies, the launcher, and application classes in separate layers of the final JRE images. The Bank Dockerfile similarly uses separate dependency, production-dependency, build, and runtime stages: it builds with Node.js 26.15, uses BuildKit's npm cache, and runs its compiled NestJS application in a non-root distroless Node.js 26 image. This keeps every runtime image free of build tools and source code, lets Docker reuse dependency layers when only application code changes, and limits the runtime attack surface. The `.dockerignore` files exclude build output, dependency directories, logs, Git metadata, IDE files, and local environment files from their Docker build contexts.

As for the postgres database, we reuse its standard image and configure several environment variables that will be used to configure the backend (so that the JPA configuration will connect to the DB, as explained in the [chapter on persistence](chapters/Persistence.md)).

The whole system can now be deployed locally from the root folder using the command:

    docker compose up -d

after some time, each container is started, in the right order from their dependencies, waiting for their health check command to be OK. You can then use :

    docker attach cli

enables to use the containerized. In this spring shell cli, 

At startup the cli must provide the following prompt :

    shell:>

Running the command `help` will guide you in the CLI usage.

You can run a demo with `script -f /opt/app/demo.txt --continue-on-error true`. The docker-compose file (`compose.yaml`) mounts `cli/demo.txt` at `/opt/app/demo.txt` in the CLI container. Spring Shell 4's `script` command requires its `-f` option and the absolute path to the script file. It can then be used as below to iterate through a complete scenario and check that verification is running correctly:

The demo deliberately includes failing requests after its happy path. The `--continue-on-error true` option reports those expected errors and continues with the remaining lines; other scripts fail fast by default.

```
shell:>script -f /opt/app/demo.txt --continue-on-error true
start of demo
SCENARIO: simple registration and valid order
[DARK_TEMPTATION, SOO_CHOCOLATE, CHOCOLALALA]
Customer{id='1', name='kadoc', creditCard='5251896983'}
{kadoc=Customer{id='1', name='kadoc', creditCard='5251896983'}}
cart content ->
[]
12xCHOCOLALALA
3xSOO_CHOCOLATE
[3xSOO_CHOCOLATE, 12xCHOCOLALALA]
2xSOO_CHOCOLATE
[12xCHOCOLALALA, 2xSOO_CHOCOLATE]
Order 1 (amount 18.1) is validated
[...]
```

Some actions will display intended errors :

```
[CliOrder[id=1, customerId=1, price=18.1, payReceiptId=RECEIPT:3eb2dac0-c6ef-4535-9e48-4f76654837c2, status=IN_PROGRESS]]
ERROR 403: remove too much cookies in a cart
2xSOO_CHOCOLATE
403 : "{"error":"Attempting to update the cookie quantity to a negative value","details":"from Customer kadoc with cookie SOO_CHOCOLATE leading to quantity -1"}"
Details of the error have been omitted. You can use the stacktrace command to print the full stacktrace.
```

Here are some useful commands with docker compose:

    docker compose down # to stop the containers gracefully

    docker ps # to list the running containers with their health status

    docker compose logs --follow # to follow the logs of all containers (as -d has been used to run them in background). You can run this command in a separate terminal to check what happens in the different containers' logs.


As for persistence, you can use the `psql` command within the postgres image to connect to the DB with a SQL cli:

    docker exec -it db psql -U postgresuser -W -d tcf-db

And then commands like:

* `\dt+` to list all tables
* `SELECT * FROM customer;` to check that the two customers have been created by the demo script.

Note that you cannot run the two docker images separately and expect them to communicate with each other, each one being isolated in its own container. That's one of the main purpose of `docker compose` to enable composition of container, with by default a shared network. A complete schema of the docker compose deployment is available in the [Architecture and deployment chapter](chapters/Architecture.md).


### Basic build and run 

Outside docker, the first step is to build the backend and the cli. This can be done manually, from both folders (it will generate the corresponding jar into the target folder), using the command:

    mvn clean package
 
Note that the previous command will only run unit tests. To run both unit and integration tests, you can use:

    mvn clean verify
    
See the page on [Testing](chapters/Testing.md#running-different-types-of-test-with-maven) for more details.

With a postgres DB running inside docker but accessible outside (in your host), first run:

    ./run-postgres-out-of-docker-compose.sh

This will run a postgres server listening on the 5432 port of your host machine.

Do not forget to run the external bank system as well!

To run the server (from the corresponding folder):

    POSTGRES_HOST=127.0.0.1:5432 mvn spring-boot:run

or

    POSTGRES_HOST=127.0.0.1:5432 java -jar target/simpleTCFS-0.0.1-SNAPSHOT.jar

To run the cli (from the corresponding folder):

    mvn spring-boot:run

or

    java -jar target/cli-0.0.1-SNAPSHOT.jar

**NOTE: To prevent unnecessary complexity, do not use "docker run" on the cli and the backend. USE "docker compose".**


## Tips & Troubleshoot

### Windows specific terminals

Few terminals are not considered as a TTY which will lead to an error at the `docker attach cli` command run. According the terminal used it might be necessary to prepend the command with another one. For example for `MinGW64` : 

```
$ docker attach cli
the input device is not a TTY.  If you are using mintty, try prefixing the command with 'winpty'

$ winpty docker attach cli
shell:>
```

## Docker Desktop Backend on Windows

The backend used for Docker Desktop on Windows can be either WSL or Hyper-V. WSL might require an update/upgrade. The procedure can be found on the following page and requires a restart : [https://aka.ms/wsl2kernel](https://aka.ms/wsl2kernel)

### How to detach from the CLI without stopping it ?

As mentionned on the [Docker CLI documentation](https://docs.docker.com/engine/reference/commandline/attach/#description) it is possible to detach from a running container and let it run using `CTRL+P` then `CTRL+Q`.

### build_all.sh output according the environment

The `build_all.sh` script output can be slightly different on windows than on Linux or Mac OS X depending on the environment it is executed without causing any damages. See the following (mingw64 terminal installed by git installer) :

```
** Building all
Compiling the TCF Spring BACKEND within a multi-stage docker build
#1 [internal] load build definition from Dockerfile
#1 sha256:b4da1a09722684c536ca109a15d57a497155b023ef064b46bd0202cd907f2695
#1 transferring dockerfile: 841B done
#1 DONE 0.0s

#2 [internal] load .dockerignore
#2 sha256:e317355cc535cec5252170bc3f4f01faad40d922e26e7fdceb6a256560d58447
#2 transferring context: 2B done
#2 DONE 0.0s

#4 [internal] load metadata for docker.io/library/eclipse-temurin:25-jdk-noble
#4 sha256:a51bde80cf0615ff53399b6efd508bc3dc742fee4204aebe09d433f9034dcb55
#4 DONE 10.0s

[...]
