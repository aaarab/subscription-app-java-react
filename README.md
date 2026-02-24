# React + TypeScript + Vite

This template provides a minimal setup to get React working in Vite with HMR and some ESLint rules.

Currently, two official plugins are available:

- [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react) uses [Babel](https://babeljs.io/) (or [oxc](https://oxc.rs) when used in [rolldown-vite](https://vite.dev/guide/rolldown)) for Fast Refresh
- [@vitejs/plugin-react-swc](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react-swc) uses [SWC](https://swc.rs/) for Fast Refresh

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