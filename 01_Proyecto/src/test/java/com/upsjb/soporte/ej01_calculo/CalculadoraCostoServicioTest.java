package com.upsjb.soporte.ej01_calculo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Ejercicio 01 - Pruebas de refactorización y reglas de negocio de cálculo")
class CalculadoraCostoServicioTest {

    private CalculadoraCostoServicio calculadora;

    @BeforeEach
    void setUp() {
        calculadora = new CalculadoraCostoServicio();
    }

    @Test
    @DisplayName("01. Límite inferior: 1 equipo SOFTWARE, NORMAL, regular -> S/ 60.00 (0% volumen)")
    void calcularUnEquipoSoftwareNormalRegular() {
        // Cálculo independiente: 1 * 60 = 60; desc vol 0% = 0; desc corp 0% = 0; urgencia = 0 => 60.00
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.SOFTWARE, 1, Prioridad.NORMAL, false);

        assertThat(resultado.tarifaBase()).isEqualByComparingTo("60");
        assertThat(resultado.descuentoVolumen()).isEqualByComparingTo("0");
        assertThat(resultado.descuentoCorporativo()).isEqualByComparingTo("0");
        assertThat(resultado.recargoUrgencia()).isEqualByComparingTo("0");
        assertThat(resultado.totalFinal()).isEqualTo(new BigDecimal("60.00"));
    }

    @Test
    @DisplayName("02. Límite tramo sin descuento: 2 equipos SOFTWARE, NORMAL, regular -> S/ 120.00")
    void calcularDosEquiposSoftwareNormalRegular() {
        // Cálculo independiente: 2 * 60 = 120; desc vol 0% => 120.00
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.SOFTWARE, 2, Prioridad.NORMAL, false);

        assertThat(resultado.porcentajeDescuentoVolumen()).isEqualByComparingTo("0");
        assertThat(resultado.totalFinal()).isEqualTo(new BigDecimal("120.00"));
    }

    @Test
    @DisplayName("03. Límite inicio 10%: 3 equipos SOFTWARE, NORMAL, regular -> S/ 162.00")
    void calcularTresEquiposSoftwareNormalRegular() {
        // Cálculo independiente: 3 * 60 = 180; 10% = 18; 180 - 18 = 162.00
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.SOFTWARE, 3, Prioridad.NORMAL, false);

        assertThat(resultado.tarifaBase()).isEqualByComparingTo("180");
        assertThat(resultado.descuentoVolumen()).isEqualByComparingTo("18");
        assertThat(resultado.subtotalConDescuentoVolumen()).isEqualByComparingTo("162");
        assertThat(resultado.totalFinal()).isEqualTo(new BigDecimal("162.00"));
    }

    @Test
    @DisplayName("04. Límite fin 10%: 5 equipos SOFTWARE, NORMAL, regular -> S/ 270.00")
    void calcularCincoEquiposSoftwareNormalRegular() {
        // Cálculo independiente: 5 * 60 = 300; 10% = 30; 300 - 30 = 270.00
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.SOFTWARE, 5, Prioridad.NORMAL, false);

        assertThat(resultado.tarifaBase()).isEqualByComparingTo("300");
        assertThat(resultado.descuentoVolumen()).isEqualByComparingTo("30");
        assertThat(resultado.totalFinal()).isEqualTo(new BigDecimal("270.00"));
    }

    @Test
    @DisplayName("05. Límite inicio 15%: 6 equipos SOFTWARE, NORMAL, regular -> S/ 306.00")
    void calcularSeisEquiposSoftwareNormalRegular() {
        // Cálculo independiente: 6 * 60 = 360; 15% = 54; 360 - 54 = 306.00
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.SOFTWARE, 6, Prioridad.NORMAL, false);

        assertThat(resultado.tarifaBase()).isEqualByComparingTo("360");
        assertThat(resultado.porcentajeDescuentoVolumen()).isEqualByComparingTo("0.15");
        assertThat(resultado.descuentoVolumen()).isEqualByComparingTo("54");
        assertThat(resultado.totalFinal()).isEqualTo(new BigDecimal("306.00"));
    }

    @Test
    @DisplayName("06. Límite superior: 10 equipos SOFTWARE, NORMAL, regular -> S/ 510.00")
    void calcularDiezEquiposSoftwareNormalRegular() {
        // Cálculo independiente: 10 * 60 = 600; 15% = 90; 600 - 90 = 510.00
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.SOFTWARE, 10, Prioridad.NORMAL, false);

        assertThat(resultado.tarifaBase()).isEqualByComparingTo("600");
        assertThat(resultado.descuentoVolumen()).isEqualByComparingTo("90");
        assertThat(resultado.totalFinal()).isEqualTo(new BigDecimal("510.00"));
    }

    @Test
    @DisplayName("07. Validación: 0 equipos debe ser rechazado")
    void rechazarCantidadCeroEquipos() {
        assertThatThrownBy(() -> calculadora.calcular(TipoServicio.SOFTWARE, 0, Prioridad.NORMAL, false))
                .isInstanceOf(ValidacionNegocioException.class)
                .hasMessageContaining("entre 1 y 10");
    }

    @Test
    @DisplayName("08. Validación: 11 equipos debe ser rechazado")
    void rechazarCantidadOnceEquipos() {
        assertThatThrownBy(() -> calculadora.calcular(TipoServicio.HARDWARE, 11, Prioridad.NORMAL, false))
                .isInstanceOf(ValidacionNegocioException.class)
                .hasMessageContaining("entre 1 y 10");
    }

    @Test
    @DisplayName("09. Validación: tipo de servicio inválido o nulo debe ser rechazado")
    void rechazarTipoServicioInvalidoONulo() {
        assertThatThrownBy(() -> SolicitudCalculo.desdeTexto("REDES", 2, "NORMAL", false))
                .isInstanceOf(ValidacionNegocioException.class)
                .hasMessageContaining("Tipo de servicio no válido");

        assertThatThrownBy(() -> calculadora.calcular(null, 2, Prioridad.NORMAL, false))
                .isInstanceOf(ValidacionNegocioException.class)
                .hasMessageContaining("tipo de servicio");
    }

    @Test
    @DisplayName("10. Validación: prioridad nula debe ser rechazada")
    void rechazarPrioridadNula() {
        assertThatThrownBy(() -> calculadora.calcular(TipoServicio.SOFTWARE, 2, null, false))
                .isInstanceOf(ValidacionNegocioException.class)
                .hasMessageContaining("prioridad");
    }

    @Test
    @DisplayName("11. Combinación corporativa crítica: 6 HARDWARE, corporativo, CRÍTICA -> S/ 554.50")
    void calcularSeisHardwareCorporativoCritica() {
        // Cálculo independiente:
        // Base: 6 * 100 = 600
        // Desc. volumen 15%: 600 * 0.15 = 90 -> subtotal = 510
        // Desc. corporativo 5% sobre 510 (sin urgencia): 510 * 0.05 = 25.50 -> 484.50
        // Recargo CRÍTICA: +70 -> total = 554.50
        DesgloseCosto resultado = calculadora.calcular(
                SolicitudCalculo.desdeTexto("HARDWARE", 6, "CRÍTICA", true)
        );

        assertThat(resultado.tarifaBase()).isEqualByComparingTo("600");
        assertThat(resultado.descuentoVolumen()).isEqualByComparingTo("90");
        assertThat(resultado.subtotalConDescuentoVolumen()).isEqualByComparingTo("510");
        assertThat(resultado.descuentoCorporativo()).isEqualByComparingTo("25.50");
        assertThat(resultado.recargoUrgencia()).isEqualByComparingTo("70");
        assertThat(resultado.totalFinal()).isEqualTo(new BigDecimal("554.50"));
    }

    @Test
    @DisplayName("12. Urgencia URGENTE no recibe descuento corporativo ni por volumen: 7 SOFTWARE, corp, URGENTE -> S/ 369.15")
    void calcularSieteSoftwareCorporativoUrgente() {
        // Cálculo independiente:
        // Base: 7 * 60 = 420
        // Desc. volumen 15%: 420 * 0.15 = 63 -> subtotal = 357
        // Desc. corporativo 5%: 357 * 0.05 = 17.85 -> 339.15
        // Recargo URGENTE: +30 -> total = 369.15
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.SOFTWARE, 7, Prioridad.URGENTE, true);

        assertThat(resultado.tarifaBase()).isEqualByComparingTo("420");
        assertThat(resultado.descuentoVolumen()).isEqualByComparingTo("63");
        assertThat(resultado.descuentoCorporativo()).isEqualByComparingTo("17.85");
        assertThat(resultado.recargoUrgencia()).isEqualByComparingTo("30");
        assertThat(resultado.totalFinal()).isEqualTo(new BigDecimal("369.15"));
    }

    @Test
    @DisplayName("13. Presentación desacoplada genera resumen legible sin afectar cálculo")
    void formatearResumenDesglose() {
        DesgloseCosto resultado = calculadora.calcular(TipoServicio.HARDWARE, 6, Prioridad.CRITICA, true);
        String resumen = FormateadorDesglose.formatearResumen(resultado);

        assertThat(resumen)
                .contains("S/ 600.00")
                .contains("15%")
                .contains("S/ 90.00")
                .contains("5%")
                .contains("S/ 25.50")
                .contains("S/ 70.00")
                .contains("S/ 554.50");
    }
}
