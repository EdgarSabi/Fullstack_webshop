describe("Giftcard Functionality Tests", () => {
  beforeEach(() => {
    // Mock login response
    cy.intercept("POST", "/api/login", {
      statusCode: 200,
      body: {
        token: "fake-jwt-token",
        user: { id: 1, name: "Test User", roles: ["ROLE_ADMIN"] },
      },
    }).as("login");

    // Mock product responses for shopping cart
    cy.intercept("GET", "/api/products", {
      statusCode: 200,
      body: [
        {
          productId: 1,
          name: "Giftcard $500",
          price: 500.0,
          description: "A $500 gift card",
          brand: "Luxury Products",
          isGiftcard: true,
          imageUrls: [{ imageUrl: "https://example.com/giftcard.jpg" }]
        }
      ]
    }).as("getProducts");

    cy.intercept("GET", "/api/products/*", {
      statusCode: 200,
      body: {
        productId: 1,
        name: "Giftcard $500",
        price: 500.0,
        description: "A $500 gift card",
        brand: "Luxury Products",
        isGiftcard: true,
        imageUrls: [{ imageUrl: "https://example.com/giftcard.jpg" }]
      }
    }).as("getProduct");

    cy.intercept("POST", "/api/cart/add", {
      statusCode: 200,
      body: {
        success: true,
        message: "Product added to cart"
      }
    }).as("addToCart");

    cy.intercept("GET", "/api/cart", {
      statusCode: 200,
      body: [
        {
          id: 1,
          product: {
            productId: 1,
            name: "Giftcard $500",
            price: 500.0,
            description: "A $500 gift card",
            brand: "Luxury Products",
            isGiftcard: true,
            imageUrls: [{ imageUrl: "https://example.com/giftcard.jpg" }]
          },
          quantity: 1,
          totalPrice: 500.0
        }
      ]
    }).as("getCart");

    // Mock giftcard responses
    cy.intercept("GET", "/api/giftcards/validate*", {
      statusCode: 200,
      body: true,
    }).as("validateGiftcard");

    cy.intercept("GET", "/api/giftcards/balance/*", {
      statusCode: 200,
      body: 100.0,
    }).as("getGiftcardBalance");

    cy.intercept("POST", "/api/giftcards/redeem", {
      statusCode: 200,
      body: {
        id: 1,
        code: "TESTCODE12345",
        currentBalance: 0.0,
        active: false,
      },
    }).as("redeemGiftcard");

    cy.intercept("GET", "/api/giftcards/purchased*", {
      statusCode: 200,
      body: [
        {
          id: 1,
          code: "TESTCODE12345",
          currentBalance: 100.0,
          active: true,
          product: {
            name: "Test Giftcard",
            price: 100.0,
          },
        },
      ],
    }).as("getPurchasedGiftcards");

    cy.intercept("POST", "/api/giftcards/create-product", {
      statusCode: 200,
      body: {
        id: 2,
        code: "NEWGIFTCARD123",
        currentBalance: 200.0,
        active: true,
      },
    }).as("createGiftcardProduct");
  });

  it("Admin creates a new giftcard product", () => {
    // Login as admin
    cy.visit("/login");
    cy.get("input[name=email]").type("admin@testemail.com");
    cy.get("input[name=password]").type("Ducks123!");
    cy.get("button[type=submit]").click();

    // Navigate to admin dashboard
    cy.contains("Admin Panel").click();
    cy.url().should("include", "/adminpanel");

    // Navigate to create giftcard product page
    cy.contains("Create Giftcard").click();
    cy.url().should("include", "/create-giftcard");

    // Fill in giftcard product details
    cy.get('[formControlName="name"]').type("Premium Giftcard");
    cy.get('[formControlName="description"]').type("A premium gift card for special occasions");
    cy.get('[formControlName="price"]').type("200");
    cy.get('[formControlName="brand"]').type("Luxury Products");
    cy.get('[formControlName="warranty"]').type("2 years");
    cy.get('[formControlName="amount"]').type("50");

    // Submit the form
    cy.get("button[type=submit]").click();

    // Verify success message
    cy.contains("Giftcard successfully created!");
  });

});
