package cl.gamerzone.backend.config;

import cl.gamerzone.backend.model.Producto;
import cl.gamerzone.backend.model.RolUsuario;
import cl.gamerzone.backend.model.Usuario;
import cl.gamerzone.backend.repository.ProductoRepository;
import cl.gamerzone.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String customerPassword;
    private final String adminPassword;

    public DataInitializer(
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.customer-password:}") String customerPassword,
            @Value("${app.seed.admin-password:}") String adminPassword
    ) {
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.customerPassword = customerPassword;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        seedUsuarios();
        seedProductos();
    }

    private void seedUsuarios() {
        if (!customerPassword.isBlank() && !usuarioRepository.existsByEmailIgnoreCase("carlos.mendoza@gmail.com")) {
            Usuario cliente = new Usuario();
            cliente.setRut("18.765.432-1");
            cliente.setNombre("Carlos Mendoza");
            cliente.setEmail("carlos.mendoza@gmail.com");
            cliente.setPassword(passwordEncoder.encode(customerPassword));
            cliente.setDireccion("Av. Providencia 1234");
            cliente.setComuna("Providencia");
            cliente.setProvincia("Santiago");
            cliente.setRegion("Región Metropolitana de Santiago");
            cliente.setBloqueado(false);
            cliente.setRol(RolUsuario.USUARIO);
            cliente.setEsAdminPrincipal(false);
            usuarioRepository.save(cliente);
        }

        if (!adminPassword.isBlank() && !usuarioRepository.existsByEmailIgnoreCase("admin@gamerzone.cl")) {
            Usuario admin = new Usuario();
            admin.setRut("11.111.111-1");
            admin.setNombre("Administrador Principal");
            admin.setEmail("admin@gamerzone.cl");
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setDireccion("Av. Providencia 1234");
            admin.setComuna("Santiago");
            admin.setProvincia("Santiago");
            admin.setRegion("Región Metropolitana de Santiago");
            admin.setBloqueado(false);
            admin.setRol(RolUsuario.ADMIN);
            admin.setEsAdminPrincipal(true);
            usuarioRepository.save(admin);
        }
    }

    private void seedProductos() {
        if (productoRepository.count() > 0) {
            return;
        }

        List<Producto> iniciales = List.of(
                crearProd("GZ-0001", "NBA 2K27", "Deportes y Carreras", "PC / PS5 / Xbox Series X", 54990, 18,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/4356430/9152438fde7de9f4c20b4fd9072ba69f844dacab/header.jpg",
                        "Siente la máxima emoción del baloncesto profesional con físicas ProPLAY de nueva generación, modos Mi CARRERA inmersivos y las máximas estrellas de la NBA compitiendo en la cima."),
                crearProd("GZ-0002", "Borderlands 3", "Shooters (FPS)", "PC / PS5 / Xbox", 25990, 14,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/397540/header.jpg",
                        "El rey de los looter-shooters regresa con billones de armas y una aventura caótica a través de múltiples planetas. Detén a los fanáticos Calypso Twins en solitario o en cooperativo."),
                crearProd("GZ-0003", "Cyberpunk 2077", "RPG y Mundo Abierto", "PC / PS5 / Xbox Series X", 29990, 16,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/header.jpg",
                        "Explora Night City, una megalópolis obsesionada con el poder, el glamur y las modificaciones corporales. Asume el papel de V y forja tu propia leyenda ciberpunk."),
                crearProd("GZ-0004", "Dragon Ball FighterZ", "Lucha", "PC / PS4 / Xbox One", 19990, 20,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/678950/header.jpg",
                        "Combates espectaculares en 2.5D con los guerreros Z más poderosos. Gráficos estilo anime idénticos a la serie, combos frenéticos y batallas por equipos de 3 contra 3."),
                crearProd("GZ-0005", "Elden Ring", "RPG y Mundo Abierto", "PC / Steam", 44990, 12,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/header.jpg",
                        "Un vasto RPG de acción en las Tierras Intermedias creado por Hidetaka Miyazaki y George R.R. Martin. Explora libremente a caballo, domina hechizos y derrota a semidioses."),
                crearProd("GZ-0006", "God of War Ragnarök", "Acción y Aventura", "PlayStation 5 / PC", 49990, 15,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2322010/header.jpg",
                        "Kratos y Atreus deben viajar a cada uno de los Nueve Reinos en busca de respuestas mientras las fuerzas asgardianas se preparan para la batalla profetizada del Ragnarök."),
                crearProd("GZ-0007", "Halo Infinite", "Shooters (FPS)", "Xbox Series X / PC", 34990, 11,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1240440/header.jpg",
                        "Ponte la armadura del Jefe Maestro en la campaña de Halo más ambiciosa hasta la fecha. Explora el anillo Halo Zeta y combate contra los Desterrados por la humanidad."),
                crearProd("GZ-0008", "Hollow Knight: Silksong", "Indie y Roguelike", "Nintendo Switch / PC / Xbox", 24990, 22,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1030300/header.jpg",
                        "Juega como Hornet, princesa protectora de Hallownest, y avénturate en un reino totalmente nuevo gobernado por la seda y la canción con un arsenal de acrobacias mortales."),
                crearProd("GZ-0009", "The Legend of Zelda: Tears of the Kingdom", "Acción y Aventura", "Nintendo Switch", 54990, 9,
                        "https://upload.wikimedia.org/wikipedia/en/f/fb/The_Legend_of_Zelda_Tears_of_the_Kingdom_cover.jpg",
                        "Una aventura épica a través de la tierra y los cielos de Hyrule. Aprovecha las nuevas habilidades de Link como Ultramano y Combinación para construir vehículos y armas únicas."),
                crearProd("GZ-0010", "Forza Horizon 6", "Deportes y Carreras", "Xbox Series X / PC", 59990, 17,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2483190/c53fe3362cc3267a5d34aca3e796b90963e0e23f/header_alt_assets_6.jpg",
                        "Lidera expediciones increíbles por paisajes vibrantes y en constante evolución con conducción ilimitada al volante de cientos de los mejores superdeportivos del mundo."),
                crearProd("GZ-0011", "Half-Life 3", "Shooters (FPS)", "PC / Steam", 59990, 4,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/546560/header.jpg",
                        "La esperada continuación de la saga de ciencia ficción de Valve. Acompaña a Gordon Freeman y Alyx Vance en la misión definitiva contra la Alianza en el Borealis."),
                crearProd("GZ-0012", "Project Zomboid", "Terror y Supervivencia", "PC / Steam", 14990, 25,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/108600/header.jpg",
                        "El simulador definitivo de supervivencia zombi. Construye tu refugio, cultiva, busca suministros y sobrevive el mayor tiempo posible en un apocalipsis implacable."),
                crearProd("GZ-0013", "Resident Evil Requiem", "Terror y Supervivencia", "PS5 / Xbox Series X / PC", 59990, 5,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/3764200/ce5437442768e38eb575f205ab9397d0264017b0/header.jpg",
                        "Una nueva entrega principal de survival horror de Capcom que regresa a los orígenes del terror atmosférico con Leon S. Kennedy y Grace Ashcroft enfrentando una nueva pesadilla biológica."),
                crearProd("GZ-0014", "Tekken 7", "Lucha", "PS4 / Xbox One / PC", 19990, 13,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/389730/header.jpg",
                        "Descubre el épico desenlace del conflicto del clan Mishima. Combates 1v1 cargados de tensión, Rage Arts devastadores y un plantel icónico de luchadores."),
                crearProd("GZ-0015", "The Binding of Isaac: Repentance", "Indie y Roguelike", "PC / Switch / PS5", 29990, 19,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1426300/header.jpg",
                        "La expansión definitiva del aclamado roguelike. Cientos de nuevos objetos, personajes jugables, jefes aterradores y rutas secretas en las profundidades del sótano.")
        );

        productoRepository.saveAll(iniciales);
    }

    private Producto crearProd(
            String codigo, String titulo, String categoria, String plataforma,
            int precio, int stock, String imagen, String descripcion
    ) {
        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setTitulo(titulo);
        p.setCategoria(categoria);
        p.setPlataforma(plataforma);
        p.setPrecio(precio);
        p.setStock(stock);
        p.setImagen(imagen);
        p.setDescripcion(descripcion);
        return p;
    }
}
