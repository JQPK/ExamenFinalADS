package com.upsjb.soporte.ej01_calculo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Servicio de dominio refactorizado para calcular el costo de solicitudes de soporte técnico.
 *
 * <p>Aplica el orden estricto de negocio:
 * Tarifa por equipos -> descuento por volumen -> descuento corporativo -> recargo por urgencia.
 * El redondeo HALF_UP a 2 decimales se aplica únicamente al total final.</p>
 */
@Service
public class CalculadoraCostoServicio {

    private static final BigDecimal DESCUENTO_VOLUMEN_TRAMO_MEDIO = new BigDecimal("0.10");
    private static final BigDecimal DESCUENTO_VOLUMEN_TRAMO_ALTO = new BigDecimal("0.15");
    private static final BigDecimal DESCUENTO_CORPORATIVO = new BigDecimal("0.05");
    private static final int UMBRAL_VOLUMEN_MEDIO = 3;
    private static final int UMBRAL_VOLUMEN_ALTO = 6;
    private static final int ESCALA_MONEDA = 2;

    private final ValidadorCalculoSolicitud validador;

    public CalculadoraCostoServicio() {
        this(new ValidadorCalculoSolicitud());
    }

    @Autowired
    public CalculadoraCostoServicio(ValidadorCalculoSolicitud validador) {
        this.validador = validador;
    }

    public DesgloseCosto calcular(SolicitudCalculo solicitud) {
        validador.validar(solicitud);

        BigDecimal tarifaBase = calcularTarifaBase(solicitud.tipoServicio(), solicitud.cantidadEquipos());
        BigDecimal porcentajeVolumen = determinarPorcentajeDescuentoVolumen(solicitud.cantidadEquipos());
        BigDecimal descuentoVolumen = tarifaBase.multiply(porcentajeVolumen);
        BigDecimal subtotalConDescuentoVolumen = tarifaBase.subtract(descuentoVolumen);

        BigDecimal porcentajeCorporativo = solicitud.clienteCorporativo()
                ? DESCUENTO_CORPORATIVO
                : BigDecimal.ZERO;
        BigDecimal descuentoCorporativo = subtotalConDescuentoVolumen.multiply(porcentajeCorporativo);

        BigDecimal recargoUrgencia = solicitud.prioridad().getRecargo();

        BigDecimal totalSinRedondeo = subtotalConDescuentoVolumen
                .subtract(descuentoCorporativo)
                .add(recargoUrgencia);
        BigDecimal totalFinal = totalSinRedondeo.setScale(ESCALA_MONEDA, RoundingMode.HALF_UP);

        return new DesgloseCosto(
                tarifaBase,
                porcentajeVolumen,
                descuentoVolumen,
                subtotalConDescuentoVolumen,
                porcentajeCorporativo,
                descuentoCorporativo,
                recargoUrgencia,
                totalSinRedondeo,
                totalFinal
        );
    }

    public DesgloseCosto calcular(
            TipoServicio tipoServicio,
            int cantidadEquipos,
            Prioridad prioridad,
            boolean clienteCorporativo
    ) {
        return calcular(new SolicitudCalculo(tipoServicio, cantidadEquipos, prioridad, clienteCorporativo));
    }

    private BigDecimal calcularTarifaBase(TipoServicio tipoServicio, int cantidadEquipos) {
        return tipoServicio.getTarifaPorEquipo().multiply(BigDecimal.valueOf(cantidadEquipos));
    }

    private BigDecimal determinarPorcentajeDescuentoVolumen(int cantidadEquipos) {
        if (cantidadEquipos >= UMBRAL_VOLUMEN_ALTO) {
            return DESCUENTO_VOLUMEN_TRAMO_ALTO;
        }
        if (cantidadEquipos >= UMBRAL_VOLUMEN_MEDIO) {
            return DESCUENTO_VOLUMEN_TRAMO_MEDIO;
        }
        return BigDecimal.ZERO;
    }
}
