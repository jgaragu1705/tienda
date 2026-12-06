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

        AppUser admin = createUser(
                "admin", "admin@tienda.com", "Admin123!", adminRole);

        AppUser gestor = createUser(
                "gestor", "gestor@tienda.com", "Gestor123!", gestorRole);

        AppUser cliente = createUser(
                "cliente", "cliente@tienda.com", "Cliente123!", clienteRole);

        // CATEGORÍAS

        Category tecnologia = new Category();
        tecnologia.setName("Tecnología");
        tecnologia.setDescription("Productos electrónicos y tecnológicos");
        tecnologia = categoryService.save(tecnologia);

        Category hogar = new Category();
        hogar.setName("Hogar");
        hogar.setDescription("Artículos para el hogar");
        hogar = categoryService.save(hogar);

        Category ropa = new Category();
        ropa.setName("Ropa");
        ropa.setDescription("Prendas de vestir y complementos");
        ropa = categoryService.save(ropa);

        Category deporte = new Category();
        deporte.setName("Deporte");
        deporte.setDescription("Material y accesorios deportivos");
        deporte = categoryService.save(deporte);

        // MARCAS

        Brand samsung = new Brand();
        samsung.setName("Samsung");
        samsung.setCountry("Corea del Sur");
        samsung = brandService.save(samsung);

        Brand apple = new Brand();
        apple.setName("Apple");
        apple.setCountry("Estados Unidos");
        apple = brandService.save(apple);

        Brand nike = new Brand();
        nike.setName("Nike");
        nike.setCountry("Estados Unidos");
        nike = brandService.save(nike);

        Brand philips = new Brand();
        philips.setName("Philips");
        philips.setCountry("Países Bajos");
        philips = brandService.save(philips);

        // ETIQUETAS

        Tag oferta = new Tag();
        oferta.setName("Oferta");
        oferta = tagService.save(oferta);

        Tag nuevo = new Tag();
        nuevo.setName("Nuevo");
        nuevo = tagService.save(nuevo);

        Tag destacado = new Tag();
        destacado.setName("Destacado");
        destacado = tagService.save(destacado);

        Tag recomendado = new Tag();
        recomendado.setName("Recomendado");
        recomendado = tagService.save(recomendado);

        Tag bestseller = new Tag();
        bestseller.setName("Más vendido");
        bestseller = tagService.save(bestseller);

        Tag temporada = new Tag();
        temporada.setName("Temporada");
        temporada = tagService.save(temporada);

        // PRODUCTOS

        Product movil = createProduct(
                "Samsung Galaxy S25", "Smartphone Samsung de última generación",
                "899.99", 30, tecnologia, samsung, Set.of(nuevo, destacado));

        Product tablet = createProduct(
                "Samsung Galaxy Tab S10", "Tablet para trabajo y entretenimiento",
                "699.99", 30, tecnologia, samsung, Set.of(oferta, recomendado));

        Product auriculares = createProduct(
                "Samsung Galaxy Buds", "Auriculares inalámbricos",
                "149.99", 30, tecnologia, samsung, Set.of(bestseller, oferta));

        Product iphone = createProduct(
                "iPhone 17", "Smartphone Apple",
                "1099.99", 30, tecnologia, apple, Set.of(nuevo, destacado));

        Product reloj = createProduct(
                "Apple Watch Series", "Reloj inteligente",
                "449.99", 30, tecnologia, apple, Set.of(recomendado, nuevo));

        Product portatil = createProduct(
                "MacBook Air", "Ordenador portátil ligero",
                "1299.99", 30, tecnologia, apple, Set.of(destacado, bestseller));

        Product batidora = createProduct(
                "Batidora Philips", "Batidora de vaso para cocina",
                "59.99", 30, hogar, philips, Set.of(oferta, temporada));

        Product cafetera = createProduct(
                "Cafetera Philips", "Cafetera automática para el hogar",
                "129.99", 30, hogar, philips, Set.of(recomendado, bestseller));

        Product lampara = createProduct(
                "Lámpara LED Philips", "Lámpara LED de bajo consumo",
                "34.99", 30, hogar, philips, Set.of(nuevo, oferta));

        Product camiseta = createProduct(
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
        user.setRoles(Set.of(role));

        return appUserRepository.save(user);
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
