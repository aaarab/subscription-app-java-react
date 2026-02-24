# React + TypeScript + Vite

### 🚨 MVP

#### User Story

> As a customer, I can subscribe to a service with automatic renewal.\
> Subscription plans include: `MONTHLY`, `QUARTERLY`, `ANNUAL`, each with different pricing.

#### User Story

> As a customer, I can upgrade or downgrade my subscription at any time.\
> The system calculates prorated amounts and applies them to the next billing cycle.

### 🛠️ Tech Stack

- **Backend:** Spring Boot, Keycloak, PostgreSQL, Redis
- **Frontend:** React
- **Testing:** Vitest, Cypress, JUnit, Mockito

## React Compiler

The React Compiler is enabled on this template. See [this documentation](https://react.dev/learn/react-compiler) for more information.

Note: This will impact Vite dev & build performances.

## Expanding the ESLint configuration

If you are developing a production application, we recommend updating the configuration to enable type-aware lint rules:

## To create liquibase changle log
1 `mvn compile`
2 `mvn compile liquibase:diff -DdiffName=create-example-table`
3 `mvn liquibase:update`

## To run java unit test
`mvn test`
`mvn test -Dspring.profiles.active=test` with custom profile.

## To Run unit test:
`npm run test` without watch mode.
`npm run test:watch` watch mode.

## To Run all test:
1 `CYPRESS_BASE_URL=http://localhost:5173 npm run test:e2e`

2 to run a single test:
`CYPRESS_BASE_URL=http://localhost:4200 npx cypress run --spec "cypress/e2e/sanity.cy.ts"`

## TO Run the application
`docker-compose --env-file dev.env  -f src/main/docker/app.yml up -d`

## TO stop the containers and remove all volumes.
`docker-compose --env-file dev.env  -f src/main/docker/app.yml down -v`