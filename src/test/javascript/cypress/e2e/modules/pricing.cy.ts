import { pricingLinkSelector } from "support/navbar";
import { entityTableSelector } from "../../support/entity";

describe("Pricing e2e test", () => {
    const pricingPageUrl = "/pricing";
    const pricingPageUrlPattern = new RegExp("/pricing");
    const registerPageUrlPattern = new RegExp("/register\\?code=.*$");

    beforeEach(() => {
        cy.intercept("GET", "/api/plans").as("entitiesRequest");
    });

    it("should load Pricing page", () => {
        cy.visit("/");
        cy.get(pricingLinkSelector).click();
        cy.url().should("match", pricingPageUrlPattern);
        cy.get("h1").should("contain", "Pricing");
        cy.get("p").should("contain", "You can cancel or change your plan any time.");
    });

    it("should load plans, verify HTTP response status and URL", () => {
        cy.visit("/");
        cy.get(pricingLinkSelector).click();

        cy.wait("@entitiesRequest").then((interception) => {
            expect(interception.request.url).to.contain("/api/plans");
            expect(interception.response.statusCode).to.equal(200);

            expect(interception.response.body).to.be.an("array");

            cy.get(entityTableSelector).should("exist");
        });

        cy.url().should("match", pricingPageUrlPattern);
    });

    it("should display plans and navigate to register on selection", () => {
        const mockPlans = [
            {
                code: "E2E_TEST",
                name: "E2E Test Plan",
                price: 9.99,
                currency: "USD",
                type: "MONTHLY",
                features: ["E2E Feature"],
            },
        ];

        cy.intercept("GET", "/api/plans", {
            statusCode: 200,
            body: mockPlans,
        }).as("mockedEntitiesRequest");

        cy.visit("/");
        cy.get(pricingLinkSelector).click();
        cy.wait("@mockedEntitiesRequest");

        cy.get(entityTableSelector).should("exist");
        cy.contains("E2E Test Plan").should("be.visible");

        cy.get('[data-cy="selectPlanButton"]').first().click();
        cy.url().should("match", registerPageUrlPattern);
        cy.url().should("include", "code=E2E_TEST");
    });
});
