describe("System Sanity Check", () => {
    it("should load the homepage and find the root element", () => {
        // 1. Visit the app (mapped to port 4200 via cypress.config.ts)
        cy.visit("/");

        cy.get("#root").should("exist");
    });
});
