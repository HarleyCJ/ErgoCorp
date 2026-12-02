package com.ergocorp.app.controller;

import com.ergocorp.app.model.BitacoraOperacion;
import com.ergocorp.app.model.ChecklistEnsamble;
import com.ergocorp.app.model.ClienteCorporativo;
import com.ergocorp.app.model.CotizacionDetalle;
import com.ergocorp.app.model.Pieza;
import com.ergocorp.app.model.SolicitudCotizacion;
import com.ergocorp.app.model.Usuario;
import com.ergocorp.app.repository.BitacoraOperacionRepository;
import com.ergocorp.app.repository.ChecklistEnsambleRepository;
import com.ergocorp.app.repository.ClienteCorporativoRepository;
import com.ergocorp.app.repository.PiezaRepository;
import com.ergocorp.app.repository.SolicitudCotizacionRepository;
import com.ergocorp.app.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CotizacionController {

    private static final String ESTADO_PAGADO = "Pagada";
    private static final String ESTADO_RESERVADA = "Reservada";
    private static final String ESTADO_EN_REVISION = "Configurando";

    private final SolicitudCotizacionRepository solicitudCotizacionRepository;
    private final PiezaRepository piezaRepository;
    private final ClienteCorporativoRepository clienteCorporativoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ChecklistEnsambleRepository checklistEnsambleRepository;
    private final BitacoraOperacionRepository bitacoraOperacionRepository;
    private final RestTemplate restTemplate;

    public CotizacionController(SolicitudCotizacionRepository solicitudCotizacionRepository,
                                PiezaRepository piezaRepository,
                                ClienteCorporativoRepository clienteCorporativoRepository,
                                UsuarioRepository usuarioRepository,
                                ChecklistEnsambleRepository checklistEnsambleRepository,
                                BitacoraOperacionRepository bitacoraOperacionRepository,
                                RestTemplate restTemplate) {
        this.solicitudCotizacionRepository = solicitudCotizacionRepository;
        this.piezaRepository = piezaRepository;
        this.clienteCorporativoRepository = clienteCorporativoRepository;
        this.usuarioRepository = usuarioRepository;
        this.checklistEnsambleRepository = checklistEnsambleRepository;
        this.bitacoraOperacionRepository = bitacoraOperacionRepository;
        this.restTemplate = restTemplate;
    }

    @PostMapping("/clientes/guardar")
    @PreAuthorize("hasAnyRole('VENTAS', 'ADMIN')")
    public String guardarCliente(@RequestParam String nombreEmpresa,
                                 @RequestParam String nit,
                                 @RequestParam String contacto,
                                 @RequestParam String correo,
                                 @RequestParam String telefono,
                                 RedirectAttributes redirectAttributes) {
        String empresa = nombreEmpresa == null ? "" : nombreEmpresa.trim();
        String documento = nit == null ? "" : nit.trim();
        String nombreContacto = contacto == null ? "" : contacto.trim();
        String correoLimpio = correo == null ? "" : correo.trim().toLowerCase();
        String telefonoLimpio = telefono == null ? "" : telefono.trim();

        if (empresa.isBlank() || documento.isBlank() || nombreContacto.isBlank()
                || correoLimpio.isBlank() || telefonoLimpio.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Completa todos los datos del cliente corporativo.");
            return "redirect:/modulos/ventas";
        }
        if (clienteCorporativoRepository.findByNit(documento).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Ya existe un cliente con el NIT " + documento + ".");
            return "redirect:/modulos/ventas";
        }

        ClienteCorporativo cliente = new ClienteCorporativo(empresa, documento, nombreContacto, correoLimpio,
                telefonoLimpio);
        clienteCorporativoRepository.save(cliente);
        redirectAttributes.addFlashAttribute("ok", "Cliente " + empresa + " registrado correctamente.");
        return "redirect:/modulos/ventas";
    }

    @PostMapping("/cotizaciones/guardar")
    @PreAuthorize("hasAnyRole('VENTAS', 'ADMIN')")
    public String guardarCotizacion(@RequestParam(required = false) Long cotizacionId,
                                    @RequestParam Long clienteId,
                                    @RequestParam List<Long> piezaIds,
                                    @RequestParam List<Integer> cantidades,
                                    @RequestParam(required = false) List<Integer> cajas,
                                    RedirectAttributes redirectAttributes) {
        ClienteCorporativo cliente = clienteCorporativoRepository.findById(clienteId).orElse(null);
        if (cliente == null) {
            redirectAttributes.addFlashAttribute("error", "Selecciona un cliente corporativo válido.");
            return "redirect:/modulos/ventas";
        }
        if (piezaIds == null || cantidades == null || piezaIds.isEmpty() || piezaIds.size() != cantidades.size()) {
            redirectAttributes.addFlashAttribute("error", "Agrega al menos una pieza con su cantidad.");
            return "redirect:/modulos/ventas";
        }

        SolicitudCotizacion solicitud;
        if (cotizacionId != null) {
            solicitud = solicitudCotizacionRepository.findById(cotizacionId).orElse(null);
            if (solicitud == null) {
                redirectAttributes.addFlashAttribute("error", "La cotización que intentas editar no existe.");
                return "redirect:/modulos/ventas";
            }
            if (solicitud.isBloqueada()) {
                redirectAttributes.addFlashAttribute("error",
                        "La cotización " + solicitud.getCodigo() + " está bloqueada: el pago fue confirmado.");
                return "redirect:/modulos/ventas";
            }
        } else {
            solicitud = new SolicitudCotizacion();
            solicitud.setCodigo(generarCodigo());
            solicitud.setEstado(ESTADO_EN_REVISION);
            solicitud.setFecha(LocalDateTime.now());
        }

        solicitud.setClienteCorporativo(cliente);
        solicitud.setEmpresaCliente(cliente.getNombreEmpresa());
        solicitud.setNit(cliente.getNit());
        solicitud.setContactoEmail(cliente.getCorreo());

        List<CotizacionDetalle> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int unidades = 0;
        boolean alertaStock = false;
        String primeraPieza = null;

        for (int i = 0; i < piezaIds.size(); i++) {
            Pieza pieza = piezaRepository.findById(piezaIds.get(i)).orElse(null);
            Integer cantidad = cantidades.get(i);
            if (pieza == null || cantidad == null || cantidad <= 0) {
                redirectAttributes.addFlashAttribute("error", "Revisa las piezas y cantidades de la cotización.");
                return "redirect:/modulos/ventas";
            }
            int numeroCajas = cajas != null && i < cajas.size() && cajas.get(i) != null && cajas.get(i) > 0
                    ? cajas.get(i) : 1;
            BigDecimal subtotal = pieza.getPrecio().multiply(BigDecimal.valueOf(cantidad));
            CotizacionDetalle detalle = new CotizacionDetalle(solicitud, pieza, cantidad, numeroCajas, subtotal);
            detalles.add(detalle);
            total = total.add(subtotal);
            unidades += cantidad;
            if (pieza.getStock() == null || cantidad > pieza.getStock()) {
                alertaStock = true;
            }
            if (primeraPieza == null) {
                primeraPieza = pieza.getNombre();
            }
        }

        solicitud.getDetalles().clear();
        solicitud.getDetalles().addAll(detalles);
        solicitud.setPiezaNombre(primeraPieza);
        solicitud.setCantidad(unidades);
        solicitud.setTotalEstimado(total);
        solicitudCotizacionRepository.save(solicitud);

        redirectAttributes.addFlashAttribute("ok", alertaStock
                ? "Cotización " + solicitud.getCodigo() + " guardada con alerta: una pieza supera el stock disponible."
                : "Cotización " + solicitud.getCodigo() + " guardada correctamente.");
        return "redirect:/modulos/ventas";
    }

    @GetMapping("/cotizaciones/{id}/editar")
    @PreAuthorize("hasAnyRole('VENTAS', 'ADMIN')")
    public String editar(@PathVariable Long id, Model model, Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        SolicitudCotizacion solicitud = solicitudCotizacionRepository.findById(id).orElse(null);
        if (solicitud == null) {
            redirectAttributes.addFlashAttribute("error", "La cotización ya no existe.");
            return "redirect:/modulos/ventas";
        }
        if (solicitud.isBloqueada()) {
            redirectAttributes.addFlashAttribute("error",
                    "La cotización " + solicitud.getCodigo() + " está bloqueada: el pago fue confirmado.");
            return "redirect:/modulos/ventas";
        }
        prepararModelo(model, authentication);
        model.addAttribute("solicitud", solicitud);
        model.addAttribute("moduloTitulo", "Editar cotización " + solicitud.getCodigo());
        model.addAttribute("moduloDescripcion", "Ajusta cliente, piezas y cantidades antes de confirmar el pago.");
        return "cotizacion-editar";
    }

    @GetMapping("/cotizaciones/{id}/empaque")
    @PreAuthorize("hasAnyRole('ALMACENISTA', 'ADMIN')")
    public String empaque(@PathVariable Long id, Model model, Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        SolicitudCotizacion solicitud = solicitudCotizacionRepository.findById(id).orElse(null);
        if (solicitud == null) {
            redirectAttributes.addFlashAttribute("error", "La orden ya no existe.");
            return "redirect:/dashboard";
        }
        if (!solicitud.isPagada() && !solicitud.isReservada()) {
            redirectAttributes.addFlashAttribute("error", "La lista de empaque solo está disponible para pedidos pagados.");
            return "redirect:/dashboard";
        }

        List<CotizacionDetalle> detalles = new ArrayList<>(solicitud.getDetalles());
        if (detalles.isEmpty() && solicitud.getPiezaNombre() != null) {
            Pieza pieza = piezaRepository.findByNombre(solicitud.getPiezaNombre()).orElse(null);
            if (pieza != null) {
                detalles.add(new CotizacionDetalle(solicitud, pieza, solicitud.getCantidad(), 1,
                        solicitud.getTotalEstimado()));
            }
        }

        Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElse(null);
        model.addAttribute("usuario", usuario);
        model.addAttribute("rol", usuario == null ? null : usuario.getRol());
        model.addAttribute("solicitud", solicitud);
        model.addAttribute("detalles", detalles);
        model.addAttribute("totalCajas", detalles.stream()
                .mapToInt(detalle -> detalle.getCajas() == null ? 0 : detalle.getCajas()).sum());
        model.addAttribute("moduloTitulo", "Lista de empaque " + solicitud.getCodigo());
        model.addAttribute("moduloDescripcion", "Detalle del pedido separado por bodega.");
        return "lista-empaque";
    }

    @PostMapping("/cotizaciones/{id}/confirmar-pago")
    @PreAuthorize("hasAnyRole('VENTAS', 'ADMIN')")
    public String confirmarPago(@PathVariable Long id, Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        SolicitudCotizacion solicitud = solicitudCotizacionRepository.findById(id).orElse(null);
        if (solicitud == null) {
            registrarBitacora(authentication, "Confirmación de pago",
                    "Cotización inexistente " + id, false);
            redirectAttributes.addFlashAttribute("error", "La cotización ya no existe.");
            return "redirect:/modulos/ventas";
        }
        if (solicitud.isBloqueada()) {
            registrarBitacora(authentication, "Confirmación de pago",
                    "Intento rechazado sobre " + solicitud.getCodigo() + " en estado " + solicitud.getEstado(),
                    false);
            redirectAttributes.addFlashAttribute("error",
                    "La cotización " + solicitud.getCodigo() + " ya está bloqueada y no puede modificarse.");
            return "redirect:/modulos/ventas";
        }

        solicitud.setEstado(ESTADO_PAGADO);
        solicitudCotizacionRepository.save(solicitud);
        registrarBitacora(authentication, "Confirmación de pago",
                "Pago confirmado para " + solicitud.getCodigo(), true);
        redirectAttributes.addFlashAttribute("ok", "Pago confirmado para " + solicitud.getCodigo()
                + ". La cotización quedó bloqueada para edición.");
        return "redirect:/modulos/ventas";
    }

    @PostMapping("/cotizaciones/{id}/reservar")
    @PreAuthorize("hasAnyRole('ALMACENISTA', 'ADMIN')")
    @Transactional
    public String reservar(@PathVariable Long id, Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        SolicitudCotizacion solicitud = solicitudCotizacionRepository.findById(id).orElse(null);
        if (solicitud == null) {
            registrarBitacora(authentication, "Reserva de inventario", "Orden inexistente " + id, false);
            redirectAttributes.addFlashAttribute("error", "La orden ya no existe.");
            return "redirect:/dashboard";
        }
        if (!solicitud.isPagada()) {
            registrarBitacora(authentication, "Reserva de inventario",
                    "Intento rechazado sobre " + solicitud.getCodigo() + " en estado " + solicitud.getEstado(),
                    false);
            redirectAttributes.addFlashAttribute("error",
                    "No se puede reservar: el pedido debe tener el estado Pagada. Estado actual: "
                            + solicitud.getEstado() + ".");
            return "redirect:/dashboard";
        }

        List<Pieza> piezas = new ArrayList<>();
        List<Integer> cantidades = new ArrayList<>();
        if (solicitud.getDetalles().isEmpty()) {
            Pieza pieza = piezaRepository.findByNombre(solicitud.getPiezaNombre()).orElse(null);
            if (pieza == null) {
                registrarBitacora(authentication, "Reserva de inventario",
                        "Pieza inexistente en catálogo para " + solicitud.getCodigo(), false);
                redirectAttributes.addFlashAttribute("error", "La pieza de la orden no existe en el catálogo.");
                return "redirect:/dashboard";
            }
            piezas.add(pieza);
            cantidades.add(solicitud.getCantidad());
        } else {
            for (CotizacionDetalle detalle : solicitud.getDetalles()) {
                piezas.add(detalle.getPieza());
                cantidades.add(detalle.getCantidad());
            }
        }

        for (int i = 0; i < piezas.size(); i++) {
            Pieza pieza = piezas.get(i);
            Integer cantidad = cantidades.get(i);
            if (pieza == null || cantidad == null || cantidad <= 0) {
                registrarBitacora(authentication, "Reserva de inventario",
                        "Cantidades inválidas en " + solicitud.getCodigo(), false);
                redirectAttributes.addFlashAttribute("error", "El pedido tiene cantidades inválidas.");
                return "redirect:/dashboard";
            }
            if (pieza.getStock() == null || pieza.getStock() < cantidad) {
                registrarBitacora(authentication, "Reserva de inventario",
                        "Stock insuficiente de " + pieza.getCodigo() + " en " + solicitud.getCodigo(), false);
                redirectAttributes.addFlashAttribute("error",
                        "Stock insuficiente para " + pieza.getCodigo() + " en " + solicitud.getCodigo() + ".");
                return "redirect:/dashboard";
            }
        }

        for (int i = 0; i < piezas.size(); i++) {
            Pieza pieza = piezas.get(i);
            if (pieza.getVersion() == null) {
                pieza.setVersion(0L);
            }
            pieza.setStock(pieza.getStock() - cantidades.get(i));
            piezaRepository.saveAndFlush(pieza);
        }

        solicitud.setEstado(ESTADO_RESERVADA);
        solicitudCotizacionRepository.save(solicitud);
        crearChecklist(solicitud);
        registrarBitacora(authentication, "Reserva de inventario",
                "Stock reservado para " + solicitud.getCodigo(), true);
        redirectAttributes.addFlashAttribute("ok",
                "Stock reservado para " + solicitud.getCodigo() + ". Revisa la lista de empaque.");
        return "redirect:/dashboard";
    }

    private void crearChecklist(SolicitudCotizacion solicitud) {
        if (!checklistEnsambleRepository.findBySolicitudIdOrderByIdAsc(solicitud.getId()).isEmpty()) {
            return;
        }
        List<ChecklistEnsamble> items = new ArrayList<>();
        if (solicitud.getDetalles().isEmpty()) {
            Pieza pieza = piezaRepository.findByNombre(solicitud.getPiezaNombre()).orElse(null);
            if (pieza != null) {
                items.add(new ChecklistEnsamble(solicitud, null,
                        pieza.getCodigo() + " · " + pieza.getNombre() + " (" + solicitud.getCantidad()
                                + " und.)"));
            }
        } else {
            for (CotizacionDetalle detalle : solicitud.getDetalles()) {
                Pieza pieza = detalle.getPieza();
                items.add(new ChecklistEnsamble(solicitud, detalle,
                        (pieza == null ? "Pieza" : pieza.getCodigo() + " · " + pieza.getNombre())
                                + " (" + detalle.getCantidad() + " und.)"));
            }
        }
        if (!items.isEmpty()) {
            checklistEnsambleRepository.saveAll(items);
        }
    }

    private void registrarBitacora(Authentication authentication, String accion, String detalle,
                                   boolean exitoso) {
        Usuario usuario = authentication == null ? null
                : usuarioRepository.findByEmail(authentication.getName()).orElse(null);
        String email = usuario == null
                ? (authentication == null ? "sistema" : authentication.getName())
                : usuario.getEmail();
        String rol = usuario == null || usuario.getRol() == null ? "SISTEMA" : usuario.getRol().name();
        bitacoraOperacionRepository.save(new BitacoraOperacion(LocalDateTime.now(), email, rol, accion,
                detalle, exitoso ? "EXITOSO" : "RECHAZADO"));
    }

    private void prepararModelo(Model model, Authentication authentication) {
        BigDecimal trm = ApiRestController.valorTrm(restTemplate);
        List<Pieza> piezas = piezaRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElse(null);

        model.addAttribute("usuario", usuario);
        model.addAttribute("rol", usuario == null ? null : usuario.getRol());
        model.addAttribute("clientes", clienteCorporativoRepository.findAll(Sort.by(Sort.Direction.ASC, "nombreEmpresa")));
        model.addAttribute("piezas", piezas);
        model.addAttribute("trm", trm);
        model.addAttribute("trmEnTiempoReal", ApiRestController.consultarTrm(restTemplate).enTiempoReal());
        model.addAttribute("preciosUsd", preciosUsd(piezas, trm));
        model.addAttribute("modulo", "ventas");
    }

    private Map<Long, BigDecimal> preciosUsd(List<Pieza> piezas, BigDecimal trm) {
        Map<Long, BigDecimal> precios = new LinkedHashMap<>();
        for (Pieza pieza : piezas) {
            if (pieza.getPrecio() != null) {
                precios.put(pieza.getId(), pieza.getPrecio().divide(trm, 2, RoundingMode.HALF_UP));
            }
        }
        return precios;
    }

    private String generarCodigo() {
        long siguiente = solicitudCotizacionRepository.findTopByOrderByIdDesc()
                .map(SolicitudCotizacion::getCodigo)
                .map(codigo -> codigo.replaceAll("\\D", ""))
                .filter(digitos -> !digitos.isBlank())
                .map(Long::parseLong)
                .map(numero -> numero + 1)
                .orElse(16L);
        return String.format(Locale.ROOT, "COT-%03d", siguiente);
    }
}
