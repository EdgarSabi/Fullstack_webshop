describe("Een productvariant bestellen", () => {
    beforeEach(() => {
        cy.intercept("POST", "/api/auth/login", {
            statusCode: 200,
            body: {
                email: "user@testemail.com",
                token: "fake-jwt-token",
                role: "CUSTOMER",
                refreshToken: "fake-refresh-token",
            },
        }).as("login");

        cy.intercept("GET", "/api/users/user@testemail.com", {
            statusCode: 200,
            body: {
                userId: 1,
                email: "user@testemail.com",
                name: "Test User",
                role: "CUSTOMER",
            }
        }).as("getUser");

        cy.intercept("GET", "/api/products", {
            statusCode: 200,
            body: [
                {
                    productId: 2,
                    name: "Test Product",
                    price: 100.0,
                    description: "A test product with variants",
                    brand: "Test Brand",
                    warranty: "Test Warranty",
                    giftcard: false,
                    imageUrls: [{ imageUrl: "https://example.com/product.jpg" }],
                    variants: [
                        {
                            variantId: 1,
                            sku: "Test Variant v1",
                            price: 102.0,
                            currency: "EUR",
                            stock: 3,
                            productId: 2,
                            attributes: {
                                color: ["Brown"],
                                material: ["Steel"],
                                size: ["S"]
                            }
                        },
                        {
                            variantId: 2,
                            sku: "Test Variant v2",
                            price: 120.0,
                            currency: "EUR",
                            stock: 7,
                            productId: 2,
                            attributes: {
                                color: ["White"],
                                material: ["Aluminium"],
                                size: ["M"]
                            }
                        }
                    ]
                },
            ],
        }).as("getProducts");

        cy.intercept("GET", "/api/products/2", {
            statusCode: 200,
            body: {
                productId: 2,
                name: "Test Product",
                price: 100.0,
                description: "A test product with variants",
                brand: "Test Brand",
                warranty: "Test Warranty",
                giftcard: false,
                imageUrls: [{ imageUrl: "https://example.com/product.jpg" }],
                variants: [
                    {
                        variantId: 1,
                        sku: "Test Variant v1",
                        price: 102.0,
                        currency: "EUR",
                        stock: 3,
                        productId: 2,
                        attributes: {
                            color: ["Brown"],
                            material: ["Steel"],
                            size: ["S"],
                        },
                    },
                    {
                        variantId: 2,
                        sku: "Test Variant v2",
                        price: 120.0,
                        currency: "EUR",
                        stock: 7,
                        productId: 2,
                        attributes: {
                            color: ["White"],
                            material: ["Aluminium"],
                            size: ["M"],
                        },
                    },
                ],
            },
        }).as("getProductById");

        cy.intercept("GET", "/api/variants/by-product-id/2", {
            statusCode: 200,
            body: [
                {
                    variantId: 1,
                    sku: "Test Variant v1",
                    price: 102.0,
                    currency: "EUR",
                    stock: 3,
                    productId: 2,
                    attributes: {
                        color: ["Brown"],
                        material: ["Steel"],
                        size: ["S"]
                    }
                },
                {
                    variantId: 2,
                    sku: "Test Variant v2",
                    price: 120.0,
                    currency: "EUR",
                    stock: 7,
                    productId: 2,
                    attributes: {
                        color: ["White"],
                        material: ["Aluminium"],
                        size: ["M"]
                    }
                }
            ],
        }).as("getVariantByProductId");

        cy.intercept("POST", "/api/orders", (req) => {
            req.reply({
                statusCode: 201,
                body: {
                    orderId: 1,
                    totalPrice: 500.0,
                    date: "2025-06-02T11:14:18.138Z",
                    status: "Pending",
                    userId: 1,
                    orderItemVariants: [
                        {
                            orderItemId: 123456,
                            quantity: 1,
                            variantId: 1,
                            subtotal: 500.0,
                            variant: {
                                variantId: 1,
                                sku: "Test Variant v1",
                                price: 102.0,
                                currency: "EUR",
                                stock: 3,
                                productId: 2,
                                attributes: {
                                    color: ["Brown"],
                                    material: ["Steel"],
                                    size: ["S"]
                                }
                            }
                        }
                    ],
                    retour: false
                }
            });
        }).as("createOrder");
    });

    it("Bestelt een productvariant en rondt af", () => {

        cy.visit("/login");
        cy.get("input[name=email]").type("user@testemail.com");
        cy.get("input[name=password]").type("Password123!");
        cy.get("button[type=submit]").click();

        cy.wait("@login");

        cy.window().then((win) => {
            win.localStorage.setItem("authToken", "fake-jwt-token");
            win.localStorage.setItem("refreshToken", "fake-refresh-token");
            win.localStorage.setItem("userEmail", "user@testemail.com");
            win.localStorage.setItem("userRole", "CUSTOMER");
        });

        cy.contains("All product").click();
        cy.url().should("include", "/products");
        cy.wait("@getProducts");

        cy.contains("Test Product").click();

        cy.contains("Variant v1").click();

        cy.get('button[routerLink="/cart"]').click();

        cy.contains("Variant v1");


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

        cy.wait("@createOrder");

        cy.contains("Cancel").click();

        cy.get('simple-snack-bar')
            .should('be.visible')
            .and('contain.text', 'Order placed');
    });
});
