package com.ergocorp.app.controller;

import com.ergocorp.app.controller.ApiRestController;
import com.ergocorp.app.model.Pieza;
import com.ergocorp.app.model.SolicitudCotizacion;
import com.ergocorp.app.model.Usuario;
import com.ergocorp.app.repository.PiezaRepository;
import com.ergocorp.app.repository.SolicitudCotizacionRepository;
import com.ergocorp.app.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CatalogoController {

    private final PiezaRepository piezaRepository;
    private final UsuarioRepository usuarioRepository;
    private final SolicitudCotizacionRepository solicitudCotizacionRepository;
    private final RestTemplate restTemplate;

    public CatalogoController(PiezaRepository piezaRepository, UsuarioRepository usuarioRepository,
                              SolicitudCotizacionRepository solicitudCotizacionRepository,
                              RestTemplate restTemplate) {
        this.piezaRepository = piezaRepository;
        this.usuarioRepository = usuarioRepository;
        this.solicitudCotizacionRepository = solicitudCotizacionRepository;
        this.restTemplate = restTemplate;
    }

    @GetMapping("/catalogo")
    public String catalogo(Model model, Authentication authentication, HttpServletRequest request) {
        request.getSession(true);
        prepararModelo(model, authentication);
        model.addAttribute("pieza", new Pieza());
        return "catalogo";
    }

    @PostMapping("/catalogo/guardar")
    @PreAuthorize("hasRole('ADMIN')")
    public String guardar(@ModelAttribute Pieza pieza,
                          BindingResult result,
                          Model model,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        if (pieza.getId() != null) {
            if (result.hasErrors() || pieza.getStock() == null || pieza.getStock() < 0) {
                prepararModelo(model, authentication);
                model.addAttribute("error", "El stock debe ser un número entero mayor o igual a cero.");
                return "catalogo";
            }

            Pieza existente = piezaRepository.findById(pieza.getId()).orElse(null);
            if (existente == null) {
                prepararModelo(model, authentication);
                model.addAttribute("error", "La pieza que intentas editar no existe.");
                return "catalogo";
            }

            existente.setStock(pieza.getStock());
            piezaRepository.save(existente);
            redirectAttributes.addFlashAttribute("ok", "Stock actualizado para " + existente.getCodigo() + ".");
            return "redirect:/catalogo";
        }

        if (result.hasErrors() || !esPiezaNuevaValida(pieza)) {
            prepararModelo(model, authentication);
            model.addAttribute("error", "Completa código, nombre, categoría, precio y stock con valores válidos.");
            return "catalogo";
        }

        pieza.setCodigo(pieza.getCodigo().trim().toUpperCase(Locale.ROOT));
        pieza.setNombre(pieza.getNombre().trim());
        pieza.setCategoria(pieza.getCategoria().trim());

        if (piezaRepository.findByCodigo(pieza.getCodigo()).isPresent()) {
            prepararModelo(model, authentication);
            model.addAttribute("error", "Ya existe una pieza con el código " + pieza.getCodigo() + ".");
            return "catalogo";
        }

        try {
            piezaRepository.save(pieza);
        } catch (DataIntegrityViolationException ex) {
            prepararModelo(model, authentication);
            model.addAttribute("error", "No fue posible registrar la pieza. Verifica los datos.");
            return "catalogo";
        }

        redirectAttributes.addFlashAttribute("ok", "Pieza " + pieza.getCodigo() + " registrada correctamente.");
        return "redirect:/catalogo";
    }

    @PostMapping("/solicitar-cotizacion")
    public String solicitarCotizacion(@RequestParam String empresaCliente,
                                      @RequestParam String nit,
                                      @RequestParam String contactoEmail,
                                      @RequestParam Integer cantidad,
                                      @RequestParam(required = false) Long piezaId,
                                      @RequestParam(required = false) String piezaNombre,
                                      RedirectAttributes redirectAttributes) {
        Pieza pieza = null;
        if (piezaId != null) {
            pieza = piezaRepository.findById(piezaId).orElse(null);
        } else if (piezaNombre != null && !piezaNombre.isBlank()) {
            pieza = piezaRepository.findByNombre(piezaNombre.trim()).orElse(null);
        }
        if (pieza == null) {
            redirectAttributes.addFlashAttribute("errorSolicitud", "No fue posible encontrar la pieza seleccionada.");
            return "redirect:/catalogo?exito=false";
        }
        if (empresaCliente.isBlank() || nit.isBlank() || contactoEmail.isBlank()) {
            redirectAttributes.addFlashAttribute("errorSolicitud", "Completa empresa, NIT y correo corporativo.");
            return "redirect:/catalogo?exito=false";
        }
        if (cantidad == null || cantidad <= 0) {
            redirectAttributes.addFlashAttribute("errorSolicitud", "La cantidad debe ser mayor a cero.");
            return "redirect:/catalogo?exito=false";
        }

        SolicitudCotizacion solicitud = new SolicitudCotizacion();
        solicitud.setCodigo(generarCodigo());
        solicitud.setEmpresaCliente(empresaCliente.trim());
        solicitud.setNit(nit.trim());
        solicitud.setContactoEmail(contactoEmail.trim());
        solicitud.setPiezaNombre(pieza.getNombre());
        solicitud.setCantidad(cantidad);
        solicitud.setTotalEstimado(pieza.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
        solicitud.setEstado("Pendiente");
        solicitud.setFecha(LocalDateTime.now());
        solicitudCotizacionRepository.save(solicitud);

        redirectAttributes.addFlashAttribute("confirmacion",
                "¡Solicitud corporativa #" + solicitud.getCodigo()
                        + " registrada con éxito! Nuestro Ejecutivo de Ventas B2B procesará su orden.");
        return "redirect:/catalogo?exito=true";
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

    private boolean esPiezaNuevaValida(Pieza pieza) {
        return pieza.getCodigo() != null && !pieza.getCodigo().isBlank()
                && pieza.getNombre() != null && !pieza.getNombre().isBlank()
                && pieza.getCategoria() != null && !pieza.getCategoria().isBlank()
                && pieza.getPrecio() != null && pieza.getPrecio().signum() >= 0
                && pieza.getStock() != null && pieza.getStock() >= 0;
    }

    private void prepararModelo(Model model, Authentication authentication) {
        String email = authentication == null ? null : authentication.getName();
        Usuario usuario = email == null ? null : usuarioRepository.findByEmail(email).orElse(null);
        List<Pieza> piezas = piezaRepository.findAll(Sort.by(Sort.Direction.ASC, "nombre"));
        BigDecimal trm = ApiRestController.valorTrm(restTemplate);
        Map<Long, BigDecimal> preciosUsd = new LinkedHashMap<>();
        for (Pieza pieza : piezas) {
            if (pieza.getPrecio() != null) {
                preciosUsd.put(pieza.getId(), pieza.getPrecio().divide(trm, 2, RoundingMode.HALF_UP));
            }
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("rol", usuario == null ? null : usuario.getRol());
        model.addAttribute("piezas", piezas);
        model.addAttribute("trm", trm);
        model.addAttribute("trmEnTiempoReal", ApiRestController.consultarTrm(restTemplate).enTiempoReal());
        model.addAttribute("preciosUsd", preciosUsd);
        model.addAttribute("esAdmin", authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority())));
    }
}
