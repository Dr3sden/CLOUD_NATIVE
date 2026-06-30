package com.transportes.backendguias.service;

import com.transportes.backendguias.model.Guia;
import com.transportes.backendguias.model.GuiaRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GuiaService {

    private List<Guia> guias = new ArrayList<>();
    private int contadorGuias = 0;

    public Guia crearGuia(GuiaRequest request) {
        contadorGuias++;
        String numeroGuia = String.format("GUI-%06d", contadorGuias);
        
        Guia guia = new Guia();
        guia.setId(UUID.randomUUID().toString());
        guia.setNumeroGuia(numeroGuia);
        guia.setTransportista(request.getTransportista());
        guia.setRutTransportista(request.getRutTransportista());
        guia.setFecha(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        guia.setOrigen(request.getOrigen());
        guia.setDestino(request.getDestino());
        guia.setDescripcion(request.getDescripcion());
        guia.setRemitente(request.getRemitente());
        guia.setDestinatario(request.getDestinatario());
        guia.setPeso(request.getPeso());
        guia.setBultos(request.getBultos());
        guia.setEstado("GENERADA");
        guia.setFechaCreacion(LocalDateTime.now());
        guia.setFechaActualizacion(LocalDateTime.now());
        
        guias.add(guia);
        return guia;
    }

    public void actualizarGuia(Guia guia) {
        guia.setFechaActualizacion(LocalDateTime.now());
        for (int i = 0; i < guias.size(); i++) {
            if (guias.get(i).getId().equals(guia.getId())) {
                guias.set(i, guia);
                break;
            }
        }
    }

    public Guia modificarGuia(String id, GuiaRequest request) {
        Guia guia = obtenerGuia(id);
        guia.setTransportista(request.getTransportista());
        guia.setRutTransportista(request.getRutTransportista());
        guia.setOrigen(request.getOrigen());
        guia.setDestino(request.getDestino());
        guia.setDescripcion(request.getDescripcion());
        guia.setRemitente(request.getRemitente());
        guia.setDestinatario(request.getDestinatario());
        guia.setPeso(request.getPeso());
        guia.setBultos(request.getBultos());
        guia.setFechaActualizacion(LocalDateTime.now());
        return guia;
    }

    public void eliminarGuia(String id) {
        guias.removeIf(g -> g.getId().equals(id));
    }

    public List<Guia> consultarGuias(String transportista, String fecha) {
        return guias.stream()
            .filter(g -> transportista == null || g.getTransportista().equals(transportista))
            .filter(g -> fecha == null || g.getFecha().contains(fecha))
            .collect(Collectors.toList());
    }

    public Guia obtenerGuia(String id) {
        return guias.stream()
            .filter(g -> g.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Guía no encontrada"));
    }
}