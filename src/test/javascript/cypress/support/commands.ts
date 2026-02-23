/// <reference types="cypress" />
// ***********************************************
// This example commands.ts shows you how to
// create various custom commands and overwrite
// existing commands.
//
// For more comprehensive examples of custom
// commands please read more here:
// https://on.cypress.io/custom-commands
// ***********************************************

const entityItemsSelector = '[data-cy="entityItems"]';

Cypress.Commands.add("login", (username: string, password: string) => {
    cy.session(
        [username, password],
        () => {
            cy.getOauth2Data();
            cy.get("@oauth2Data").then((oauth2Data) => {
                cy.oauthLogin(oauth2Data, username, password);
            });
        },
        {
            validate() {
                cy.authenticatedRequest({ url: "/api/account" }).its("status").should("eq", 200);
            },
        },
    );
});

Cypress.Commands.add("clickOnEntityMenuItem", (entityName: string) => {
    cy.get(entityItemsSelector).click();
    return cy.get(entityName).click({ force: true });
});

Cypress.Commands.add("authenticatedRequest", (data) => {
    return cy.getCookie("XSRF-TOKEN").then((csrfCookie) => {
        return cy.request({
            ...data,
            headers: {
                ...data.headers,
                "X-XSRF-TOKEN": csrfCookie?.value,
            },
        });
    });
});

declare global {
    namespace Cypress {
        interface Chainable {
            login(email: string, password: string): Chainable<void>;
            clickOnEntityMenuItem(entityName: string): Cypress.Chainable;
            authenticatedRequest(data): Cypress.Chainable;
        }
    }
}

export {};
