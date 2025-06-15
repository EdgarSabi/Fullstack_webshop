describe("Ongeldige giftcard invoeren", () => {
  beforeEach(() => {
    cy.intercept("POST", "/api/login", {
      statusCode: 200,
      body: {
        token: "fake-jwt-token",
        user: { id: 1, name: "Test Gebruiker" },
      },
    }).as("login");

    cy.fixture("giftcard-order.json").then((orders) => {
      cy.intercept("GET", "/api/orders", { body: orders }).as("getOrders");
    });
  });

  it("Ongeldige giftcard invoeren", () => {
    cy.visit("/login");

    cy.get("input[name=email]").type("admin@testemail.com");
    cy.get("input[name=password]").type("Ducks123!");
    cy.get("button[type=submit]").click();

    cy.contains("Order History");

    cy.contains("All product").click();
    cy.url().should("include", "/products");

    cy.contains("Omega Speedmaster").click();
    cy.contains("Add to cart").click();

    cy.get('button[routerLink="/cart"]').click();

    cy.get("input.giftcard-input").type("ONGELDIG123");
    cy.get("button").contains("Apply Gift Card").click();

    cy.contains("Invalid gift card code").should("be.visible");
  });
});
