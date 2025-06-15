describe("Giftcard gebruiken bij bestelling", () => {
  beforeEach(() => {
    cy.intercept("POST", "/api/login", {
      statusCode: 200,
      body: {
        token: "fake-jwt-token",
        user: { id: 1, name: "Test Gebruiker", email: "admin@testemail.com" },
      },
    }).as("login");

    cy.intercept("POST", "/api/giftcards/apply", (req) => {
      if (req.body.code === "GIFT-VALID-500") {
        req.reply({
          statusCode: 200,
          body: { success: true, amount: 500 },
        });
      } else {
        req.reply({
          statusCode: 400,
          body: { success: false, message: "Invalid giftcard code" },
        });
      }
    }).as("applyGiftcard");

    cy.fixture("giftcard-order.json").then((orders) => {
      cy.intercept("GET", "/api/orders", { body: orders }).as("getOrders");
    });
  });

  it("Koopt giftcard, gebruikt giftcard bij nieuwe bestelling en rondt af", () => {
    cy.visit("/login");

    cy.get("input[name=email]").type("admin@testemail.com");
    cy.get("input[name=password]").type("Ducks123!");
    cy.get("button[type=submit]").click();

    cy.contains("Order History");

    cy.contains("All product").click();
    cy.url().should("include", "/products");

    cy.contains("Giftcard $500").click();
    cy.contains("Add to cart").click();

    cy.contains("Giftcard $500");
    cy.contains("$500");

    cy.contains("Add to cart").click();

    cy.get('button[routerLink="/cart"]').click();

    cy.get('input.giftcard-input').type("GIFT-VALID-500");
    cy.contains("Apply Gift Card").click();

    cy.contains("checkout").click();

    cy.url().should("include", "/checkout");

    cy.get('[formControlName="firstName"]').type("Jan");
    cy.get('[formControlName="lastName"]').type("Jansen");
    cy.get('[formControlName="infix"]').type("de");
    cy.get('[formControlName="address"]').type("Straatweg");
    cy.get('[formControlName="houseNumber"]').type("42");
    cy.get('[formControlName="postcode"]').type("1234AB");
    cy.get('[formControlName="phoneNumber"]').type("061234567");

    cy.get("button[type=submit]").click();

  });
});
