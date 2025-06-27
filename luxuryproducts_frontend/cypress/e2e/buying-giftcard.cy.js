describe("Giftcard kopen en controleren in bestelling", () => {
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
  });

  it("Koopt giftcard en controleert bestelling", () => {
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

    cy.get('button[routerLink="/cart"]').click();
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

    cy.contains("Giftcard $500");
    cy.contains("$500");
  });
});
