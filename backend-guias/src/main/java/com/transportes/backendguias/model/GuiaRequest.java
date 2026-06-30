package com.transportes.backendguias.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GuiaRequest {
    private String transportista;
    private String rutTransportista;
    private String origen;
    private String destino;
    private String descripcion;
    private String remitente;
    private String destinatario;
    private double peso;
    private int bultos;
}