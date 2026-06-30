package com.transportes.backendguias.controller;

import com.transportes.backendguias.model.Guia;
import com.transportes.backendguias.model.GuiaRequest;
import com.transportes.backendguias.service.GuiaService;
import com.transportes.backendguias.service.PdfGenerationService;
import com.transportes.backendguias.service.S3Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/guias")
public class GuiaController {

    @Autowired
    private GuiaService guiaService;
    
    @Autowired
    private S3Service s3Service;
    
    @Autowired
    private PdfGenerationService pdfService;

    // 1. Crear guía de despacho (POST /guias) - requiere admin
    // Genera automáticamente el PDF y lo sube a S3
    @PostMapping
    public ResponseEntity<Guia> crearGuia(@RequestBody GuiaRequest request) {
        Guia guia = guiaService.crearGuia(request);
        
        // Generar el PDF de la guía
        byte[] pdfBytes = pdfService.generarGuiaPdf(guia);
        
        // Subir el PDF a S3
        String url = s3Service.uploadGuiaPdf(pdfBytes, guia.getId());
        guia.setArchivoUrl(url);
        
        // Actualizar la guía con la URL del archivo
        guiaService.actualizarGuia(guia);
        
        return ResponseEntity.ok(guia);
    }

    // 2. Subir guía generada a S3 (POST /subir-guia) - requiere admin
    @PostMapping("/subir-guia")
    public ResponseEntity<String> subirGuia(@RequestBody GuiaRequest request) {
        Guia guia = guiaService.crearGuia(request);
        byte[] pdfBytes = pdfService.generarGuiaPdf(guia);
        String url = s3Service.uploadGuiaPdf(pdfBytes, guia.getId());
        return ResponseEntity.ok("PDF subido exitosamente: " + url);
    }

    // 3. Descargar guía (GET /descargar-guia/{id}) - requiere consulta
    @GetMapping("/descargar-guia/{id}")
    public ResponseEntity<byte[]> descargarGuia(@PathVariable String id) {
        Guia guia = guiaService.obtenerGuia(id);
        
        // Extraer el nombre del archivo de la URL
        String fileName = "guias/guia_" + id + ".pdf";
        byte[] pdfBytes = s3Service.downloadGuiaPdf(fileName);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "guia_" + id + ".pdf");
        
        return ResponseEntity.ok()
            .headers(headers)
            .body(pdfBytes);
    }

    // 4. Modificar guía (PUT /guias/{id}) - requiere admin
    @PutMapping("/{id}")
    public ResponseEntity<Guia> modificarGuia(@PathVariable String id, @RequestBody GuiaRequest request) {
        Guia guia = guiaService.modificarGuia(id, request);
        
        // Regenerar el PDF con los nuevos datos
        byte[] pdfBytes = pdfService.generarGuiaPdf(guia);
        s3Service.uploadGuiaPdf(pdfBytes, guia.getId());
        
        return ResponseEntity.ok(guia);
    }

    // 5. Eliminar guía (DELETE /guias/{id}) - requiere admin
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarGuia(@PathVariable String id) {
        guiaService.eliminarGuia(id);
        return ResponseEntity.noContent().build();
    }

    // 6. Consultar guías por transportista y fecha (GET /guias) - requiere admin
    @GetMapping
    public ResponseEntity<List<Guia>> consultarGuias(
            @RequestParam(required = false) String transportista,
            @RequestParam(required = false) String fecha) {
        List<Guia> guias = guiaService.consultarGuias(transportista, fecha);
        return ResponseEntity.ok(guias);
    }
}