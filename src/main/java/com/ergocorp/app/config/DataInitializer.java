package com.ergocorp.app.config;

import com.ergocorp.app.model.ClienteCorporativo;
import com.ergocorp.app.model.CotizacionDetalle;
import com.ergocorp.app.model.Pieza;
import com.ergocorp.app.model.Rol;
import com.ergocorp.app.model.SolicitudCotizacion;
import com.ergocorp.app.model.Usuario;
import com.ergocorp.app.repository.ClienteCorporativoRepository;
import com.ergocorp.app.repository.PiezaRepository;
import com.ergocorp.app.repository.SolicitudCotizacionRepository;
import com.ergocorp.app.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PiezaRepository piezaRepository;
    private final ClienteCorporativoRepository clienteCorporativoRepository;
    private final SolicitudCotizacionRepository solicitudCotizacionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           PiezaRepository piezaRepository,
                           ClienteCorporativoRepository clienteCorporativoRepository,
                           SolicitudCotizacionRepository solicitudCotizacionRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.piezaRepository = piezaRepository;
        this.clienteCorporativoRepository = clienteCorporativoRepository;
        this.solicitudCotizacionRepository = solicitudCotizacionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            usuarioRepository.saveAll(List.of(
                    new Usuario("Administrador General", "admin@ergocorp.com",
                            passwordEncoder.encode("123456"), Rol.ADMIN),
                    new Usuario("Ejecutivo Comercial B2B", "ventas@ergocorp.com",
                            passwordEncoder.encode("123456"), Rol.VENTAS),
                    new Usuario("Jefe de Bodega", "almacen@ergocorp.com",
                            passwordEncoder.encode("123456"), Rol.ALMACENISTA),
                    new Usuario("Técnico de Ensamble", "ensamble@ergocorp.com",
                            passwordEncoder.encode("123456"), Rol.ENSAMBLADOR),
                    new Usuario("Auditor de Calidad", "auditor@ergocorp.com",
                            passwordEncoder.encode("123456"), Rol.AUDITOR)
            ));
        }

        if (piezaRepository.count() == 0) {
            piezaRepository.saveAll(List.of(
                    new Pieza("ERG-SILL-001", "Silla Ergonómica con Soporte Lumbar",
                            "Sillas", new BigDecimal("1250000.00"), 18),
                    new Pieza("ERG-PRES-002", "Silla Presidencial de Cuero",
                            "Sillas", new BigDecimal("3450000.00"), 7),
                    new Pieza("ERG-BRAZ-003", "Brazos 3D Regulables",
                            "Accesorios", new BigDecimal("320000.00"), 35),
                    new Pieza("ERG-ESCR-004", "Escritorio Ajustable Eléctrico",
                            "Escritorios", new BigDecimal("2100000.00"), 10),
                    new Pieza("ERG-JUNT-005", "Mesa de Juntas Modular (10 puestos)",
                            "Mesas", new BigDecimal("8900000.00"), 3),
                    new Pieza("ERG-RESP-006", "Respaldo de Malla Transpirable",
                            "Accesorios", new BigDecimal("450000.00"), 24),
                    new Pieza("ERG-ARCH-007", "Archivador Metálico 3 Gavetas",
                            "Almacenamiento", new BigDecimal("1180000.00"), 12),
                    new Pieza("ERG-TAND-008", "Tándem Operativo 4 Puestos",
                            "Estaciones", new BigDecimal("6750000.00"), 5),
                    new Pieza("ERG-CAJO-009", "Cajonera Móvil",
                            "Almacenamiento", new BigDecimal("540000.00"), 0),
                    new Pieza("ERG-SOPO-010", "Soporte Ergonómico para Portátil Dual",
                            "Accesorios", new BigDecimal("690000.00"), 16),
                    new Pieza("ERG-ESTA-011", "Estación de Trabajo Dual",
                            "Estaciones", new BigDecimal("3850000.00"), 6),
                    new Pieza("ERG-LIBR-012", "Librero Modular de 5 Niveles",
                            "Almacenamiento", new BigDecimal("1620000.00"), 9)
            ));
        }
        piezaRepository.inicializarVersiones();

        List<ClienteCorporativo> clientes = List.of(
                new ClienteCorporativo("Nexus Towers", "900123456-1", "María Gómez",
                        "gerencia@nexustowers.com", "+57 1 555 0101"),
                new ClienteCorporativo("GlobalBank", "900654321-2", "Andrés López",
                        "proveedores@globalbank.com", "+57 1 555 0202"),
                new ClienteCorporativo("TechCore", "900987654-3", "Laura Restrepo",
                        "compras@techcore.com.co", "+57 1 555 0303")
        );
        if (clienteCorporativoRepository.count() == 0) {
            clienteCorporativoRepository.saveAll(clientes);
        }

        if (solicitudCotizacionRepository.count() == 0) {
            SolicitudCotizacion cotizacionUno = new SolicitudCotizacion("COT-016", "Nexus Towers", "900123456-1",
                    "gerencia@nexustowers.com", "Escritorio Ajustable Eléctrico", 6,
                    new BigDecimal("12600000.00"), "Configurando", LocalDateTime.now().minusDays(8));
            SolicitudCotizacion cotizacionDos = new SolicitudCotizacion("COT-017", "GlobalBank", "900654321-2",
                    "proveedores@globalbank.com", "Silla Ergonómica con Soporte Lumbar", 12,
                    new BigDecimal("15000000.00"), "Pagada", LocalDateTime.now().minusDays(5));
            SolicitudCotizacion cotizacionTres = new SolicitudCotizacion("COT-018", "TechCore", "900987654-3",
                    "compras@techcore.com.co", "Estación de Trabajo Dual", 4,
                    new BigDecimal("15400000.00"), "Configurando", LocalDateTime.now().minusDays(2));

            agregarDetalle(cotizacionUno, "ERG-ESCR-004", 6, 2);
            agregarDetalle(cotizacionDos, "ERG-SILL-001", 12, 3);
            agregarDetalle(cotizacionTres, "ERG-ESTA-011", 4, 1);

            cotizacionUno.setClienteCorporativo(clienteCorporativoRepository.findByNit("900123456-1").orElse(null));
            cotizacionDos.setClienteCorporativo(clienteCorporativoRepository.findByNit("900654321-2").orElse(null));
            cotizacionTres.setClienteCorporativo(clienteCorporativoRepository.findByNit("900987654-3").orElse(null));
            solicitudCotizacionRepository.saveAll(List.of(cotizacionUno, cotizacionDos, cotizacionTres));
        }
    }

    private void agregarDetalle(SolicitudCotizacion solicitud, String codigoPieza, int cantidad, int cajas) {
        Pieza pieza = piezaRepository.findByCodigo(codigoPieza).orElse(null);
        if (pieza == null) {
            return;
        }
        solicitud.getDetalles().add(new CotizacionDetalle(solicitud, pieza, cantidad, cajas,
                pieza.getPrecio().multiply(BigDecimal.valueOf(cantidad))));
    }
}
