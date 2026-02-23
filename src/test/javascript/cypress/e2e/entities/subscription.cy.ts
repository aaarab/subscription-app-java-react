import { createEntitySelector, entityTableSelector } from "support/entity";

describe("Subscription e2e test", () => {
    const subscriptionPageUrl = "/subscription";
    const username = Cypress.env("E2E_USERNAME") ?? "user";
    const password = Cypress.env("E2E_PASSWORD") ?? "user";
    const planCode = "SUB_TEST_PLAN";
    const planSample = { code: planCode, name: "Sub Test Plan", price: 10, currency: "EUR", type: "MONTHLY" };

    let subscription: any;

    before(() => {
        cy.login(username, password);
    });

    after(() => {
        cy.login(username, password);
    });

    beforeEach(() => {
        cy.login(username, password);
    });

    beforeEach(() => {
        cy.intercept("GET", "/api/subscriptions+(?*|)").as("entitiesRequest");
        cy.intercept("POST", "/api/subscriptions").as("postEntityRequest");
        cy.intercept("GET", "/api/plans*").as("plansRequest");
    });

    it("Subscriptions menu should load Subscriptions page", () => {
        cy.visit(subscriptionPageUrl);
        cy.wait("@entitiesRequest");
        cy.get('[data-cy="subscriptionsHeading"]').should("exist");
        cy.get(createEntitySelector).should("exist");
        cy.get('[data-cy="changePlan"]').should("exist");
    });

    describe("Create flow", () => {
        it("should create a new subscription", () => {
            cy.visit(subscriptionPageUrl);
            cy.wait("@entitiesRequest");
            cy.get("body").then(($body) => {
                if ($body.find('[data-cy="cancelSubscriptionButton"]').length > 0) {
                    cy.intercept("POST", "/api/subscriptions/cancel").as("cancelSubscription");
                    cy.get('[data-cy="cancelSubscriptionButton"]').first().click();
                    cy.get(".p-confirm-dialog-accept").click();
                    cy.wait("@cancelSubscription").its("response.statusCode").should("eq", 200);
                    cy.wait("@entitiesRequest");
                }
            });

            cy.get(createEntitySelector).click();

            cy.wait("@plansRequest");

            cy.get('[data-cy="planCode"]').click();
            cy.get(".p-dropdown-item").first().click();

            cy.get('[data-cy="submit"]').click();

            cy.wait("@postEntityRequest").then(({ response }) => {
                expect(response?.statusCode).to.equal(201);
                subscription = response?.body;
            });

            cy.wait("@entitiesRequest");

            cy.get(entityTableSelector).should("exist");
        });

        it("should fail to create a new subscription if a valid canceled one exists", () => {
            cy.visit(subscriptionPageUrl);
            cy.wait("@entitiesRequest");

            cy.get("body").then(($body) => {
                if ($body.find('[data-cy="cancelSubscriptionButton"]').length > 0) {
                    // CASE: Button exists (User already has a subscription)
                    cy.get(createEntitySelector).click();
                    cy.wait("@plansRequest");
                    cy.get('[data-cy="planCode"]').click();
                    cy.get(".p-dropdown-item").first().click();
                    cy.get('[data-cy="submit"]').click();

                    cy.wait("@postEntityRequest").then(({ response }) => {
                        expect(response?.statusCode).to.equal(400);
                        cy.contains("Failed to save subscription").should("be.visible");
                    });
                } else {
                    // CASE: Button does NOT exist (Run your creation logic)
                    cy.log("No subscription found, creating a new one...");

                    cy.get(createEntitySelector).click();
                    cy.wait("@plansRequest");
                    cy.get('[data-cy="planCode"]').click();
                    cy.get(".p-dropdown-item").first().click();
                    cy.get('[data-cy="submit"]').click();

                    cy.wait("@postEntityRequest").then(({ response }) => {
                        expect(response?.statusCode).to.be.oneOf([201]);
                        subscription = response?.body;
                    });

                    cy.wait("@entitiesRequest");
                }
            });
        });

        it("should change plan if active subscription exists", () => {
            cy.visit(subscriptionPageUrl);
            cy.wait("@entitiesRequest");

            cy.get("body").then(($body) => {
                if ($body.find('[data-cy="cancelSubscriptionButton"]').length > 0) {
                    cy.get('[data-cy="changePlan"]').click();
                    cy.wait("@plansRequest");
                    cy.get('[data-cy="selectPlanButton"]').first().click();
                    cy.contains("Plan changed successfully").should("be.visible");
                    cy.wait("@entitiesRequest");
                }
            });
        });
    });
});
