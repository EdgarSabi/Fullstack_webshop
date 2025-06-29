package com.luxuryproductsholding.api.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.luxuryproductsholding.api.dao.*;
import com.luxuryproductsholding.api.models.*;
import com.luxuryproductsholding.api.services.GiftcardService;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;

@Component
public class Seeder {

    private final ProductRepository productRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductSpecificationsRepository productSpecificationsRepository;
    private final VariantRepository variantRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ImageUrlRepository imageUrlRepository;
    private final GiftcardService giftcardService;
    private final GiftcardRepository giftcardRepository;
    private final PasswordEncoder passwordEncoder;

    public Seeder(ProductRepository productRepository, ProductCategoryRepository productCategoryRepository, ProductSpecificationsRepository productSpecificationsRepository, VariantRepository variantRepository, UserRepository userRepository, OrderRepository orderRepository, OrderItemRepository orderItemRepository, ImageUrlRepository imageUrlRepository, GiftcardService giftcardService, GiftcardRepository giftcardRepository, PasswordEncoder passwordEncoder) {
        this.productRepository = productRepository;
        this.productCategoryRepository = productCategoryRepository;
        this.productSpecificationsRepository = productSpecificationsRepository;
        this.variantRepository = variantRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.imageUrlRepository = imageUrlRepository;
        this.giftcardService = giftcardService;
        this.giftcardRepository = giftcardRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @EventListener
    public void Seed(ContextRefreshedEvent event) {
        this.seedProductGiftcardAndVariant();
        try {
            this.seedProductsFromJson();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.seedUser();
        this.seedGiftcards();
    }

    private void seedGiftcards() {
        // Get the admin user
        CustomUser admin = userRepository.findByEmail("admin@mail.com");
        if (admin == null) {
            System.out.println("Admin user not found, skipping giftcard seeding");
            return;
        }

        // Find a giftcard product
        List<Product> giftcardProducts = productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase("Giftcard", "Giftcard");
        Product giftcardProduct = null;

        if (!giftcardProducts.isEmpty()) {
            giftcardProduct = giftcardProducts.stream()
                .filter(Product::isGiftcard)
                .findFirst()
                .orElse(null);
        }

        if (giftcardProduct == null) {
            System.out.println("No giftcard products found, creating a new one");

            // Create a new giftcard product
            giftcardProduct = new Product("Test Giftcard", "TESTGC", 100.0, "Test giftcard for validation", "Luxury Holdings", "2 jaar", 9999, true);
            productRepository.save(giftcardProduct);
            imageUrlRepository.save(new ImageUrl("https://i.ibb.co/j990fn7P/LegeGC.png", giftcardProduct));

            System.out.println("Created new giftcard product: " + giftcardProduct.getName());
        }

        // Create a test giftcard that can be used in tests
        Giftcard testGiftcard = new Giftcard();
        testGiftcard.setCode("TESTCODE12345");
        testGiftcard.setOriginalAmount(100.0);
        testGiftcard.setCurrentBalance(100.0);
        testGiftcard.setExpiryDate(LocalDateTime.now().plusYears(2));
        testGiftcard.setProduct(giftcardProduct);
        testGiftcard.setOwner(admin);
        testGiftcard.setActive(true);

        // Save the giftcard
        giftcardRepository.save(testGiftcard);
        System.out.println("Created test giftcard with code: " + testGiftcard.getCode());
    }

    private void seedUser() {
        CustomUser johndoe = new CustomUser("John", null, "Doe", "Johndoestreet", 00, "0000JD", "2000-01-01", "0612345678", "customer", "johndoe@mail.com", passwordEncoder.encode("Johndoe@password0")); //, Role.CUSTOMER
        CustomUser admin = new CustomUser("admin", null, "admin", "admin", 00, "0000AD", "2000-01-01", "0612345689", "admin", "admin@mail.com", passwordEncoder.encode("Admin@password0")); //, Role.ADMIN

        this.userRepository.saveAll(List.of(johndoe, admin));
    }

    private void seedProductGiftcardAndVariant() {
        ProductCategory watches = new ProductCategory("Horloges");
        ProductCategory bracelets = new ProductCategory("Armbanden");
        ProductCategory bags = new ProductCategory("Tassen");
        ProductCategory glasses = new ProductCategory("Brillen");
        ProductCategory giftcards = new ProductCategory("Giftcards");

        this.productCategoryRepository.saveAll(List.of(watches, bracelets, bags, glasses, giftcards));

        Product p1 = new Product("Rolex Submariner", "RSUB2025", 7999.99, "Iconisch duikhorloge met zwarte wijzerplaat en keramische bezel.", "Rolex", "2 jaar", 5//, watches
                , false);
        productRepository.save(p1);
        imageUrlRepository.save(new ImageUrl("https://i0.wp.com/wannabuyawatch.com/wp-content/uploads/2021/03/52078.jpg?fit=960%2C1280&ssl=1", p1));

        Product p2 = new Product("Omega Speedmaster", "OSPEED1969", 6299.00, "De legendarische Moonwatch, gedragen tijdens Apollo-missies.", "Omega", "2 jaar", 4//, watches
                , false);
        productRepository.save(p2);
        imageUrlRepository.save(new ImageUrl("https://www.eugenevanbaal.nl/media/catalog/product/cache/4f2c711297192d1e648fdfaf4a68b673/3/2/32930445104001.webp", p2));

        Product p3 = new Product("Cartier Love Bracelet", "CLB2025", 7150.00, "Gouden armband met schroefsysteem, symbool van eeuwige liefde.", "Cartier", "2 jaar", 10//, bracelets
                , false);
        productRepository.save(p3);
        imageUrlRepository.save(new ImageUrl("https://a.1stdibscdn.com/archivesE/upload/j_214/15_15/org_mtsj118232/MTSJ118232_l.jpeg?disable=upscale&auto=webp&quality=60&width=1400", p3));

        Product p4 = new Product("Tiffany T Wire Bracelet", "TTWB2025", 3450.00, "Minimalistisch design in 18k goud met iconisch T-ontwerp.", "Tiffany & Co.", "2 jaar", 8//, bracelets
                , false);
        productRepository.save(p4);
        imageUrlRepository.save(new ImageUrl("https://www.net-a-porter.com/variants/images/17957409494218415/in/w2000_q60.jpg", p4));

        Product p5 = new Product("Louis Vuitton Neverfull MM", "LVNFMM2025", 1650.00, "Luxe handtas van gecoat canvas en leer, met LV-monogram.", "Louis Vuitton", "2 jaar", 6//, bags
                , false);
        productRepository.save(p5);
        imageUrlRepository.save(new ImageUrl("https://en.louisvuitton.com/images/is/image/lv/1/PP_VP_L/louis-vuitton-neverfull-mm--N40599_PM1_Side%20view.png?wid=2400&hei=2400", p5));

        Product p6 = new Product("Chanel Classic Flap Bag", "CCFB2025", 7950.00, "Elegante tas met kettingband en quilted leer.", "Chanel", "2 jaar", 3//, bags
                , false);
        productRepository.save(p6);
        imageUrlRepository.save(new ImageUrl("https://images.vestiairecollective.com/images/resized/w=1024,q=75,f=auto,/produit/chanel-timeless-classique-leer-zwart-handtas-48641947-1_3.jpg", p6));

        Product p7 = new Product("Ray-Ban Aviator Gold", "RBAG2025", 599.00, "De originele pilotenbril met gouden frame.", "Ray-Ban", "2 jaar", 15//, glasses
                , false);
        productRepository.save(p7);
        imageUrlRepository.save(new ImageUrl("https://grandvision-media.imgix.net/m/6167739297197404/original_png-0RB3025__001_51__STD__shad__qt.png?w=1440&auto=format", p7));

        Product p8 = new Product("Gucci GG0406S", "GG0406S", 690.00, "Statement zonnebril met oversized lenzen en goudkleurig frame.", "Gucci", "2 jaar", 10//, glasses
                , false);
        productRepository.save(p8);
        imageUrlRepository.save(new ImageUrl("https://grandvision-media.imgix.net/m/7a7a65e179d137dc/original_png-gucci_gg0121o_8056376076967_00025.png?w=1440&auto=format", p8));

        Product p9 = new Product("TAG Heuer Carrera Calibre 5", "THCC5", 2850.00, "Automatisch horloge met sportief design en Zwitserse precisie.", "TAG Heuer", "2 jaar", 5//, watches
                , false);
        productRepository.save(p9);
        imageUrlRepository.save(new ImageUrl("https://chronexttime.imgix.net/V/8/V85849/V85849_1_det.png?w=570&ar=1:1&auto=format&fm=png&q=55&usm=50&usmrad=1.5&dpr=2&trim=color&fit=fill&auto=compress&bg=FFFFFF&bg-remove=true", p9));

        //https://i.ibb.co/j990fn7P/LegeGC.png
        Product gc5 = new Product("Giftcard €50", "GFT50", 50.0, "Digitale cadeaubon ter waarde van €50", "Luxury Holdings", "2 jaar", 9999//, giftcards
                , true);
        productRepository.save(gc5);
        imageUrlRepository.save(new ImageUrl("https://i.ibb.co/j990fn7P/LegeGC.png", gc5));

        Product gc10 = new Product("Giftcard €100", "GFT100", 100.0, "Digitale cadeaubon ter waarde van €100", "Luxury Holdings", "2 jaar", 9999//, giftcards
                , true);
        productRepository.save(gc10);
        imageUrlRepository.save(new ImageUrl("https://i.ibb.co/j990fn7P/LegeGC.png", gc10));

        Product gc25 = new Product("Giftcard €250", "GFT250", 250.0, "Digitale cadeaubon ter waarde van €250", "Luxury Holdings", "2 jaar", 9999//, giftcards
                , true);
        productRepository.save(gc25);
        imageUrlRepository.save(new ImageUrl("https://i.ibb.co/j990fn7P/LegeGC.png", gc25));

        Product gc50 = new Product("Giftcard €500", "GFT500", 500.0, "Digitale cadeaubon ter waarde van €500", "Luxury Holdings", "2 jaar", 9999//, giftcards
                , true);
        productRepository.save(gc50);
        imageUrlRepository.save(new ImageUrl("https://i.ibb.co/j990fn7P/LegeGC.png", gc50));

        Product gc100 = new Product("Giftcard €1.000", "GFT1000", 1000.0, "Digitale cadeaubon ter waarde van €1.000", "Luxury Holdings", "2 jaar", 9999//, giftcards
                , true);
        productRepository.save(gc100);
        imageUrlRepository.save(new ImageUrl("https://i.ibb.co/j990fn7P/LegeGC.png", gc100));

        Product gc250 = new Product("Giftcard €2.500", "GFT2500", 2500.0, "Digitale cadeaubon ter waarde van €2.500", "Luxury Holdings", "2 jaar", 9999//, giftcards
                , true);
        productRepository.save(gc250);
        imageUrlRepository.save(new ImageUrl("https://i.ibb.co/j990fn7P/LegeGC.png", gc250));

        Product gc500 = new Product("Giftcard €5.000", "GFT5000", 5000.0, "Digitale cadeaubon ter waarde van €5.000", "Luxury Holdings", "2 jaar", 9999//, giftcards
                , true);
        productRepository.save(gc500);
        imageUrlRepository.save(new ImageUrl("https://i.ibb.co/j990fn7P/LegeGC.png", gc500));

        Product gc1000 = new Product("Giftcard €10.000", "GFT10000", 10000.0, "Digitale cadeaubon ter waarde van €10.000", "Luxury Holdings", "2 jaar", 9999//, giftcards
                , true);
        productRepository.save(gc1000);
        imageUrlRepository.save(new ImageUrl("https://i.ibb.co/j990fn7P/LegeGC.png", gc1000));


//        varianten 1

        Map<String, List<String>> attributes_p1v1 = new HashMap<>();
        attributes_p1v1.put("color", List.of("Yellow"));
        attributes_p1v1.put("material", List.of("Gold"));
        attributes_p1v1.put("size", List.of("S"));
        Variant p1v1 = new Variant("v1", 8999.99, "EUR", 7L, p1, attributes_p1v1);
        variantRepository.save(p1v1);

        Map<String, List<String>> attributes_p1v2 = new HashMap<>();
        attributes_p1v2.put("color", List.of("Brown"));
        attributes_p1v2.put("material", List.of("Silver"));
        attributes_p1v2.put("size", List.of("M"));
        Variant p1v2 = new Variant("v2", 9999.99, "EUR", 11L, p1, attributes_p1v2);
        variantRepository.save(p1v2);

        Map<String, List<String>> attributes_p1v3 = new HashMap<>();
        attributes_p1v3.put("color", List.of("Orange"));
        attributes_p1v3.put("material", List.of("Copper"));
        attributes_p1v3.put("size", List.of("L"));
        Variant p1v3 = new Variant("v3", 8499.99, "EUR", 9L, p1, attributes_p1v3);
        variantRepository.save(p1v3);

//        varianten 2

        Map<String, List<String>> attributes_p2v1 = new HashMap<>();
        attributes_p2v1.put("color", List.of("Yellow"));
        attributes_p2v1.put("material", List.of("Gold"));
        attributes_p2v1.put("size", List.of("S"));
        Variant p2v1 = new Variant("v1", 6399.00, "EUR", 6L, p2, attributes_p2v1);
        variantRepository.save(p2v1);

        Map<String, List<String>> attributes_p2v2 = new HashMap<>();
        attributes_p2v2.put("color", List.of("Brown"));
        attributes_p2v2.put("material", List.of("Silver"));
        attributes_p2v2.put("size", List.of("M"));
        Variant p2v2 = new Variant("v2", 6699.00, "EUR", 7L, p2, attributes_p2v2);
        variantRepository.save(p2v2);

        Map<String, List<String>> attributes_p2v3 = new HashMap<>();
        attributes_p2v3.put("color", List.of("Orange"));
        attributes_p2v3.put("material", List.of("Copper"));
        attributes_p2v3.put("size", List.of("L"));
        Variant p2v3 = new Variant("v3", 7299.00, "EUR", 9L, p2, attributes_p2v3);
        variantRepository.save(p2v3);

//        varianten 3

        Map<String, List<String>> attributes_p3v1 = new HashMap<>();
        attributes_p3v1.put("color", List.of("Yellow"));
        attributes_p3v1.put("material", List.of("Gold"));
        attributes_p3v1.put("size", List.of("S"));
        Variant p3v1 = new Variant("v1", 7750.00, "EUR", 3L, p3, attributes_p3v1);
        variantRepository.save(p3v1);

        Map<String, List<String>> attributes_p3v2 = new HashMap<>();
        attributes_p3v2.put("color", List.of("Brown"));
        attributes_p3v2.put("material", List.of("Silver"));
        attributes_p3v2.put("size", List.of("M"));
        Variant p3v2 = new Variant("v2", 7850.00, "EUR", 6L, p3, attributes_p3v2);
        variantRepository.save(p3v2);

        Map<String, List<String>> attributes_p3v3 = new HashMap<>();
        attributes_p3v3.put("color", List.of("Orange"));
        attributes_p3v3.put("material", List.of("Copper"));
        attributes_p3v3.put("size", List.of("L"));
        Variant p3v3 = new Variant("v3", 7950.00, "EUR", 9L, p3, attributes_p3v3);
        variantRepository.save(p3v3);

//        varianten 4

        Map<String, List<String>> attributes_p4v1 = new HashMap<>();
        attributes_p4v1.put("color", List.of("Yellow"));
        attributes_p4v1.put("material", List.of("Gold"));
        attributes_p4v1.put("size", List.of("S"));
        Variant p4v1 = new Variant("v1", 3950.00, "EUR", 6L, p4, attributes_p4v1);
        variantRepository.save(p4v1);

        Map<String, List<String>> attributes_p4v2 = new HashMap<>();
        attributes_p4v2.put("color", List.of("Brown"));
        attributes_p4v2.put("material", List.of("Silver"));
        attributes_p4v2.put("size", List.of("M"));
        Variant p4v2 = new Variant("v2", 3750.00, "EUR", 7L, p4, attributes_p4v2);
        variantRepository.save(p4v2);

        Map<String, List<String>> attributes_p4v3 = new HashMap<>();
        attributes_p4v3.put("color", List.of("Orange"));
        attributes_p4v3.put("material", List.of("Copper"));
        attributes_p4v3.put("size", List.of("L"));
        Variant p4v3 = new Variant("v3", 3650.00, "EUR", 11L, p4, attributes_p4v3);
        variantRepository.save(p4v3);

//        varianten 5

        Map<String, List<String>> attributes_p5v1 = new HashMap<>();
        attributes_p5v1.put("color", List.of("Orange"));
        attributes_p5v1.put("material", List.of("leather"));
        attributes_p5v1.put("size", List.of("S"));
        Variant p5v1 = new Variant("v1", 1950.00, "EUR", 9L, p5, attributes_p5v1);
        variantRepository.save(p5v1);

        Map<String, List<String>> attributes_p5v2 = new HashMap<>();
        attributes_p5v2.put("color", List.of("Brown"));
        attributes_p5v2.put("material", List.of("Geocoat Canvas"));
        attributes_p5v2.put("size", List.of("M"));
        Variant p5v2 = new Variant("v2", 1750.00, "EUR", 7L, p5, attributes_p5v2);
        variantRepository.save(p5v2);

        Map<String, List<String>> attributes_p5v3 = new HashMap<>();
        attributes_p5v3.put("color", List.of("Brown"));
        attributes_p5v3.put("material", List.of("Leather"));
        attributes_p5v3.put("size", List.of("L"));
        Variant p5v3 = new Variant("v3", 1850.00, "EUR", 11L, p5, attributes_p5v3);
        variantRepository.save(p5v3);

//        varianten 6

        Map<String, List<String>> attributes_p6v1 = new HashMap<>();
        attributes_p6v1.put("color", List.of("Black"));
        attributes_p6v1.put("material", List.of("Gold"));
        attributes_p6v1.put("size", List.of("S"));
        Variant p6v1 = new Variant("v1", 8950.00, "EUR", 6L, p6, attributes_p6v1);
        variantRepository.save(p6v1);

        Map<String, List<String>> attributes_p6v2 = new HashMap<>();
        attributes_p6v2.put("color", List.of("White"));
        attributes_p6v2.put("material", List.of("Silver"));
        attributes_p6v2.put("size", List.of("M"));
        Variant p6v2 = new Variant("v2", 9950.00, "EUR", 11L, p6, attributes_p6v2);
        variantRepository.save(p6v2);

        Map<String, List<String>> attributes_p6v3 = new HashMap<>();
        attributes_p6v3.put("color", List.of("Orange"));
        attributes_p6v3.put("material", List.of("Copper"));
        attributes_p6v3.put("size", List.of("L"));
        Variant p6v3 = new Variant("v3", 8450.00, "EUR", 9L, p6, attributes_p6v3);
        variantRepository.save(p6v3);

//        varianten 7

        Map<String, List<String>> attributes_p7v1 = new HashMap<>();
        attributes_p7v1.put("color", List.of("Yellow"));
        attributes_p7v1.put("material", List.of("Gold"));
        attributes_p7v1.put("size", List.of("S"));
        Variant p7v1 = new Variant("v1", 599.00, "EUR", 9L, p7, attributes_p7v1);
        variantRepository.save(p7v1);

        Map<String, List<String>> attributes_p7v2 = new HashMap<>();
        attributes_p7v2.put("color", List.of("Black"));
        attributes_p7v2.put("material", List.of("Silver"));
        attributes_p7v2.put("size", List.of("M"));
        Variant p7v2 = new Variant("v2", 799.00, "EUR", 6L, p7, attributes_p7v2);
        variantRepository.save(p7v2);

        Map<String, List<String>> attributes_p7v3 = new HashMap<>();
        attributes_p7v3.put("color", List.of("Orange"));
        attributes_p7v3.put("material", List.of("Copper"));
        attributes_p7v3.put("size", List.of("L"));
        Variant p7v3 = new Variant("v3", 699.00, "EUR", 6L, p7, attributes_p7v3);
        variantRepository.save(p7v3);

//        varianten 8

        Map<String, List<String>> attributes_p8v1 = new HashMap<>();
        attributes_p8v1.put("color", List.of("Yellow"));
        attributes_p8v1.put("material", List.of("Gold"));
        attributes_p8v1.put("size", List.of("S"));
        Variant p8v1 = new Variant("v1", 770.00, "EUR", 7L, p8, attributes_p8v1);
        variantRepository.save(p8v1);

        Map<String, List<String>> attributes_p8v2 = new HashMap<>();
        attributes_p8v2.put("color", List.of("Brown"));
        attributes_p8v2.put("material",List.of("Gold"));
        attributes_p8v2.put("size", List.of("M"));
        Variant p8v2 = new Variant("v2", 760.00, "EUR", 7L, p8, attributes_p8v2);
        variantRepository.save(p8v2);

        Map<String, List<String>> attributes_p8v3 = new HashMap<>();
        attributes_p8v3.put("color", List.of("Orange"));
        attributes_p8v3.put("material", List.of("Copper"));
        attributes_p8v3.put("size", List.of("L"));
        Variant p8v3 = new Variant("v3", 700.00, "EUR", 9L, p8, attributes_p8v3);
        variantRepository.save(p8v3);

//        varianten 9

        Map<String, List<String>> attributes_p9v1 = new HashMap<>();
        attributes_p9v1.put("color", List.of("Yellow"));
        attributes_p9v1.put("material", List.of("Gold"));
        attributes_p9v1.put("size", List.of("S"));
        Variant p9v1 = new Variant("v1", 2880.0, "EUR", 3L, p9, attributes_p9v1);
        variantRepository.save(p9v1);

        Map<String, List<String>> attributes_p9v2 = new HashMap<>();
        attributes_p9v2.put("color", List.of("Brown"));
        attributes_p9v2.put("material", List.of("Silver"));
        attributes_p9v2.put("size", List.of("M"));
        Variant p9v2 = new Variant("v2", 2870.0, "EUR", 9L, p9, attributes_p9v2);
        variantRepository.save(p9v2);

        Map<String, List<String>> attributes_p9v3 = new HashMap<>();
        attributes_p9v3.put("color", List.of("Orange"));
        attributes_p9v3.put("material", List.of("Copper"));
        attributes_p9v3.put("size", List.of("L"));
        Variant p9v3 = new Variant("v3", 2860.0, "EUR", 11L, p9, attributes_p9v3);
        variantRepository.save(p9v3);
    }

    private void seedProductsFromJson() throws IOException {

        ObjectMapper mapper = new ObjectMapper();
        InputStream inputStream = new ClassPathResource("data/all_products_variants_extended.json").getInputStream();
        JsonNode root = mapper.readTree(inputStream);
        JsonNode products = root.get("products");

//        ProductCategory defaultCategory = productCategoryRepository.findByCategoryName("Diversen")
//                .orElseGet(() -> productCategoryRepository.save(new ProductCategory("Diversen")));

        for (JsonNode productNode : products) {
            String name = productNode.path("name").asText();
            String manufacturer_code = UUID.randomUUID().toString().substring(0, 8).toUpperCase(); // fallback code
            Double price = 1.0;
            String description = productNode.path("description").asText(null);
            String brand = "Luxuryproducts Holding";
            String warranty = "2 jaar";
            Integer amount = 0;
            boolean isGiftcard = false;

            Product product = new Product(
                    name,
                    manufacturer_code,
                    price,
                    description,
                    brand,
                    warranty,
                    amount,
                    isGiftcard
            );
            productRepository.save(product);

            JsonNode images = productNode.path("image_urls");
            if (images.isArray() && images.size() > 0) {
                String imageUrl = images.get(0).asText();
                imageUrlRepository.save(new ImageUrl(imageUrl, product));
            }

            JsonNode variants = productNode.path("variants");
            for (JsonNode variantNode : variants) {
                String sku = variantNode.path("sku").asText("VAR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
                Double variantPrice = variantNode.path("price").asDouble(0.0);
                String currency = variantNode.path("currency").asText("EUR");
                Long stock = variantNode.path("stock").asLong(0);

                Map<String, List<String>> attributes = new LinkedHashMap<>();
                List<String> prioritizedKeys = List.of(
                        "color", "size", "material", "strap_color", "bezel_color", "type", "length", "scale"
                );

                // First, collect real values
                int count = 0;
                for (String key : prioritizedKeys) {
                    if (variantNode.has(key) && !variantNode.get(key).isNull()) {
                        attributes.put(key, List.of(variantNode.get(key).asText()));
                        count++;
                        if (count == 3) break;
                    }
                }

                // Fill up with placeholders if less than 3
                int placeholderIndex = 1;
                while (attributes.size() < 3) {
//                    String placeholderKey = "placeholder-" + placeholderIndex;
//                    attributes.put(placeholderKey, List.of("placeholder-value-" + placeholderIndex));
                    String placeholderKey = "none-" + placeholderIndex;
                    attributes.put(placeholderKey, List.of("none-" + placeholderIndex));
                    placeholderIndex++;
                }

                Variant variant = new Variant(
                        sku,
                        variantPrice,
                        currency,
                        stock,
                        product,
                        attributes
                );
                variantRepository.save(variant);
            }
        }
    }



}
