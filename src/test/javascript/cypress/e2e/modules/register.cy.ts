const usernameRegisterSelector = '[data-cy="login"]';
const emailRegisterSelector = '[data-cy="email"]';
const firstNameRegisterSelector = '[data-cy="firstName"]';
const lastNameRegisterSelector = '[data-cy="lastName"]';
const submitRegisterSelector = '[data-cy="submit"]';
const classInvalid = "p-invalid";
const classValid = "ng-valid";

describe("Registration", () => {
    beforeEach(() => {
        cy.intercept("GET", "/api/plans", [
            { code: "MONTHLY", name: "Monthly", price: 10, currency: "EUR", type: "MONTHLY" },
        ]).as("getPlans");
        cy.visit("/register");
        cy.wait("@getPlans");
    });

    beforeEach(() => {
        cy.intercept("POST", "**/api/register", { statusCode: 201 }).as("registerSave");
    });

    it("should load the register page", () => {
        cy.get(submitRegisterSelector).should("be.visible");
    });

    it("requires username", () => {
        cy.get(usernameRegisterSelector).type("t").clear().blur();
        cy.get(usernameRegisterSelector).should("have.class", classInvalid);
        cy.get(usernameRegisterSelector).type("test");
        cy.get(usernameRegisterSelector).blur();
        cy.get(usernameRegisterSelector).should("not.have.class", classInvalid);
    });

    it("should not accept invalid email", () => {
        cy.get(emailRegisterSelector).type("testtest.fr").blur();
        cy.get(emailRegisterSelector).should("have.class", classInvalid);
    });

    it("requires email in correct format", () => {
        cy.get(emailRegisterSelector).type("test@test.fr").blur();
        cy.get(emailRegisterSelector).should("not.have.class", classInvalid);
    });

    it("requires first name", () => {
        cy.get(firstNameRegisterSelector).type("J").clear().blur();
        cy.get(firstNameRegisterSelector).should("have.class", classInvalid);
        cy.get(firstNameRegisterSelector).type("John");
        cy.get(firstNameRegisterSelector).blur();
        cy.get(firstNameRegisterSelector).should("not.have.class", classInvalid);
    });

    it("requires last name", () => {
        cy.get(lastNameRegisterSelector).type("D").clear().blur();
        cy.get(lastNameRegisterSelector).should("have.class", classInvalid);
        cy.get(lastNameRegisterSelector).type("Doe");
        cy.get(lastNameRegisterSelector).blur();
        cy.get(lastNameRegisterSelector).should("not.have.class", classInvalid);
    });

    it("register a valid user", () => {
        const randomId = Math.floor(Math.random() * 10000);
        const randomEmail = `user${randomId}@example.com`;
        const randomUsername = `user${randomId}`;

        cy.get(usernameRegisterSelector).type(randomUsername);
        cy.get(emailRegisterSelector).type(randomEmail);
        cy.get(firstNameRegisterSelector).type("John");
        cy.get(lastNameRegisterSelector).type("Doe");

        cy.get('[data-cy="planCode"]').click();
        cy.get(".p-dropdown-item").contains("Monthly").click();

        cy.get('[data-cy="agree"]').click();
        cy.get(submitRegisterSelector).click();
        cy.wait("@registerSave").then(({ response }) => expect(response?.statusCode).to.equal(201));
    });
});
