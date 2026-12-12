package com.upsjb.soporte.ej03_web.controller;

import com.upsjb.soporte.ej03_web.dto.DashboardDto;
import com.upsjb.soporte.ej03_web.dto.FiltroSolicitudDto;
import com.upsjb.soporte.ej03_web.service.DashboardService;
import com.upsjb.soporte.ej03_web.service.SolicitudService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardWebController {

    private final DashboardService dashboardService;
    private final SolicitudService solicitudService;

    public DashboardWebController(DashboardService dashboardService, SolicitudService solicitudService) {
        this.dashboardService = dashboardService;
        this.solicitudService = solicitudService;
    }

    @GetMapping({"/", "/dashboard"})
    public String verDashboard(Model model) {
        DashboardDto indicadores = dashboardService.obtenerIndicadores();
        model.addAttribute("paginaActiva", "dashboard");
        model.addAttribute("tituloPagina", "Dashboard Operativo");
        model.addAttribute("dashboard", indicadores);
        model.addAttribute("ultimasSolicitudes",
                solicitudService.buscarPaginado(new FiltroSolicitudDto(), 0, 5).getContent());
        return "dashboard";
    }
}
