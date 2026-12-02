package com.ergocorp.app.controller;

import com.ergocorp.app.model.Pieza;
import com.ergocorp.app.repository.PiezaRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api")
public class ApiRestController {

    public static final String URL_TRM = "https://open.er-api.com/v6/latest/USD";
    private static final BigDecimal TRM_RESPALDO = new BigDecimal("4200.0");
    private static final long CACHE_MS = 10 * 60 * 1000L;
    private static volatile TrmInfo cache;
    private static volatile long cacheTimestamp;

    private final PiezaRepository piezaRepository;
    private final RestTemplate restTemplate;

    public ApiRestController(PiezaRepository piezaRepository, RestTemplate restTemplate) {
        this.piezaRepository = piezaRepository;
        this.restTemplate = restTemplate;
    }

    @GetMapping("/piezas")
    public List<Map<String, Object>> piezas() {
        BigDecimal trm = consultarTrm(restTemplate).valor();
        List<Map<String, Object>> respuesta = new ArrayList<>();
        for (Pieza pieza : piezaRepository.findAll(Sort.by(Sort.Direction.ASC, "codigo"))) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", pieza.getId());
            item.put("codigo", pieza.getCodigo());
            item.put("nombre", pieza.getNombre());
            item.put("categoria", pieza.getCategoria());
            item.put("precioCop", pieza.getPrecio());
            item.put("precioUsd", pieza.getPrecio().divide(trm, 2, RoundingMode.HALF_UP));
            item.put("stock", pieza.getStock());
            respuesta.add(item);
        }
        return respuesta;
    }

    @GetMapping("/trm")
    public Map<String, Object> trm() {
        TrmInfo info = consultarTrm(restTemplate);
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("monedaOrigen", "USD");
        respuesta.put("monedaDestino", "COP");
        respuesta.put("valorCop", info.valor());
        respuesta.put("enTiempoReal", info.enTiempoReal());
        respuesta.put("etiqueta", info.enTiempoReal() ? "TRM en tiempo real" : "TRM de respaldo");
        respuesta.put("fuente", "open.er-api.com");
        return respuesta;
    }

    public static TrmInfo consultarTrm(RestTemplate restTemplate) {
        long ahora = System.currentTimeMillis();
        TrmInfo memorizada = cache;
        if (memorizada != null && ahora - cacheTimestamp < CACHE_MS) {
            return memorizada;
        }
        try {
            Map<?, ?> respuesta = restTemplate.getForObject(URL_TRM, Map.class);
            Object tarifas = respuesta == null ? null : respuesta.get("rates");
            if (!(tarifas instanceof Map<?, ?> tasas)) {
                throw new IllegalStateException("Respuesta de TRM sin tarifas");
            }
            Object cop = tasas.get("COP");
            if (cop == null) {
                throw new IllegalStateException("Respuesta de TRM sin COP");
            }
            BigDecimal valor = new BigDecimal(cop.toString()).setScale(4, RoundingMode.HALF_UP);
            TrmInfo informacion = new TrmInfo(valor, true);
            cache = informacion;
            cacheTimestamp = ahora;
            return informacion;
        } catch (Exception ex) {
            return new TrmInfo(TRM_RESPALDO, false);
        }
    }

    public static BigDecimal valorTrm(RestTemplate restTemplate) {
        return consultarTrm(restTemplate).valor();
    }

    public record TrmInfo(BigDecimal valor, boolean enTiempoReal) {
    }
}
