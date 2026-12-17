package cl.duocuc.rinconsur.accesos.dto;

import java.util.List;

/** Resumen de un período, para toda la tienda o para un solo acceso. */
public record AnaliticaResponse(
        long total,
        long transito,
        long compradores,
        List<Tramo> porHora,
        List<Tramo> porRangoEtario
) {
    public record Tramo(String etiqueta, long total) {}
}
