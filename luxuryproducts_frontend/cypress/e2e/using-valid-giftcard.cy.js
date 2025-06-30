describe("Giftcard gebruiken bij bestelling", () => {
  beforeEach(() => {
    cy.intercept("POST", "/api/auth/login", {
      statusCode: 200,
      body: {
        email: "admin@testemail.com",
        token: "fake-jwt-token",
        role: "ADMIN",
        refreshToken: "fake-refresh-token",
      },
    }).as("login");
    cy.intercept("GET", "/api/products", {
      statusCode: 200,
      body: [
        {
          productId: 1,
          name: "Giftcard $9999",
          price: 9999.0,
          description: "A $9999 gift card",
          brand: "Luxury Products",
          giftcard: true,
          imageUrls: [{ imageUrl: "https://example.com/giftcard.jpg" }],
        },
      ],
    }).as("getProducts");

    cy.intercept("GET", "/api/giftcards/balance/GIFT-VALID-500", {
      statusCode: 200,
      body: 500,
    }).as("getGiftcardBalance");

    cy.intercept("GET", "/api/giftcards/validate*", (req) => {
      const code = req.query.code;
      if (code === "GIFT-VALID-500") {
        req.reply({
          statusCode: 200,
          body: true,
        });
      } else {
        req.reply({
          statusCode: 200,
          body: false,
        });
      }
    }).as("validateGiftcard");

    cy.intercept("POST", "/api/giftcards/update-balance", (req) => {
      if (req.body.code === "GIFT-VALID-500") {
        req.reply({
          statusCode: 200,
          body: {
            id: 1,
            code: "GIFT-VALID-500",
            originalAmount: 500,
            currentBalance: 0,
            expiryDate: "2025-06-16T12:00:00",
            active: false,
          },
        });
      } else {
        req.reply({
          statusCode: 400,
          body: { message: "Invalid giftcard code" },
        });
      }
    }).as("updateGiftcardBalance");

    cy.fixture("giftcard-order.json").then((orders) => {
      cy.intercept("GET", "/api/orders", { body: orders }).as("getOrders");
    });
  });

  it("Koopt giftcard, gebruikt giftcard bij nieuwe bestelling en rondt af", () => {
    cy.visit("/login");
    cy.get("input[name=email]").type("admin@testemail.com");
    cy.get("input[name=password]").type("Ducks123!");
    cy.get("button[type=submit]").click();

    cy.wait("@login");

    cy.window().then((win) => {
      win.localStorage.setItem("token", "fake-jwt-token");
    });

    cy.window().then((win) => {
      expect(win.localStorage.getItem("token")).to.equal("fake-jwt-token");
    });

    cy.contains("All product").click();
    cy.url().should("include", "/products");
    cy.wait("@getProducts");

    cy.contains("Giftcard $9999");
    cy.contains("Buy Now").click();

    cy.contains("Giftcard $9999");
    cy.contains("$9999");

    cy.contains("Buy Now").click();

    cy.get('button[routerLink="/cart"]').click();

    cy.get("input.giftcard-input").type("GIFT-VALID-500");
    cy.get("button").contains("Apply Gift Card").click();

    cy.contains("GIFT-VALID-500").should("be.visible");

    cy.wait("@validateGiftcard");
    cy.wait("@getGiftcardBalance");

    cy.contains("Gift Card Discount:");

    cy.window().then((win) => {
      win.localStorage.setItem("token", "fake-jwt-token");
      win.localStorage.setItem("userEmail", "admin@testemail.com");
      win.localStorage.setItem("userRole", "ADMIN");
    });

    cy.contains("Checkout").click();

    cy.url().should("include", "/checkout");

    cy.get('[formControlName="firstName"]').type("Jan");
    cy.get('[formControlName="lastName"]').type("Jansen");
    cy.get('[formControlName="infix"]').type("de");
    cy.get('[formControlName="address"]').type("Straatweg");
    cy.get('[formControlName="houseNumber"]').type("42");
    cy.get('[formControlName="postcode"]').type("1234AB");
    cy.get('[formControlName="phoneNumber"]').type("0612345678");
    cy.get('[formControlName="email"]').type("user@testemail.com");

    cy.get("button[type=submit]").click();
  });
});
