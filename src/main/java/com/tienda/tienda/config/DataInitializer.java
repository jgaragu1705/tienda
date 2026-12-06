package com.tienda.tienda.config;

import com.tienda.tienda.model.AppUser;
import com.tienda.tienda.model.Brand;
import com.tienda.tienda.model.Category;
import com.tienda.tienda.model.Order;
import com.tienda.tienda.model.OrderStatus;
import com.tienda.tienda.model.Product;
import com.tienda.tienda.model.Role;
import com.tienda.tienda.model.Tag;
import com.tienda.tienda.repository.AppUserRepository;
import com.tienda.tienda.repository.BrandRepository;
import com.tienda.tienda.repository.CategoryRepository;
import com.tienda.tienda.repository.OrderItemRepository;
import com.tienda.tienda.repository.OrderRepository;
import com.tienda.tienda.repository.ProductRepository;
import com.tienda.tienda.repository.RoleRepository;
import com.tienda.tienda.repository.TagRepository;
import com.tienda.tienda.service.BrandService;
import com.tienda.tienda.service.CategoryService;
import com.tienda.tienda.service.OrderService;
import com.tienda.tienda.service.ProductService;
import com.tienda.tienda.service.TagService;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final TagRepository tagRepository;
    private final ProductRepository productRepository;
    private final RoleRepository roleRepository;
    private final AppUserRepository appUserRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    private final CategoryService categoryService;
    private final BrandService brandService;
    private final TagService tagService;
    private final ProductService productService;
    private final OrderService orderService;

    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            CategoryRepository categoryRepository,
            BrandRepository brandRepository,
            TagRepository tagRepository,
            ProductRepository productRepository,
            RoleRepository roleRepository,
            AppUserRepository appUserRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CategoryService categoryService,
            BrandService brandService,
            TagService tagService,
            ProductService productService,
            OrderService orderService,
            PasswordEncoder passwordEncoder) {

        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.tagRepository = tagRepository;
        this.productRepository = productRepository;
        this.roleRepository = roleRepository;
        this.appUserRepository = appUserRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;

        this.categoryService = categoryService;
        this.brandService = brandService;
        this.tagService = tagService;
        this.productService = productService;
        this.orderService = orderService;

        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (databaseHasData()) {
            return;
        }

        // ROLES

        Role adminRole = new Role();
        adminRole.setName("ADMIN");

        Role gestorRole = new Role();
        gestorRole.setName("GESTOR");

        Role clienteRole = new Role();
        clienteRole.setName("CLIENTE");

        roleRepository.saveAll(List.of(adminRole, gestorRole, clienteRole));

        // USUARIOS

        createUser("admin", "admin@tienda.com", "Admin123!", adminRole);
        createUser("gestor", "gestor@tienda.com", "Gestor123!", gestorRole);
        createUser("cliente", "cliente@tienda.com", "Cliente123!", clienteRole);

        // CATEGORÍAS

        Category tecnologia = createCategory(
                "Tecnología", "Productos electrónicos y tecnológicos");

        Category hogar = createCategory(
                "Hogar", "Artículos para el hogar");

        Category ropa = createCategory(
                "Ropa", "Prendas de vestir y complementos");

        Category deporte = createCategory(
                "Deporte", "Material y accesorios deportivos");

        // MARCAS

        Brand samsung = createBrand("Samsung", "Corea del Sur");
        Brand apple = createBrand("Apple", "Estados Unidos");
        Brand nike = createBrand("Nike", "Estados Unidos");
        Brand philips = createBrand("Philips", "Países Bajos");

        // ETIQUETAS

        Tag oferta = createTag("Oferta");
        Tag nuevo = createTag("Nuevo");
        Tag destacado = createTag("Destacado");
        Tag recomendado = createTag("Recomendado");
        Tag bestseller = createTag("Más vendido");
        Tag temporada = createTag("Temporada");

        // PRODUCTOS

        Product movil = createProduct(
                "Samsung Galaxy S25", "Smartphone Samsung de última generación",
                "899.99", 30, tecnologia, samsung, Set.of(nuevo, destacado));

        createProduct(
                "Samsung Galaxy Tab S10", "Tablet para trabajo y entretenimiento",
                "699.99", 30, tecnologia, samsung, Set.of(oferta, recomendado));

        Product auriculares = createProduct(
                "Samsung Galaxy Buds", "Auriculares inalámbricos",
                "149.99", 30, tecnologia, samsung, Set.of(bestseller, oferta));

        createProduct(
                "iPhone 17", "Smartphone Apple",
                "1099.99", 30, tecnologia, apple, Set.of(nuevo, destacado));

        createProduct(
                "Apple Watch Series", "Reloj inteligente",
                "449.99", 30, tecnologia, apple, Set.of(recomendado, nuevo));

        createProduct(
                "MacBook Air", "Ordenador portátil ligero",
                "1299.99", 30, tecnologia, apple, Set.of(destacado, bestseller));

        createProduct(
                "Batidora Philips", "Batidora de vaso para cocina",
                "59.99", 30, hogar, philips, Set.of(oferta, temporada));

        createProduct(
                "Cafetera Philips", "Cafetera automática para el hogar",
                "129.99", 30, hogar, philips, Set.of(recomendado, bestseller));

        createProduct(
                "Lámpara LED Philips", "Lámpara LED de bajo consumo",
                "34.99", 30, hogar, philips, Set.of(nuevo, oferta));

        createProduct(
                "Camiseta Nike Sportswear", "Camiseta deportiva de algodón",
                "29.99", 30, ropa, nike, Set.of(temporada, oferta));

        Product zapatillas = createProduct(
                "Nike Air Max", "Zapatillas deportivas",
                "119.99", 30, deporte, nike, Set.of(destacado, bestseller));

        Product mochila = createProduct(
                "Mochila Nike", "Mochila deportiva para uso diario",
                "49.99", 30, deporte, nike, Set.of(recomendado, nuevo));

        // PEDIDOS

        Map<Long, Integer> productosPrimerPedido = Map.of(
                movil.getId(), 1,
                auriculares.getId(), 2
        );

        Map<Long, Integer> productosSegundoPedido = Map.of(
                zapatillas.getId(), 1,
                mochila.getId(), 1
        );

        orderService.createOrder(productosPrimerPedido, "cliente");

        Order segundoPedido = orderService.createOrder(
                productosSegundoPedido, "cliente");

        orderService.changeStatus(
                segundoPedido.getId(),
                OrderStatus.CONFIRMED,
                "gestor"
        );
    }

    private boolean databaseHasData() {
        return categoryRepository.count() > 0
                || brandRepository.count() > 0
                || tagRepository.count() > 0
                || productRepository.count() > 0
                || roleRepository.count() > 0
                || appUserRepository.count() > 0
                || orderRepository.count() > 0
                || orderItemRepository.count() > 0;
    }

    private AppUser createUser(
            String username,
            String email,
            String password,
            Role role) {

        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);
        user.setRoles(new HashSet<>(Set.of(role)));

        return appUserRepository.save(user);
    }

    private Category createCategory(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);

        return categoryService.save(category);
    }

    private Brand createBrand(String name, String country) {
        Brand brand = new Brand();
        brand.setName(name);
        brand.setCountry(country);

        return brandService.save(brand);
    }

    private Tag createTag(String name) {
        Tag tag = new Tag();
        tag.setName(name);

        return tagService.save(tag);
    }

    private Product createProduct(
            String name,
            String description,
            String price,
            int stock,
            Category category,
            Brand brand,
            Set<Tag> tags) {

        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStock(stock);
        product.setCategory(category);
        product.setBrand(brand);
        product.setTags(new HashSet<>(tags));

        return productService.save(product);
    }
}
