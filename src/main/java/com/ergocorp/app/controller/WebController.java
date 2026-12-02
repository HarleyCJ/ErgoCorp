package com.ergocorp.app.controller;

import com.ergocorp.app.model.AuditoriaCalidad;
import com.ergocorp.app.model.BitacoraOperacion;
import com.ergocorp.app.model.ChecklistEnsamble;
import com.ergocorp.app.model.CotizacionDetalle;
import com.ergocorp.app.model.Pieza;
import com.ergocorp.app.model.Rol;
import com.ergocorp.app.model.SolicitudCotizacion;
import com.ergocorp.app.model.Usuario;
import com.ergocorp.app.repository.AuditoriaCalidadRepository;
import com.ergocorp.app.repository.BitacoraOperacionRepository;
import com.ergocorp.app.repository.ChecklistEnsambleRepository;
import com.ergocorp.app.repository.ClienteCorporativoRepository;
import com.ergocorp.app.repository.PiezaRepository;
import com.ergocorp.app.repository.SolicitudCotizacionRepository;
import com.ergocorp.app.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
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
public class WebController {

    private static final List<String> ESTADOS_FLUJO = List.of(
            "Configurando", "Pagada", "Reservada", "Ensamblado", "En Corrección", "Entregada");

    private static final Map<String, String> TITULOS_MODULO = Map.of(
            "admin", "Administración y catálogo",
            "ventas", "Cotizaciones corporativas",
            "almacen", "Reserva de inventario",
            "ensamble", "Ensamblaje en sitio",
            "auditor", "Auditoría de calidad"
    );

    private static final Map<String, String> DESCRIPCIONES_MODULO = Map.of(
            "admin", "Gestión de usuarios, roles, piezas y composición de estaciones.",
            "ventas", "Armado de cotizaciones B2B y confirmación manual del pago.",
            "almacen", "Separación de cajas y descuento de stock de pedidos pagados.",
            "ensamble", "Checklist técnico por estación en el sitio del cliente.",
            "auditor", "Contraste con la cotización y autorización de la entrega final."
    );

    private final UsuarioRepository usuarioRepository;
    private final PiezaRepository piezaRepository;
    private final ClienteCorporativoRepository clienteCorporativoRepository;
    private final SolicitudCotizacionRepository solicitudCotizacionRepository;
    private final ChecklistEnsambleRepository checklistEnsambleRepository;
    private final AuditoriaCalidadRepository auditoriaCalidadRepository;
    private final BitacoraOperacionRepository bitacoraOperacionRepository;
    private final RestTemplate restTemplate;

    public WebController(UsuarioRepository usuarioRepository, PiezaRepository piezaRepository,
                         ClienteCorporativoRepository clienteCorporativoRepository,
                         SolicitudCotizacionRepository solicitudCotizacionRepository,
                         ChecklistEnsambleRepository checklistEnsambleRepository,
                         AuditoriaCalidadRepository auditoriaCalidadRepository,
                         BitacoraOperacionRepository bitacoraOperacionRepository,
                         RestTemplate restTemplate) {
        this.usuarioRepository = usuarioRepository;
        this.piezaRepository = piezaRepository;
        this.clienteCorporativoRepository = clienteCorporativoRepository;
        this.solicitudCotizacionRepository = solicitudCotizacionRepository;
        this.checklistEnsambleRepository = checklistEnsambleRepository;
        this.auditoriaCalidadRepository = auditoriaCalidadRepository;
        this.bitacoraOperacionRepository = bitacoraOperacionRepository;
        this.restTemplate = restTemplate;
    }

    @GetMapping("/")
    public String index(Model model, HttpServletRequest request) {
        request.getSession(true);
        List<Pieza> destacadas = piezaRepository.findAll(Sort.by(Sort.Direction.DESC, "stock"))
                .stream()
                .limit(4)
                .toList();
        model.addAttribute("destacadas", destacadas);
        model.addAttribute("piezas", destacadas);
        model.addAttribute("totalPiezas", piezaRepository.count());
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        return prepararDashboard(model, authentication, null, null, null, null);
    }

    @GetMapping("/modulos/{modulo}")
    public String modulo(@PathVariable String modulo,
                         @RequestParam(required = false) String usuarioFiltro,
                         @RequestParam(required = false) String fechaFiltro,
                         @RequestParam(required = false) String accionFiltro,
                         Model model, Authentication authentication) {
        if (!TITULOS_MODULO.containsKey(modulo)) {
            return "redirect:/dashboard";
        }
        return prepararDashboard(model, authentication, modulo, usuarioFiltro, fechaFiltro, accionFiltro);
    }

    @GetMapping("/admin/reportes")
    @PreAuthorize("hasRole('ADMIN')")
    public String reportes(Model model, Authentication authentication) {
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElse(null);
        if (usuario == null) {
            return "redirect:/login";
        }

        List<SolicitudCotizacion> solicitudes = solicitudCotizacionRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id"));
        List<Pieza> piezas = piezaRepository.findAll();

        Map<String, List<SolicitudCotizacion>> pedidosPorEstado = new LinkedHashMap<>();
        for (String estado : ESTADOS_FLUJO) {
            pedidosPorEstado.put(estado, new ArrayList<>());
        }
        for (SolicitudCotizacion solicitud : solicitudes) {
            String estado = estadoParaReporte(solicitud.getEstado());
            pedidosPorEstado.computeIfAbsent(estado, clave -> new ArrayList<>()).add(solicitud);
        }
        List<ResumenEstado> resumenEstados = ESTADOS_FLUJO.stream()
                .map(estado -> new ResumenEstado(estado,
                        pedidosPorEstado.getOrDefault(estado, List.of()), claseBadgeEstado(estado)))
                .toList();

        Map<String, Integer> inventarioReservado = new LinkedHashMap<>();
        int unidadesReservadas = 0;
        for (SolicitudCotizacion solicitud : solicitudes) {
            if (solicitud.isReservada() || solicitud.isEnsamblada() || solicitud.isEnCorreccion()) {
                for (CotizacionDetalle detalle : solicitud.getDetalles()) {
                    if (detalle.getPieza() == null || detalle.getCantidad() == null) {
                        continue;
                    }
                    inventarioReservado.merge(detalle.getPieza().getCodigo(), detalle.getCantidad(),
                            Integer::sum);
                    unidadesReservadas += detalle.getCantidad();
                }
            }
        }

        List<Pieza> piezasCriticas = piezas.stream()
                .sorted(Comparator.comparingInt(pieza -> pieza.getStock() == null ? 0 : pieza.getStock()))
                .limit(8)
                .toList();
        List<AuditoriaCalidad> auditorias = auditoriaCalidadRepository.findAllByOrderByFechaDesc();
        List<AuditoriaCalidad> auditoriasDiferencias = auditorias.stream()
                .filter(auditoria -> "Diferencia".equals(auditoria.getResultado())
                        || "Corrección".equals(auditoria.getDecision()))
                .toList();

        model.addAttribute("usuario", usuario);
        model.addAttribute("rol", usuario.getRol());
        model.addAttribute("moduloTitulo", "Reportes operativos");
        model.addAttribute("moduloDescripcion", "Corte en tiempo real del flujo de pedidos y la calidad.");
        model.addAttribute("resumenEstados", resumenEstados);
        model.addAttribute("totalPedidos", solicitudes.size());
        model.addAttribute("unidadesReservadas", unidadesReservadas);
        model.addAttribute("inventarioReservado", inventarioReservado);
        model.addAttribute("piezasCriticas", piezasCriticas);
        model.addAttribute("referenciasCriticas", piezaRepository.countByStockLessThan(10));
        model.addAttribute("auditorias", auditorias);
        model.addAttribute("auditoriasDiferencias", auditoriasDiferencias);
        return "reportes";
    }

    private String prepararDashboard(Model model, Authentication authentication, String modulo,
                                     String usuarioFiltro, String fechaFiltro, String accionFiltro) {
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElse(null);
        if (usuario == null) {
            return "redirect:/login";
        }

        List<Pieza> piezas = piezaRepository.findAll();
        List<Pieza> piezasCriticas = piezas.stream()
                .sorted(Comparator.comparingInt(pieza -> pieza.getStock() == null ? 0 : pieza.getStock()))
                .limit(5)
                .toList();
        List<SolicitudCotizacion> solicitudes = solicitudCotizacionRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id"));
        BigDecimal valorInventario = piezas.stream()
                .map(pieza -> pieza.getPrecio().multiply(BigDecimal.valueOf(pieza.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int unidadesTotales = piezas.stream().mapToInt(Pieza::getStock).sum();
        int cotizacionesPagadas = (int) solicitudes.stream().filter(SolicitudCotizacion::isPagada).count();
        int reservasActivas = (int) solicitudes.stream().filter(SolicitudCotizacion::isReservada).count();
        BigDecimal trm = ApiRestController.valorTrm(restTemplate);
        Rol rol = usuario.getRol();
        boolean vistaResumen = modulo == null || rol == Rol.ADMIN;
        boolean mostrarEspacioTrabajo = modulo != null
                || (rol != Rol.ENSAMBLADOR && rol != Rol.AUDITOR);

        List<AuditoriaCalidad> auditorias = auditoriaCalidadRepository.findAllByOrderByFechaDesc();
        Map<Long, String> motivoCorreccionPorPedido = new LinkedHashMap<>();
        for (AuditoriaCalidad auditoria : auditorias) {
            if ("Corrección".equals(auditoria.getDecision()) && auditoria.getSolicitud() != null) {
                motivoCorreccionPorPedido.putIfAbsent(auditoria.getSolicitud().getId(),
                        auditoria.getMotivoCorreccion());
            }
        }

        List<SolicitudCotizacion> pedidosEnsamble = solicitudes.stream()
                .filter(SolicitudCotizacion::isPendienteEnsamble)
                .toList();
        List<SolicitudCotizacion> pedidosAuditor = solicitudes.stream()
                .filter(SolicitudCotizacion::isEnsamblada)
                .toList();

        Map<Long, List<ChecklistEnsamble>> checklistPorPedido = new LinkedHashMap<>();
        Map<Long, ChecklistResumen> progresoChecklist = new LinkedHashMap<>();
        if ("ensamble".equals(modulo) || "auditor".equals(modulo)) {
            Set<Long> idsConChecklist = new LinkedHashSet<>();
            pedidosEnsamble.forEach(solicitud -> idsConChecklist.add(solicitud.getId()));
            pedidosAuditor.forEach(solicitud -> idsConChecklist.add(solicitud.getId()));
            for (SolicitudCotizacion solicitud : solicitudes) {
                if (!idsConChecklist.contains(solicitud.getId())) {
                    continue;
                }
                List<ChecklistEnsamble> items = asegurarChecklist(solicitud);
                checklistPorPedido.put(solicitud.getId(), items);
                long completados = items.stream().filter(ChecklistEnsamble::isCompletado).count();
                int total = items.size();
                int porcentaje = total == 0 ? 0 : (int) Math.round(completados * 100.0 / total);
                progresoChecklist.put(solicitud.getId(),
                        new ChecklistResumen((int) completados, total, total > 0 && completados == total,
                                porcentaje));
            }
        }

        List<BitacoraOperacion> bitacoraCompleta = bitacoraOperacionRepository.findAllByOrderByFechaHoraDesc();
        List<BitacoraOperacion> bitacora = filtrarBitacora(bitacoraCompleta, usuarioFiltro, fechaFiltro,
                accionFiltro);

        model.addAttribute("usuario", usuario);
        model.addAttribute("rol", rol);
        model.addAttribute("vistaResumen", vistaResumen);
        model.addAttribute("mostrarEspacioTrabajo", mostrarEspacioTrabajo);
        model.addAttribute("metricas", construirMetricas(rol, piezas.size(),
                valorInventario, unidadesTotales, cotizacionesPagadas, reservasActivas, solicitudes));
        model.addAttribute("piezas", piezas);
        model.addAttribute("piezasCriticas", piezasCriticas);
        model.addAttribute("solicitudes", solicitudes);
        model.addAttribute("clientes", clienteCorporativoRepository.findAll(
                Sort.by(Sort.Direction.ASC, "nombreEmpresa")));
        model.addAttribute("trm", trm);
        model.addAttribute("trmEnTiempoReal", ApiRestController.consultarTrm(restTemplate).enTiempoReal());
        model.addAttribute("preciosUsd", preciosEnUsd(piezas, trm));
        model.addAttribute("totalesUsd", totalesEnUsd(solicitudes, trm));
        model.addAttribute("modulo", modulo);
        model.addAttribute("moduloTitulo", modulo == null ? "Panel general" : TITULOS_MODULO.get(modulo));
        model.addAttribute("moduloDescripcion", modulo == null
                ? "Resumen operativo según las responsabilidades de tu rol."
                : DESCRIPCIONES_MODULO.get(modulo));
        model.addAttribute("pedidosEnsamble", pedidosEnsamble);
        model.addAttribute("pedidosAuditor", pedidosAuditor);
        model.addAttribute("checklistPorPedido", checklistPorPedido);
        model.addAttribute("progresoChecklist", progresoChecklist);
        model.addAttribute("motivoCorreccionPorPedido", motivoCorreccionPorPedido);
        model.addAttribute("auditorias", auditorias);
        model.addAttribute("bitacora", bitacora);
        model.addAttribute("bitacoraTotal", bitacoraCompleta.size());
        model.addAttribute("filtroUsuario", usuarioFiltro == null ? "" : usuarioFiltro);
        model.addAttribute("filtroFecha", fechaFiltro == null ? "" : fechaFiltro);
        model.addAttribute("filtroAccion", accionFiltro == null ? "" : accionFiltro);
        return "dashboard";
    }

    @PostMapping("/ensamble/{solicitudId}/checklist/{itemId}")
    @PreAuthorize("hasRole('ENSAMBLADOR')")
    @Transactional
    public String actualizarChecklist(@PathVariable Long solicitudId, @PathVariable Long itemId,
                                      @RequestParam(required = false) String completado,
                                      @RequestParam(required = false) String observacionNovedad,
                                      Authentication authentication,
                                      RedirectAttributes redirectAttributes) {
        SolicitudCotizacion solicitud = solicitudCotizacionRepository.findById(solicitudId).orElse(null);
        if (solicitud == null) {
            registrarBitacora(authentication, "Checklist de ensamble", "Pedido inexistente " + solicitudId,
                    false);
            redirectAttributes.addFlashAttribute("error", "El pedido ya no existe.");
            return "redirect:/modulos/ensamble";
        }
        if (!solicitud.isPendienteEnsamble()) {
            registrarBitacora(authentication, "Checklist de ensamble",
                    "Intento rechazado sobre " + solicitud.getCodigo() + " en estado " + solicitud.getEstado(),
                    false);
            redirectAttributes.addFlashAttribute("error",
                    "Solo se puede editar el checklist de pedidos Reservados o En Corrección.");
            return "redirect:/modulos/ensamble";
        }

        ChecklistEnsamble item = checklistEnsambleRepository.findByIdAndSolicitudId(itemId, solicitudId)
                .orElse(null);
        if (item == null) {
            registrarBitacora(authentication, "Checklist de ensamble",
                    "Ítem " + itemId + " no pertenece al pedido " + solicitud.getCodigo(), false);
            redirectAttributes.addFlashAttribute("error", "El ítem del checklist no pertenece a este pedido.");
            return "redirect:/modulos/ensamble";
        }

        item.setCompletado("true".equalsIgnoreCase(completado) || "on".equalsIgnoreCase(completado)
                || "1".equals(completado));
        item.setObservacionNovedad(limpiar(observacionNovedad));
        item.setUsuarioEnsamblador(authentication.getName());
        item.setFechaActualizacion(LocalDateTime.now());
        checklistEnsambleRepository.save(item);
        registrarBitacora(authentication, "Checklist de ensamble",
                "Ítem actualizado en " + solicitud.getCodigo() + ": " + item.getDescripcion(), true);
        redirectAttributes.addFlashAttribute("ok", "Checklist actualizado para " + solicitud.getCodigo() + ".");
        return "redirect:/modulos/ensamble";
    }

    @PostMapping("/ensamble/{solicitudId}/completar")
    @PreAuthorize("hasRole('ENSAMBLADOR')")
    @Transactional
    public String marcarEnsamblado(@PathVariable Long solicitudId, Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        SolicitudCotizacion solicitud = solicitudCotizacionRepository.findById(solicitudId).orElse(null);
        if (solicitud == null) {
            registrarBitacora(authentication, "Ensamblaje completado", "Pedido inexistente " + solicitudId,
                    false);
            redirectAttributes.addFlashAttribute("error", "El pedido ya no existe.");
            return "redirect:/modulos/ensamble";
        }
        if (!solicitud.isPendienteEnsamble()) {
            registrarBitacora(authentication, "Ensamblaje completado",
                    "Intento rechazado sobre " + solicitud.getCodigo() + " en estado " + solicitud.getEstado(),
                    false);
            redirectAttributes.addFlashAttribute("error",
                    "Solo se pueden ensamblar pedidos Reservados o En Corrección.");
            return "redirect:/modulos/ensamble";
        }

        List<ChecklistEnsamble> items = asegurarChecklist(solicitud);
        long pendientes = items.stream().filter(item -> !item.isCompletado()).count();
        if (items.isEmpty() || pendientes > 0) {
            registrarBitacora(authentication, "Ensamblaje completado",
                    "Intento rechazado en " + solicitud.getCodigo() + ": checklist incompleto ("
                            + pendientes + " pendientes)", false);
            redirectAttributes.addFlashAttribute("error",
                    "No se puede marcar como Ensamblado: completa todos los ítems del checklist.");
            return "redirect:/modulos/ensamble";
        }

        solicitud.setEstado("Ensamblado");
        solicitudCotizacionRepository.save(solicitud);
        registrarBitacora(authentication, "Ensamblaje completado",
                "Pedido " + solicitud.getCodigo() + " marcado como Ensamblado", true);
        redirectAttributes.addFlashAttribute("ok",
                "Pedido " + solicitud.getCodigo() + " marcado como Ensamblado y listo para auditoría.");
        return "redirect:/modulos/ensamble";
    }

    @PostMapping("/auditor/{solicitudId}/autorizar")
    @PreAuthorize("hasRole('AUDITOR')")
    @Transactional
    public String autorizarEntrega(@PathVariable Long solicitudId, Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        SolicitudCotizacion solicitud = solicitudCotizacionRepository.findById(solicitudId).orElse(null);
        if (solicitud == null) {
            registrarBitacora(authentication, "Autorización de entrega", "Pedido inexistente " + solicitudId,
                    false);
            redirectAttributes.addFlashAttribute("error", "El pedido ya no existe.");
            return "redirect:/modulos/auditor";
        }
        if (!solicitud.isEnsamblada()) {
            registrarBitacora(authentication, "Autorización de entrega",
                    "Intento rechazado sobre " + solicitud.getCodigo() + " en estado " + solicitud.getEstado(),
                    false);
            redirectAttributes.addFlashAttribute("error",
                    "Solo se puede autorizar la entrega de pedidos en estado Ensamblado.");
            return "redirect:/modulos/auditor";
        }

        auditoriaCalidadRepository.save(new AuditoriaCalidad(solicitud, "Conforme", "Autorizada", null,
                LocalDateTime.now(), authentication.getName()));
        solicitud.setEstado("Entregada");
        solicitudCotizacionRepository.save(solicitud);
        registrarBitacora(authentication, "Autorización de entrega",
                "Pedido " + solicitud.getCodigo() + " autorizado para entrega final", true);
        redirectAttributes.addFlashAttribute("ok",
                "Entrega final autorizada para " + solicitud.getCodigo() + ".");
        return "redirect:/modulos/auditor";
    }

    @PostMapping("/auditor/{solicitudId}/devolver")
    @PreAuthorize("hasRole('AUDITOR')")
    @Transactional
    public String devolverCorreccion(@PathVariable Long solicitudId,
                                     @RequestParam(required = false) String motivoCorreccion,
                                     Authentication authentication,
                                     RedirectAttributes redirectAttributes) {
        SolicitudCotizacion solicitud = solicitudCotizacionRepository.findById(solicitudId).orElse(null);
        if (solicitud == null) {
            registrarBitacora(authentication, "Devolución CR-001", "Pedido inexistente " + solicitudId, false);
            redirectAttributes.addFlashAttribute("error", "El pedido ya no existe.");
            return "redirect:/modulos/auditor";
        }
        if (!solicitud.isEnsamblada()) {
            registrarBitacora(authentication, "Devolución CR-001",
                    "Intento rechazado sobre " + solicitud.getCodigo() + " en estado " + solicitud.getEstado(),
                    false);
            redirectAttributes.addFlashAttribute("error",
                    "Solo se puede devolver a corrección un pedido en estado Ensamblado.");
            return "redirect:/modulos/auditor";
        }

        String motivo = limpiar(motivoCorreccion);
        if (motivo == null || motivo.isBlank()) {
            registrarBitacora(authentication, "Devolución CR-001",
                    "Intento rechazado en " + solicitud.getCodigo() + ": motivo obligatorio (CR-001)", false);
            redirectAttributes.addFlashAttribute("error",
                    "Debes registrar el motivo de corrección (CR-001) antes de devolver el pedido.");
            return "redirect:/modulos/auditor";
        }

        auditoriaCalidadRepository.save(new AuditoriaCalidad(solicitud, "Diferencia", "Corrección", motivo,
                LocalDateTime.now(), authentication.getName()));
        solicitud.setEstado("En Corrección");
        solicitudCotizacionRepository.save(solicitud);

        List<ChecklistEnsamble> items = checklistEnsambleRepository.findBySolicitudIdOrderByIdAsc(solicitudId);
        for (ChecklistEnsamble item : items) {
            item.setCompletado(false);
        }
        checklistEnsambleRepository.saveAll(items);

        registrarBitacora(authentication, "Devolución CR-001",
                "Pedido " + solicitud.getCodigo() + " devuelto a corrección: " + motivo, true);
        redirectAttributes.addFlashAttribute("ok",
                "Pedido " + solicitud.getCodigo() + " devuelto a corrección con motivo CR-001.");
        return "redirect:/modulos/auditor";
    }

    private List<ChecklistEnsamble> asegurarChecklist(SolicitudCotizacion solicitud) {
        List<ChecklistEnsamble> existentes = checklistEnsambleRepository
                .findBySolicitudIdOrderByIdAsc(solicitud.getId());
        if (!existentes.isEmpty()) {
            return existentes;
        }

        List<ChecklistEnsamble> nuevos = new ArrayList<>();
        List<CotizacionDetalle> detalles = solicitud.getDetalles();
        if (detalles != null && !detalles.isEmpty()) {
            for (CotizacionDetalle detalle : detalles) {
                Pieza pieza = detalle.getPieza();
                String descripcion = (pieza == null ? "Pieza" : pieza.getCodigo() + " · " + pieza.getNombre())
                        + " (" + detalle.getCantidad() + " und.)";
                nuevos.add(new ChecklistEnsamble(solicitud, detalle, descripcion));
            }
        } else if (solicitud.getPiezaNombre() != null && !solicitud.getPiezaNombre().isBlank()) {
            nuevos.add(new ChecklistEnsamble(solicitud, null,
                    solicitud.getPiezaNombre() + " (" + solicitud.getCantidad() + " und.)"));
        }
        return nuevos.isEmpty() ? nuevos : checklistEnsambleRepository.saveAll(nuevos);
    }

    private List<BitacoraOperacion> filtrarBitacora(List<BitacoraOperacion> bitacora, String usuarioFiltro,
                                                     String fechaFiltro, String accionFiltro) {
        String usuario = normalizar(usuarioFiltro);
        String accion = normalizar(accionFiltro);
        LocalDate fecha = fecha(fechaFiltro);
        return bitacora.stream()
                .filter(registro -> usuario.isEmpty()
                        || normalizar(registro.getUsuarioEmail()).contains(usuario))
                .filter(registro -> accion.isEmpty()
                        || normalizar(registro.getAccion()).contains(accion))
                .filter(registro -> fecha == null
                        || (registro.getFechaHora() != null
                        && fecha.equals(registro.getFechaHora().toLocalDate())))
                .toList();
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

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }

    private LocalDate fecha(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valor.trim());
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private Map<Long, BigDecimal> preciosEnUsd(List<Pieza> piezas, BigDecimal trm) {
        Map<Long, BigDecimal> precios = new LinkedHashMap<>();
        for (Pieza pieza : piezas) {
            if (pieza.getPrecio() != null) {
                precios.put(pieza.getId(), pieza.getPrecio().divide(trm, 2, RoundingMode.HALF_UP));
            }
        }
        return precios;
    }

    private Map<Long, BigDecimal> totalesEnUsd(List<SolicitudCotizacion> solicitudes, BigDecimal trm) {
        Map<Long, BigDecimal> totales = new LinkedHashMap<>();
        for (SolicitudCotizacion solicitud : solicitudes) {
            if (solicitud.getTotalEstimado() != null) {
                totales.put(solicitud.getId(), solicitud.getTotalEstimado().divide(trm, 2, RoundingMode.HALF_UP));
            }
        }
        return totales;
    }

    private String estadoParaReporte(String estado) {
        if (estado == null || estado.isBlank() || !ESTADOS_FLUJO.contains(estado)) {
            return "Configurando";
        }
        return estado;
    }

    private String claseBadgeEstado(String estado) {
        if ("Pagada".equals(estado)) {
            return "bg-success";
        }
        if ("Reservada".equals(estado)) {
            return "bg-info text-dark";
        }
        if ("Ensamblado".equals(estado)) {
            return "bg-primary";
        }
        if ("En Corrección".equals(estado)) {
            return "bg-danger";
        }
        if ("Entregada".equals(estado)) {
            return "bg-dark";
        }
        return "bg-warning text-dark";
    }

    private Map<String, Object> construirMetricas(Rol rol, int totalPiezas, BigDecimal valorInventario,
                                                   int unidadesTotales, int cotizacionesPagadas,
                                                   int reservasActivas, List<SolicitudCotizacion> solicitudes) {
        Map<String, Object> metricas = new LinkedHashMap<>();
        switch (rol) {
            case ADMIN -> {
                metricas.put("Piezas registradas", totalPiezas);
                metricas.put("Valor del inventario", "$" + valorInventario);
                metricas.put("Referencias con stock bajo", piezaRepository.countByStockLessThan(10));
                metricas.put("Pedidos entregados",
                        solicitudes.stream().filter(SolicitudCotizacion::isEntregada).count());
            }
            case VENTAS -> {
                metricas.put("Referencias disponibles", piezaRepository.countByStockGreaterThan(0));
                metricas.put("Unidades en catálogo", unidadesTotales);
                metricas.put("Cotizaciones con pago confirmado", cotizacionesPagadas);
            }
            case ALMACENISTA -> {
                metricas.put("Unidades en bodega", unidadesTotales);
                metricas.put("Referencias críticas", piezaRepository.countByStockLessThan(10));
                metricas.put("Reservas activas", reservasActivas);
            }
            case ENSAMBLADOR -> {
                long pendientes = solicitudes.stream()
                        .filter(SolicitudCotizacion::isPendienteEnsamble).count();
                long ensamblados = solicitudes.stream()
                        .filter(SolicitudCotizacion::isEnsamblada).count();
                long itemsCompletos = checklistEnsambleRepository.countByCompletadoTrue();
                metricas.put("Pedidos por ensamblar", pendientes);
                metricas.put("Pedidos ensamblados", ensamblados);
                metricas.put("Ítems de checklist completados", itemsCompletos);
            }
            case AUDITOR -> {
                long pendientes = solicitudes.stream()
                        .filter(SolicitudCotizacion::isEnsamblada).count();
                long entregadas = solicitudes.stream()
                        .filter(SolicitudCotizacion::isEntregada).count();
                long devoluciones = auditoriaCalidadRepository.countByDecision("Corrección");
                metricas.put("Auditorías pendientes", pendientes);
                metricas.put("Entregas autorizadas", entregadas);
                metricas.put("Devoluciones CR-001", devoluciones);
                metricas.put("Eventos en bitácora", bitacoraOperacionRepository.count());
            }
        }
        return metricas;
    }

    private static class ChecklistResumen {
        private final int completados;
        private final int total;
        private final boolean completo;
        private final int porcentaje;

        ChecklistResumen(int completados, int total, boolean completo, int porcentaje) {
            this.completados = completados;
            this.total = total;
            this.completo = completo;
            this.porcentaje = porcentaje;
        }

        public int getCompletados() {
            return completados;
        }

        public int getTotal() {
            return total;
        }

        public boolean isCompleto() {
            return completo;
        }

        public int getPorcentaje() {
            return porcentaje;
        }
    }

    private static class ResumenEstado {
        private final String estado;
        private final List<SolicitudCotizacion> pedidos;
        private final String claseBadge;

        ResumenEstado(String estado, List<SolicitudCotizacion> pedidos, String claseBadge) {
            this.estado = estado;
            this.pedidos = pedidos;
            this.claseBadge = claseBadge;
        }

        public String getEstado() {
            return estado;
        }

        public List<SolicitudCotizacion> getPedidos() {
            return pedidos;
        }

        public String getClaseBadge() {
            return claseBadge;
        }

        public int getTotal() {
            return pedidos.size();
        }
    }
}
