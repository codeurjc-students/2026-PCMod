package es.codeurjcstudents.pcmod.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import es.codeurjcstudents.pcmod.enums.ComponentType;
import es.codeurjcstudents.pcmod.enums.OrderStatus;
import es.codeurjcstudents.pcmod.model.Cart;
import es.codeurjcstudents.pcmod.model.CartItem;
import es.codeurjcstudents.pcmod.model.Component;
import es.codeurjcstudents.pcmod.model.User;
import es.codeurjcstudents.pcmod.model.Image;
import es.codeurjcstudents.pcmod.model.Order;
import es.codeurjcstudents.pcmod.model.OrderItem;
import es.codeurjcstudents.pcmod.model.Review;
import es.codeurjcstudents.pcmod.repository.ComponentsRepository;
import es.codeurjcstudents.pcmod.repository.OrdersRepository;
import es.codeurjcstudents.pcmod.repository.ReviewsRepository;
import es.codeurjcstudents.pcmod.repository.UsersRepository;
import es.codeurjcstudents.pcmod.repository.CartRepository;
import jakarta.annotation.PostConstruct;

/**
 * Service component that seeds initial sample data (components, users, reviews, orders, and carts)
 * when the database has not been initialized yet.
 */
@Service
public class DatabaseInitializer {

  /**
   * Pre-encoded password for the sample standard user account, loaded from {@code app.user-password}.
   */
  @Value("${app.user-password}")
  private String userPasswordEncoded;

  /**
   * Pre-encoded password for the sample administrator account, loaded from {@code app.admin-password}.
   */
  @Value("${app.admin-password}")
  private String adminPasswordEncoded;

  @Autowired
  private ComponentsRepository componentsRepository;

  @Autowired
  private UsersRepository userRepository;

  @Autowired
  private ReviewsRepository reviewsRepository;

  @Autowired
  private OrdersRepository orderRepository;

  @Autowired
  private CartRepository cartRepository;

  @Autowired
  private ImageService imageService;

  /**
   * Populates the database with sample components, users, reviews, finished orders, and a shopping cart
   * after bean initialization, skipping execution if any user already exists.
   *
   * @throws IOException if reading a sample image resource from the classpath or storing it fails.
   */
  @PostConstruct
  public void init() throws IOException {

    // Check if the database is already initialized
    if(userRepository.count() > 0) {
			return;
		}

    // Sample Components

    Component component1 = new Component("AMD Ryzen 7 7800X3D",
        "8 núcleos y 16 hilos ideales para gaming\r\n" + //
            "96 MB de caché L3 3D V-Cache, baja latencia\r\n" + //
            "Compatible con memorias DDR5, doble canal\r\n" + //
            "Frecuencia base 4.2 GHz y turbo hasta 5.0 GHz",
        ComponentType.CPU, "AMD", BigDecimal.valueOf(350.00), 5);
    setComponentImage(component1, "/sample_images/ryzen-7.webp");
    componentsRepository.save(component1);

    Component component2 = new Component("NVIDIA GeForce RTX 5060 WINDFORCE MAX OC",
        "Ray Tracing y DLSS 4 para gaming fluido\r\n" + //
            "8GB GDDR7 y arquitectura Blackwell\r\n" + //
            "WINDFORCE 2X: refrigeración eficiente y silenciosa\r\n" + //
            "DisplayPort 2.1 y HDMI 2.1b hasta 8K\r\n" + //
            "Tensor Cores 5ª gen y Reflex 2 para IA avanzada",
        ComponentType.GPU, "Gigabyte", BigDecimal.valueOf(359.85), 2);
    setComponentImage(component2, "/sample_images/rtx-5060.jpg");
    componentsRepository.save(component2);

    Component component3 = new Component("Kingston NV3",
        "Capacidad: 1 TB\r\n" + //
            "Factor de forma de disco SSD: M.2\r\n" + //
            "Interfaz: PCI Express 4.0\r\n" + //
            "NVMe: Si\r\n" + //
            "Tipo de memoria: 3D NAND",
        ComponentType.STORAGE, "Kingston", BigDecimal.valueOf(149.95), 15);
    setComponentImage(component3, "/sample_images/kingston-nv3.webp");
    componentsRepository.save(component3);

    Component component4 = new Component("Corsair Vengeance LPX 2X8GB",
        "Latencia CAS: 16\r\n" + //
            "Memoria interna: 16 GB\r\n" + //
            "Tipo de memoria interna: DDR4\r\n" + //
            "Velocidad de memoria del reloj: 3200 MHz",
        ComponentType.RAM, "Corsair", BigDecimal.valueOf(149.95), 0);
    setComponentImage(component4, "/sample_images/corsair-vengeance.webp");
    componentsRepository.save(component4);

    Component component5 = new Component("MAG A650BN",
        "Potencia total: 650 W\r\n" + //
            "Voltaje de entrada AC: 100 - 240 V\r\n" + //
            "Frecuencia de entrada AC: 50/60 Hz\r\n" + //
            "Corrección del factor de potencia tipo (PFC): Activo\r\n" + //
            "Potencia combinada (3,3 V): 110 W\r\n" + //
            "Potencia combinada (+5 V): 110 W\r\n" + //
            "Corriente máxima de salida (+3.3V): 20 A\r\n" + //
            "Corriente máxima de salida (+12V): 54 A\r\n" + //
            "Corriente máxima de salida (+5Vsb): 20 A\r\n" + //
            "Funciones de protección de poder: Sobreintensidad, Sobretensión, Sobrevoltaje, Cortocircuito",
        ComponentType.PSU, "MSI", BigDecimal.valueOf(55.90), 20);
    setComponentImage(component5, "/sample_images/mag-a650bn.webp");
    componentsRepository.save(component5);

    Component component6 = new Component("Asus TUF GAMING B550M-PLUS WIFI II",
        "Fabricante de procesador: AMD\r\n" + //
            "Socket de procesador: Zócalo AM4\r\n" + //
            "Procesador compatible: AMD Ryzen 3, AMD Ryzen 5, AMD Ryzen 7, 3rd Generation AMD Ryzen 9, AMD Ryzen 9 5th Gen\r\n"
            + //
            "Sockets de procesador soportados: Zócalo AM4\r\n" + //
            "Tipos de memoria compatibles: DDR4-SDRAM\r\n" + //
            "Número de ranuras de memoria: 4\r\n" + //
            "Tipo de ranuras de memoria: DIMM\r\n" + //
            "Canales de memoria: Dual-channel",
        ComponentType.MOTHERBOARD, "Asus", BigDecimal.valueOf(118.90), 15);
    setComponentImage(component6, "/sample_images/asus-tuf-b550m.webp");
    componentsRepository.save(component6);

    Component component7 = new Component("Lian Li Vector V100",
        "Formato: ATX (Midi Tower), compatibilidad total con EATX, Micro ATX y Mini-ITX\r\n" + //
            "Materiales: Acero, Vidrio templado, Plástico. Acabado negro profesional y paneles transparentes\r\n" + //
            "Bahías de almacenamiento: 1 x 3.5\", 1 x 2.5\" (total 2 unidades soportadas)\r\n" + //
            "Expansión: 7 slots PCI\r\n" + //
            "Ventiladores incluidos: 3 laterales de 120 mm (ARGB), 1 trasero de 120 mm (ARGB)\r\n" + //
            "Refrigeración total: hasta 3 ventiladores laterales, 3 superiores (120/140 mm), 1 trasero (120/140 mm), soporte para radiadores de hasta 360 mm superior\r\n"
            + //
            "Iluminación: ARGB multi, completamente personalizable\r\n" + //
            "Conectividad frontal: 2 x USB 3.0, 1 x USB Type-C, combo audio/micrófono\r\n" + //
            "Peso aproximado: 14,38 kg (volumétrico)",
        ComponentType.CASE, "Lian Li", BigDecimal.valueOf(65.99), 5);
    setComponentImage(component7, "/sample_images/lian-li-v100.webp");
    componentsRepository.save(component7);

    Component component8 = new Component("Intel Core i5-12400F",
        "6 núcleos de alto rendimiento con 12 hilos\r\n" + //
            "Frecuencias de 2.5 a 4.4GHz para gaming avanzado\r\n" + //
            "Compatible con memorias DDR4 y DDR5 hasta 128GB\r\n" + //
            "Incluye refrigerador en caja y arquitectura Alder Lake\r\n" + //
            "PCIe 5.0 y 4.0 para GPUs/SSDs de nueva generación\r\n" + //
            "No incluye gráficos integrados, necesita gráfica dedicada",
        ComponentType.CPU, "Intel",
        BigDecimal.valueOf(153.97), 14);
    setComponentImage(component8, "/sample_images/i5-12400f.webp");
    componentsRepository.save(component8);

    Component component9 = new Component("AMD Radeon RX 9060 XT DUAL WHITE",
        "16GB GDDR6 para gaming y creación profesional\r\n" + //
            "PCIe 5.0 y diseño blanco compacto\r\n" + //
            "Refrigeración dual ASUS Axial-tech silenciosa\r\n" + //
            "Soporta hasta 3 monitores simultáneos\r\n" + //
            "Frecuencias OC hasta 3 250 MHz",
        ComponentType.GPU, "Asus", BigDecimal.valueOf(482.90), 5);
    setComponentImage(component9, "/sample_images/rx-9060.jpg");
    componentsRepository.save(component9);

    Component component10 = new Component("Seagate BarraCuda 3.5",
        "Capacidad de 2 TB para grandes volúmenes de datos\r\n" + //
            "Velocidad de 7200 rpm para acceso rápido\r\n" + //
            "Interfaz SATA III de 6 Gb/s\r\n" + //
            "Buffer de 256 MB optimiza el rendimiento\r\n" + //
            "Compatible con PC de sobremesa y estaciones de trabajo\r\n" + //
            "Alta fiabilidad y durabilidad para uso intensivo",
        ComponentType.STORAGE, "Seagate", BigDecimal.valueOf(121.99), 1);
    setComponentImage(component10, "/sample_images/seagate-barracuda.webp");
    componentsRepository.save(component10);

    Component component11 = new Component("Kingston FURY Beast",
        "Latencia CAS: 36\r\n" + //
            "Memoria interna: 16 GB\r\n" + //
            "Diseño de memoria (módulos x tamaño): 2 x 8 GB\r\n" + //
            "Tipo de memoria interna: DDR5\r\n" + //
            "Velocidad de memoria del reloj: 6000 MHz",
        ComponentType.RAM, "Kingston", BigDecimal.valueOf(269.00), 15);
    setComponentImage(component11, "/sample_images/kingston-fury.jpg");
    componentsRepository.save(component11);

    Component component12 = new Component("Corsair iCUE LINK 3500X RGB",
        "ENSAMBLAJES SIN LÍMITES. No hace falta ocupar mucho espacio para montar un PC con un diseño de primera. El 3500X tiene espacio para la mayoría de tarjetas gráficas y refrigeradores de CPU grandes, radiadores de 360 mm e incluso placas base EATX, sin ocupar todo el escritorio. Para un diseño realmente impecable, el 3500X es compatible con las placas base ASUS BTF y MSI PROJECT ZERO, manteniendo las conexiones y cables ocultos.\r\n" + //
        "INCLUYE VENTILADORES iCUE LINK RX RGB PERFORMANCE. Se incluye un iCUE LINK System Hub y tres ventiladores RX RGB, lo que hacen de este chasis una maravilla lista para montar dentro de un revolucionario ecosistema. iCUE LINK elimina el desorden de los cables y transforma su diseño en una elegante exposición.",
        ComponentType.CASE, "Corsair", BigDecimal.valueOf(118.99), 5);
    setComponentImage(component12, "/sample_images/corsair-icue-link.jpg");
    componentsRepository.save(component12);

    // Sample Users

    userRepository.save(new User("user", "example", "user_example", "c/example_address 1", "user@example.com",
        userPasswordEncoded, "REGISTERED_USER"));
    userRepository.save(new User("admin", "example", "admin_example", "c/example_address 5", "admin@example.com", 
        adminPasswordEncoded, "REGISTERED_USER", "ADMIN"));

    // Sample Reviews

    Review review1 = new Review("Buena gráfica, aunque con cosas a mejorar.",
    "La RTX 5060 me ha parecido una tarjeta gráfica bastante buena en relación calidad-precio.\nOfrece un rendimiento excelente en juegos a 1080p, permitiendo jugar con gráficos altos o ultra y disfrutar de una experiencia fluida.",
    4);
    review1.setUser(userRepository.findById(1L).orElseThrow());
    review1.setComponent(componentsRepository.findById(2L).orElseThrow());
    reviewsRepository.save(review1);

    Review review2 = new Review("Tarjeta gráfica bastante mejorable.",
    "La gráfica rinde bien en 1080p, pero con los juegos actuales sus 8 GB de VRAM se quedan cortos.\nPor el mismo precio hay mejores opciones en el mercado, aunque suponga perder tecnologías exclusivas de NVIDIA.", 
    3);
    review2.setUser(userRepository.findById(2L).orElseThrow());
    review2.setComponent(componentsRepository.findById(2L).orElseThrow());
    reviewsRepository.save(review2);

    Review review3 = new Review("SSD de calidad y buena relación calidad-precio.",
    "El Kingston NV3 de 1 TB me parece un SSD bastante interesante por su relación calidad-precio.\nOfrece velocidades de lectura y escritura rápidas gracias a su conexión NVMe PCIe 4.0, lo que permite reducir los tiempos de carga del sistema operativo, programas y videojuegos.", 
    5);
    review3.setUser(userRepository.findById(1L).orElseThrow());
    review3.setComponent(componentsRepository.findById(3L).orElseThrow());
    reviewsRepository.save(review3);

    Review review4 = new Review("Memoria RAM fiable.",
    "Las Corsair Vengeance LPX 2x8 GB me parecen una muy buena opción para montar o actualizar un PC.\nSus 16 GB de memoria RAM ofrecen un rendimiento más que suficiente para jugar a la mayoría de videojuegos y realizar tareas cotidianas sin problemas.", 
    4);
    review4.setUser(userRepository.findById(1L).orElseThrow());
    review4.setComponent(componentsRepository.findById(4L).orElseThrow()); 
    reviewsRepository.save(review4);

    // Sample Orders and Cart

    User customer = userRepository.findById(1L).orElseThrow();

    Order order1 = new Order(customer, OrderStatus.FINISHED, customer.getAddress(), LocalDateTime.now(ZoneId.of("Europe/Madrid")).minusDays(5));
    OrderItem orderItem1 = new OrderItem(order1, component10, 1, component10.getPrice());
    order1.addItem(orderItem1);
    order1.setTotalPrice(component10.getPrice().multiply(BigDecimal.valueOf(1)));
    orderRepository.save(order1);

    User admin = userRepository.findById(2L).orElseThrow();

    Order order2 = new Order(admin, OrderStatus.FINISHED, admin.getAddress(), LocalDateTime.now(ZoneId.of("Europe/Madrid")).minusDays(5));
    OrderItem orderItem2 = new OrderItem(order2, component10, 5, component10.getPrice());
    order2.addItem(orderItem2);
    order2.setTotalPrice(component10.getPrice().multiply(BigDecimal.valueOf(5)));
    orderRepository.save(order2);

    Cart cart = new Cart(customer);
    CartItem cartItem1 = new CartItem(cart, component10, 1);
    CartItem cartItem2 = new CartItem(cart, component11, 2);
    cart.addItem(cartItem1);
    cart.addItem(cartItem2);
    cartRepository.save(cart);
  }

  /**
   * Loads an image from a classpath resource, persists it via {@link ImageService}, and assigns it to the component.
   *
   * @param sampleComponent Component receiving the created image.
   * @param classpathResource Classpath path to the image file.
   * @throws IOException if opening or reading the classpath resource stream or creating the image fails.
   */
  public void setComponentImage(Component sampleComponent, String classpathResource) throws IOException {

    Resource image = new ClassPathResource(classpathResource);
    Image createdImage = imageService.createImage(image.getInputStream());
    sampleComponent.setImage(createdImage);
  }
}
