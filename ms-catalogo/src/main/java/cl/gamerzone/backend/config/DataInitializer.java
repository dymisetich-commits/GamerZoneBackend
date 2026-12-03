package cl.gamerzone.backend.config;

import cl.gamerzone.backend.model.Producto;
import cl.gamerzone.backend.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductoRepository productoRepository;

    public DataInitializer(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public void run(String... args) {
        seedProductos();
    }

    private void seedProductos() {
        List<Producto> iniciales = List.of(
                // === GZ-0001 a GZ-0020 (Base existente) ===
                crearProd("GZ-0001", "NBA 2K27", "Deportes y Carreras", "PC / PS5 / Xbox Series X", 54990, 18,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/4356430/9152438fde7de9f4c20b4fd9072ba69f844dacab/header.jpg",
                        "Siente la m\u00e1xima emoci\u00f3n del baloncesto profesional con f\u00edsicas ProPLAY de nueva generaci\u00f3n y modos Mi CARRERA inmersivos."),
                crearProd("GZ-0002", "Borderlands 3", "Shooters (FPS)", "PC / PS5 / Xbox", 25990, 14,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/397540/header.jpg",
                        "El rey de los looter-shooters regresa con billones de armas y una aventura ca\u00f3tica a trav\u00e9s de m\u00faltiples planetas."),
                crearProd("GZ-0003", "Cyberpunk 2077", "RPG y Mundo Abierto", "PC / PS5 / Xbox Series X", 29990, 16,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/header.jpg",
                        "Explora Night City, una megal\u00f3polis obsesionada con el poder, el glamur y las modificaciones corporales."),
                crearProd("GZ-0004", "Dragon Ball FighterZ", "Lucha", "PC / PS4 / Xbox One", 19990, 20,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/678950/header.jpg",
                        "Combates espectaculares en 2.5D con los guerreros Z m\u00e1s poderosos y batallas por equipos de 3 contra 3."),
                crearProd("GZ-0005", "Elden Ring", "RPG y Mundo Abierto", "PC / Steam", 44990, 12,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/header.jpg",
                        "Un vasto RPG de acci\u00f3n en las Tierras Intermedias creado por Hidetaka Miyazaki y George R.R. Martin."),
                crearProd("GZ-0006", "God of War Ragnar\u00f6k", "Acci\u00f3n y Aventura", "PlayStation 5 / PC", 49990, 15,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2322010/header.jpg",
                        "Kratos y Atreus deben viajar a cada uno de los Nueve Reinos en busca de respuestas antes del Ragnar\u00f6k."),
                crearProd("GZ-0007", "Halo Infinite", "Shooters (FPS)", "Xbox Series X / PC", 34990, 11,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1240440/header.jpg",
                        "Ponte la armadura del Jefe Maestro en la campa\u00f1a de Halo m\u00e1s ambiciosa en el anillo Halo Zeta."),
                crearProd("GZ-0008", "Hollow Knight: Silksong", "Indie y Roguelike", "Nintendo Switch / PC / Xbox", 24990, 22,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1030300/header.jpg",
                        "Juega como Hornet, princesa protectora de Hallownest, y av\u00e9nturate en un reino gobernado por la seda y la canci\u00f3n."),
                crearProd("GZ-0009", "The Legend of Zelda: Tears of the Kingdom", "Acci\u00f3n y Aventura", "Nintendo Switch", 54990, 9,
                        "https://upload.wikimedia.org/wikipedia/en/f/fb/The_Legend_of_Zelda_Tears_of_the_Kingdom_cover.jpg",
                        "Una aventura \u00e9pica a trav\u00e9s de la tierra y los cielos de Hyrule con las nuevas habilidades de Link."),
                crearProd("GZ-0010", "Forza Horizon 6", "Deportes y Carreras", "Xbox Series X / PC", 59990, 17,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2483190/c53fe3362cc3267a5d34aca3e796b90963e0e23f/header_alt_assets_6.jpg",
                        "Lidera expediciones incre\u00edbles por paisajes vibrantes al volante de cientos de los mejores superdeportivos."),
                crearProd("GZ-0011", "Half-Life 3", "Shooters (FPS)", "PC / Steam", 59990, 4,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/546560/header.jpg",
                        "La esperada continuaci\u00f3n de la saga de ciencia ficci\u00f3n de Valve con Gordon Freeman y Alyx Vance."),
                crearProd("GZ-0012", "Project Zomboid", "Terror y Supervivencia", "PC / Steam", 14990, 25,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/108600/header.jpg",
                        "El simulador definitivo de supervivencia zombi. Construye tu refugio, busca suministros y sobrevive."),
                crearProd("GZ-0013", "Resident Evil Requiem", "Terror y Supervivencia", "PS5 / Xbox Series X / PC", 59990, 5,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/3764200/ce5437442768e38eb575f205ab9397d0264017b0/header.jpg",
                        "Survival horror de Capcom que regresa a los or\u00edgenes del terror atmosf\u00e9rico con Leon S. Kennedy."),
                crearProd("GZ-0014", "Tekken 7", "Lucha", "PS4 / Xbox One / PC", 19990, 13,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/389730/header.jpg",
                        "Descubre el \u00e9pico desenlace del conflicto del clan Mishima con combates 1v1 cargados de tensi\u00f3n."),
                crearProd("GZ-0015", "The Binding of Isaac: Repentance", "Indie y Roguelike", "PC / Switch / PS5", 29990, 19,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1426300/header.jpg",
                        "La expansi\u00f3n definitiva del aclamado roguelike con cientos de nuevos objetos y rutas secretas."),
                crearProd("GZ-0016", "Red Dead Redemption 2", "Acci\u00f3n y Aventura", "PC / PS5 / Xbox", 39990, 15,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1174180/header.jpg",
                        "Vive la historia de Arthur Morgan y la banda de Van der Linde en el coraz\u00f3n de Estados Unidos en 1899."),
                crearProd("GZ-0017", "The Witcher 3: Wild Hunt", "RPG y Mundo Abierto", "PC / PS5 / Xbox / Switch", 24990, 20,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/292030/header.jpg",
                        "Eres Geralt de Rivia, cazador de monstruos a sueldo en un continente devastado por la guerra."),
                crearProd("GZ-0018", "DOOM Eternal", "Shooters (FPS)", "PC / PS5 / Xbox", 27990, 16,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/782330/header.jpg",
                        "Convi\u00e9rtete en el Slayer en una campa\u00f1a \u00e9pica para un jugador y arrasa demonios a toda velocidad."),
                crearProd("GZ-0019", "Street Fighter 6", "Lucha", "PC / PS5 / Xbox Series X", 44990, 14,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1364780/header.jpg",
                        "La nueva evoluci\u00f3n de la saga de lucha de Capcom con Fighting Ground, World Tour y Battle Hub."),
                crearProd("GZ-0020", "Hades", "Indie y Roguelike", "PC / Switch / PS5 / Xbox", 18990, 24,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1145360/header.jpg",
                        "Desaf\u00eda al dios de los muertos mientras te abres paso a machetazos para escapar del Inframundo."),

                // === GZ-0021 a GZ-0040 (20 Juegos Nuevos) ===
                crearProd("GZ-0021", "Ghost of Tsushima DIRECTOR'S CUT", "Acci\u00f3n y Aventura", "PC / PlayStation 5", 49990, 14,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2215430/header.jpg",
                        "Forja un nuevo camino y libra una guerra poco convencional por la libertad de Tsushima en el Jap\u00f3n feudal."),
                crearProd("GZ-0022", "Marvel's Spider-Man Remastered", "Acci\u00f3n y Aventura", "PC / PlayStation 5", 44990, 18,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1817070/header.jpg",
                        "Balanc\u00e9ate por la Nueva York de Marvel como un experimentado Peter Parker luchando contra el crimen."),
                crearProd("GZ-0023", "Sekiro: Shadows Die Twice", "Acci\u00f3n y Aventura", "PC / PS4 / Xbox One", 39990, 11,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/814380/header.jpg",
                        "Labra tu propio camino hacia la venganza en esta aventura de acci\u00f3n ambientada en el Jap\u00f3n del siglo XVI."),
                crearProd("GZ-0024", "Baldur's Gate 3", "RPG y Mundo Abierto", "PC / PS5 / Xbox Series X", 49990, 17,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1086940/header.jpg",
                        "Re\u00fane a tu grupo y vuelve a los Reinos Olvidados en una historia \u00e9pica basada en Dungeons & Dragons."),
                crearProd("GZ-0025", "Hogwarts Legacy", "RPG y Mundo Abierto", "PC / PS5 / Xbox / Switch", 44990, 19,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/990080/header.jpg",
                        "Vive tu propia aventura en el mundo m\u00e1gico de 1800, domina hechizos y descubre una verdad oculta."),
                crearProd("GZ-0026", "Monster Hunter: World", "RPG y Mundo Abierto", "PC / PS4 / Xbox One", 22990, 21,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/582010/header.jpg",
                        "Caza monstruos gigantescos en un ecosistema vivo y mejora tu equipo con los materiales recolectados."),
                crearProd("GZ-0027", "Titanfall 2", "Shooters (FPS)", "PC / PS4 / Xbox One", 16990, 23,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1237970/header.jpg",
                        "Pilota titanes colosales y domina el parkour a toda velocidad en una campa\u00f1a de ciencia ficci\u00f3n inolvidable."),
                crearProd("GZ-0028", "Metro Exodus", "Shooters (FPS)", "PC / PS5 / Xbox Series X", 21990, 15,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/412020/header.jpg",
                        "Huye de las ruinas del metro de Mosc\u00fa y emb\u00e1rcate en un viaje a trav\u00e9s de la Rusia postapocal\u00edptica."),
                crearProd("GZ-0029", "Mortal Kombat 11", "Lucha", "PC / PS5 / Xbox / Switch", 24990, 18,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/976310/header.jpg",
                        "Los combates m\u00e1s brutales regresan con personalizaci\u00f3n de luchadores y Fatal Blows cinematogr\u00e1ficos."),
                crearProd("GZ-0030", "Guilty Gear -Strive-", "Lucha", "PC / PS5 / Xbox Series X", 29990, 12,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1384160/header.jpg",
                        "Animaci\u00f3n h\u00edbrida 2D/3D de vanguardia, banda sonora rock explosiva y mec\u00e1nicas competitivas profundas."),
                crearProd("GZ-0031", "EA SPORTS FC 25", "Deportes y Carreras", "PC / PS5 / Xbox / Switch", 54990, 22,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2669320/header.jpg",
                        "Forma equipo con amigos en el modo Rush 5v5 y dirige tu club hacia la gloria con el sistema FC IQ."),
                crearProd("GZ-0032", "F1 24", "Deportes y Carreras", "PC / PS5 / Xbox Series X", 49990, 15,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2488620/header.jpg",
                        "S\u00e9 uno de los 20 pilotos oficiales de la parrilla con manejo din\u00e1mico y modo Carrera renovado."),
                crearProd("GZ-0033", "Rocket League", "Deportes y Carreras", "PC / PS5 / Xbox / Switch", 14990, 30,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/252950/header.jpg",
                        "F\u00fatbol arcade de alto octanaje con veh\u00edculos propulsados por cohetes y partidos multijugador fren\u00e9ticos."),
                crearProd("GZ-0034", "Resident Evil 4 Remake", "Terror y Supervivencia", "PC / PS5 / Xbox Series X", 39990, 16,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2050650/header.jpg",
                        "La reimaginaci\u00f3n moderna del cl\u00e1sico de 2005 con gr\u00e1ficos fotorrealistas y combate visceral."),
                crearProd("GZ-0035", "Silent Hill 2 Remake", "Terror y Supervivencia", "PC / PlayStation 5", 54990, 10,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2124490/header.jpg",
                        "Ad\u00e9ntrate en la niebla de Silent Hill junto a James Sunderland en este inquietante thriller psicol\u00f3gico."),
                crearProd("GZ-0036", "Dead by Daylight", "Terror y Supervivencia", "PC / PS5 / Xbox / Switch", 16990, 24,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/381210/header.jpg",
                        "Juego de terror multijugador asim\u00e9trico 4 contra 1 donde un asesino da caza a cuatro supervivientes."),
                crearProd("GZ-0037", "Subnautica", "Terror y Supervivencia", "PC / PS5 / Xbox / Switch", 21990, 19,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/264710/header.jpg",
                        "Desciende a las profundidades de un planeta oce\u00e1nico alien\u00edgena lleno de maravillas y criaturas abisales."),
                crearProd("GZ-0038", "Dead Cells", "Indie y Roguelike", "PC / Switch / PS5 / Xbox", 19990, 21,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/588650/header.jpg",
                        "Un roguelite de acci\u00f3n y plataformas estilo metroidvania con combate fren\u00e9tico y decenas de armas."),
                crearProd("GZ-0039", "Cuphead", "Indie y Roguelike", "PC / Switch / PS4 / Xbox", 15990, 26,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/268910/header.jpg",
                        "Un cl\u00e1sico juego de acci\u00f3n centrado en batallas contra jefes dibujado a mano estilo a\u00f1os 30."),
                crearProd("GZ-0040", "Celeste", "Indie y Roguelike", "PC / Switch / PS4 / Xbox", 14990, 28,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/504230/header.jpg",
                        "Ayuda a Madeline a sobrevivir a sus demonios internos en su viaje hasta la cima de la monta\u00f1a Celeste."),

                // === GZ-0041 a GZ-0060 (20 Juegos Nuevos incluyendo GTA VI) ===
                crearProd("GZ-0041", "Grand Theft Auto VI", "Acci\u00f3n y Aventura", "PS5 / Xbox Series X / PC", 69990, 25,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/271590/header.jpg",
                        "Regresa a Vice City y explora el estado de Leonida junto a Lucia y Jason en la entrega m\u00e1s ambiciosa y esperada de Rockstar Games."),
                crearProd("GZ-0042", "Assassin's Creed Valhalla", "Acci\u00f3n y Aventura", "PC / PS5 / Xbox Series X", 34990, 17,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2208920/header.jpg",
                        "Convi\u00e9rtete en Eivor, una leyenda vikinga en busca de gloria. Saquea a tus enemigos, haz crecer tu asentamiento y conquista Inglaterra."),
                crearProd("GZ-0043", "Star Wars Jedi: Survivor", "Acci\u00f3n y Aventura", "PC / PS5 / Xbox Series X", 44990, 14,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1774580/header.jpg",
                        "La historia de Cal Kestis contin\u00faa en esta aventura gal\u00e1ctica en tercera persona mientras lucha por proteger la orden Jedi."),
                crearProd("GZ-0044", "Persona 5 Royal", "RPG y Mundo Abierto", "PC / PS5 / Xbox / Switch", 39990, 16,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1687950/header.jpg",
                        "Ponte la m\u00e1scara de Joker, \u00fanete a los Ladrones Fantasma de Corazones y cambia el destino de Tokio en este aclamado JRPG."),
                crearProd("GZ-0045", "Final Fantasy VII Rebirth", "RPG y Mundo Abierto", "PS5 / PC", 59990, 13,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2909400/header.jpg",
                        "Cloud y sus compa\u00f1eros escapan de Midgar para emprender un viaje inolvidable por el planeta en busca de Sefirot."),
                crearProd("GZ-0046", "Starfield", "RPG y Mundo Abierto", "PC / Xbox Series X", 49990, 15,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1716740/header.jpg",
                        "Crea el personaje que quieras y explora m\u00e1s de mil planetas con total libertad en el RPG espacial de Bethesda."),
                crearProd("GZ-0047", "Counter-Strike 2", "Shooters (FPS)", "PC / Steam", 14990, 35,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/730/header.jpg",
                        "El shooter t\u00e1ctico competitivo por excelencia da el salto a Source 2 con mapas renovados, humo din\u00e1mico y precisi\u00f3n absoluta."),
                crearProd("GZ-0048", "Call of Duty: Black Ops 6", "Shooters (FPS)", "PC / PS5 / Xbox Series X", 59990, 20,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2933620/header.jpg",
                        "Espionaje de alto voltaje ambientado en los a\u00f1os 90 con campa\u00f1a cinematogr\u00e1fica, multijugador fren\u00e9tico y Zombis por rondas."),
                crearProd("GZ-0049", "HELLDIVERS 2", "Shooters (FPS)", "PC / PlayStation 5", 34990, 22,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/553850/header.jpg",
                        "Al\u00edstate en la fuerza de paz de Supertierra y lucha junto a tu escuadr\u00f3n contra hordas alien\u00edgenas por toda la galaxia."),
                crearProd("GZ-0050", "Tekken 8", "Lucha", "PC / PS5 / Xbox Series X", 54990, 16,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1778820/header.jpg",
                        "El choque entre Jin Kazama y Kazuya Mishima alcanza su punto m\u00e1ximo con el agresivo sistema Heat y gr\u00e1ficos de nueva generaci\u00f3n."),
                crearProd("GZ-0051", "Mortal Kombat 1", "Lucha", "PC / PS5 / Xbox / Switch", 44990, 15,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1971870/header.jpg",
                        "Descubre un nuevo universo de Mortal Kombat creado por el Dios del Fuego Liu Kang con luchadores Kameo y fatalities devastadores."),
                crearProd("GZ-0052", "DRAGON BALL: Sparking! ZERO", "Lucha", "PC / PS5 / Xbox Series X", 59990, 19,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1790600/header.jpg",
                        "Libera el poder de m\u00e1s de 180 guerreros en batallas 3D destructivas a velocidad supers\u00f3nica fieles al legado Budokai Tenkaichi."),
                crearProd("GZ-0053", "Assetto Corsa Competizione", "Deportes y Carreras", "PC / PS5 / Xbox Series X", 24990, 18,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/805550/header.jpg",
                        "El simulador oficial de GT World Challenge con f\u00edsica de neum\u00e1ticos ultrarrealista, clima din\u00e1mico y circuitos escaneados por l\u00e1ser."),
                crearProd("GZ-0054", "Need for Speed Unbound", "Deportes y Carreras", "PC / PS5 / Xbox Series X", 29990, 16,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1846380/header.jpg",
                        "Corre contra el reloj, burla a la polic\u00eda y conquista las calles de Lakeshore con un estilo visual urbano \u00fanico."),
                crearProd("GZ-0055", "WWE 2K24", "Deportes y Carreras", "PC / PS5 / Xbox Series X", 39990, 14,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2315690/header.jpg",
                        "Revive los momentos m\u00e1s ic\u00f3nicos de 40 a\u00f1os de WrestleMania con superestrellas legendarias y combates espectaculares."),
                crearProd("GZ-0056", "Sons Of The Forest", "Terror y Supervivencia", "PC / Steam", 22990, 21,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1326470/header.jpg",
                        "Enviado a buscar a un multimillonario desaparecido en una isla remota, deber\u00e1s fabricar armas, construir y sobrevivir a mutantes."),
                crearProd("GZ-0057", "Phasmophobia", "Terror y Supervivencia", "PC / PS5 / Xbox Series X", 15990, 27,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/739630/header.jpg",
                        "Terror psicol\u00f3gico cooperativo para 4 jugadores donde investigar\u00e1s actividad paranormal con equipo real de caza de fantasmas."),
                crearProd("GZ-0058", "Outlast 2", "Terror y Supervivencia", "PC / PS4 / Xbox / Switch", 14990, 20,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/414700/header.jpg",
                        "Armado solo con tu c\u00e1mara de visi\u00f3n nocturna, ad\u00e9ntrate en el desierto de Arizona para descubrir secretos oscuros."),
                crearProd("GZ-0059", "Stardew Valley", "Indie y Roguelike", "PC / Switch / PS4 / Xbox", 12990, 32,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/413150/header.jpg",
                        "Hereda la antigua parcela de tu abuelo en Pelican Town, cultiva la tierra, explora cuevas y construye una nueva vida."),
                crearProd("GZ-0060", "Cult of the Lamb", "Indie y Roguelike", "PC / Switch / PS5 / Xbox", 18990, 23,
                        "https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1313140/header.jpg",
                        "Funda tu propia secta en una tierra de falsos profetas, avent\u00farate en regiones misteriosas y re\u00fane seguidores leales.")
        );

        var existentes = productoRepository.findAll();
        var codigosExistentes = existentes.stream()
                .map(p -> p.getCodigo().trim().toUpperCase())
                .collect(Collectors.toSet());
        var titulosExistentes = existentes.stream()
                .map(p -> p.getTitulo().trim().toLowerCase())
                .collect(Collectors.toSet());

        for (Producto p : iniciales) {
            boolean existeCodigo = codigosExistentes.contains(p.getCodigo().trim().toUpperCase());
            boolean existeTitulo = titulosExistentes.contains(p.getTitulo().trim().toLowerCase());
            if (!existeCodigo && !existeTitulo) {
                productoRepository.save(p);
            }
        }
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