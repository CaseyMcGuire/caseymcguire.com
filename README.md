

In order to start:
```
./gradlew bootRun
```

In order to rebuild the frontend as files change:

```
./gradlew watchFrontend
```

In order to rebuild relay: 

```
./gradlew buildRelay
```

In order to rebuild database models from the schemas in `submodules/ent-schema`:
```
./gradlew generateEntkt
```

In order to generate a database migration after changing a schema (Docker must be running):
```
./gradlew generateFlywayMigration -Pdescription=describe_the_change
```

In order to regenerate DGS codegen:
```
./gradlew clean generateJava
```

## Installation
1) Set your environment variables by creating a `.env` file based on `.env.example`. 
2) Set up database by running `./bin/setup_database` from project root
