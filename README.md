# Store
trying to learn a little about archtecture and with a broad scope

## Docker

The PostgreSQL service is defined at the repository root so other projects can
share the same database server. The product API has its own Compose file.

1. Copy `.env.example` to `.env` and adjust the local settings if needed.
2. From the repository root, start the shared database with
   `docker compose up -d`.
3. Start the API with `docker compose -f back-product-management/compose.yaml up --build -d`.
4. The API is available at `http://localhost:8080`; PostgreSQL is available at
   `localhost:5432` from the host and `store-postgres:5432` from containers on
   the shared `store-shared-services` network.

The database initialization script creates the `products` table when the
PostgreSQL data volume is first initialized. To stop services, use
`docker compose -f back-product-management/compose.yaml down` for the API and
`docker compose down` for PostgreSQL. The database volume is retained.
