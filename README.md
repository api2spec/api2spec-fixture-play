# api2spec-fixture-play

A Play Framework (Scala) API fixture for testing api2spec.

## Requirements

- Docker and Docker Compose
- Or locally: JDK 21+, sbt 1.9.8+, Scala 3.3.1

## Docker Development

### Start the application

```bash
docker compose up app
```

The application will be available at http://localhost:9000

### Interactive development shell

```bash
docker compose run --rm dev
```

This opens a bash shell inside the container where you can run sbt commands:

```bash
sbt compile    # Compile the project
sbt run        # Run the application
sbt test       # Run tests
sbt console    # Open Scala REPL
```

### Rebuild after changes to build files

```bash
docker compose build
```

## Local Development

If you have sbt installed locally:

```bash
sbt run
```

## API Endpoints

### Health

- `GET /health` - Health check
- `GET /health/ready` - Readiness check

### Users

- `GET /users` - List all users
- `GET /users/:id` - Get user by ID
- `POST /users` - Create a new user
- `PUT /users/:id` - Update a user
- `DELETE /users/:id` - Delete a user
- `GET /users/:userId/posts` - Get posts by user

### Posts

- `GET /posts` - List all posts (supports `limit` and `offset` query params)
- `GET /posts/:id` - Get post by ID
- `POST /posts` - Create a new post

## Project Structure

```
.
├── app/
│   └── controllers/
│       ├── HealthController.scala
│       ├── UserController.scala
│       └── PostController.scala
├── conf/
│   ├── application.conf
│   └── routes
├── project/
│   ├── build.properties
│   └── plugins.sbt
├── build.sbt
├── docker-compose.yml
├── Dockerfile
└── README.md
```
