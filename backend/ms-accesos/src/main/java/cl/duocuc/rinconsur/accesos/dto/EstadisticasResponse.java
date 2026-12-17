package cl.duocuc.rinconsur.accesos.dto;

import java.util.List;

/**
 * Resumen que consume el Dashboard de la app (GET /api/accesos/estadisticas).
 *
 * @param total               total de muestras registradas
 * @param transito            muestras de personas que solo pasan (no compran)
 * @param compradores         muestras de personas que compran
 * @param porcentajeTransito  % de tránsito sobre el total (0 si no hay datos)
 * @param porAcceso           detalle por cada acceso 1..4
 */
public record EstadisticasResponse(
        long total,
        long transito,
        long compradores,
        double porcentajeTransito,
        List<AccesoStat> porAcceso
) {
    /** Totales de un acceso específico. */
    public record AccesoStat(int accesoId, long total, long transito, long compradores) {}
}
