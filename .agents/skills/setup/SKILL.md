---
name: setup
description: Set up this project on a machine so the app builds, tests pass and it runs locally. Use when someone has just cloned the repo, asks to "set up" or "get this running", or when the app fails to start because a tool, the database or a setting in .env is missing.
---

# Set up this project

Take the person from a fresh clone to a running app. Work through the steps in order, check each one
before moving on, and stop at the first thing that needs the person: a tool to install, a value only
they can supply, or a choice about their machine.

## Rules

- `.env` holds secrets. Never open it with a file-reading tool and never print a value from it. To see
  which settings are present, list the names only: `grep -o "^[A-Z_0-9]*=" .env`.
- The person creates API keys and AWS access keys themselves and types them into `.env`. Never ask for
  a secret to be pasted into the conversation.
- Ask before installing anything, before starting or stopping a database server, and before starting
  the app. Starting the app runs the database migrations.
- A machine may already run Postgres for other projects. Look at what is there before changing it.

## 1. Check the tools

Report what is installed and what is missing. Do not install without asking.

| Tool | Needed for | Check |
| --- | --- | --- |
| Java 21 | building and running the app | `java -version` |
| Node and npm | the frontend build, which Gradle runs | `node --version` |
| Docker, running | the tests, and generating a migration | `docker info` |
| Postgres 18 with pgvector | the app's database | `psql --version`, and step 3 |
| AWS CLI | only for setting up Library file storage | `aws --version` |

With Homebrew, Postgres and pgvector come from `brew install postgresql@18 pgvector`.

## 2. Create `.env`

If `.env` does not exist, copy `.env.example` to it. Each setting is explained in `.env.example`;
point the person there instead of repeating it.

Then list the names set in `.env` and compare them with `.env.example`. Tell the person which are
still empty and what each one is for:

- `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD`, `DB_NAME`: required. The person picks the user,
  password and database name; step 3 creates them.
- `TMDB_API_KEY`: required. The app does not start without it.
- `ANTHROPIC_API_KEY`, `OPENAI_API_KEY`, `GEMINI_API_KEY`: each turns on one provider in the AI chat.
  `OPENAI_API_KEY` also makes Library documents searchable.
- `MCP_TOKEN`: the `/mcp` endpoint refuses every request until this is set.
- `S3_BUCKET`, `AWS_REGION`, `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`: needed only to upload files
  to the Library. `infra/README.md` describes the buckets and the access key's permissions.

## 3. Create the database

Check the server is running and is version 18:

```bash
psql -U postgres -d postgres -At -c "select version()"
```

`bin/setup_database` connects as a superuser named `postgres`. A Homebrew server's superuser is the
Mac's user name instead, so that role may not exist. If the command above fails for that reason, ask
before creating it: `createuser -s postgres`.

Then, from the repo root:

```bash
./bin/setup_database
```

It reads `.env`, creates the app's user and database, and creates the `vector` extension. Running it
a second time prints "already exists" errors, which are harmless.

If the app later fails to start with `permission denied for schema public`, the app's user cannot
create tables in the new database. Make it the owner, using the names from `.env`:

```bash
psql -U postgres -c 'ALTER DATABASE "<DB_NAME>" OWNER TO "<DB_USER>"'
```

## 4. Build

```bash
./gradlew build
```

This installs the frontend's packages, builds the frontend, generates code and runs every test. The
tests start their own Postgres in Docker, so they do not need the database from step 3, and Docker
must be running. A first build downloads a lot and takes several minutes.

## 5. Run

Ask first, then:

```bash
./gradlew bootRun
```

The app applies its migrations to the database from step 3 and serves on `PORT` from `.env`, 8080
unless changed. Check the home page answers:

```bash
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8080/
```

While working on the frontend, `./gradlew watchFrontend` in a second terminal rebuilds it as files
change. `README.md` lists the other everyday commands.

## 6. Report

Say what was checked and what the result was, what the person still has to supply, and which optional
parts are not set up, such as AI providers, MCP or Library storage.
