package com.transportes.backendguias.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Guia {
    private String id;
    private String numeroGuia;
    private String transportista;
    private String rutTransportista;
    private String fecha;
    private String origen;
    private String destino;
    private String descripcion;
    private String remitente;
    private String destinatario;
    private double peso;
    private int bultos;
    private String estado;
    private String archivoUrl;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}