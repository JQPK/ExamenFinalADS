package com.upsjb.soporte.ej03_web.controller;

import com.upsjb.soporte.ej01_calculo.Prioridad;
import com.upsjb.soporte.ej01_calculo.TipoServicio;
import com.upsjb.soporte.ej01_calculo.ValidacionNegocioException;
import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import com.upsjb.soporte.ej02_patrones.state.TransicionNoPermitidaException;
import com.upsjb.soporte.ej03_web.dto.CambioEstadoDto;
import com.upsjb.soporte.ej03_web.dto.FiltroSolicitudDto;
import com.upsjb.soporte.ej03_web.dto.SolicitudCrearDto;
import com.upsjb.soporte.ej03_web.dto.SolicitudDto;
import com.upsjb.soporte.ej03_web.dto.SolicitudEditarDto;
import com.upsjb.soporte.ej03_web.exception.ConflictoNegocioException;
import com.upsjb.soporte.ej03_web.exception.RecursoNoEncontradoException;
import com.upsjb.soporte.ej03_web.service.ClienteService;
import com.upsjb.soporte.ej03_web.service.SolicitudService;
import com.upsjb.soporte.ej03_web.service.TecnicoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/solicitudes")
public class SolicitudWebController {

    private final SolicitudService solicitudService;
    private final ClienteService clienteService;
    private final TecnicoService tecnicoService;

    public SolicitudWebController(
            SolicitudService solicitudService,
            ClienteService clienteService,
            TecnicoService tecnicoService
    ) {
        this.solicitudService = solicitudService;
        this.clienteService = clienteService;
        this.tecnicoService = tecnicoService;
    }

    @GetMapping
    public String listar(
            @ModelAttribute("filtro") FiltroSolicitudDto filtro,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        try {
            Page<SolicitudDto> pagina = solicitudService.buscarPaginado(
                    filtro,
                    page,
                    SolicitudService.TAMANO_PAGINA_DEFECTO
            );
            model.addAttribute("pagina", pagina);
        } catch (ValidacionNegocioException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
            model.addAttribute("pagina", Page.empty());
        }

        model.addAttribute("paginaActiva", "solicitudes");
        model.addAttribute("tituloPagina", "Solicitudes de Soporte");
        model.addAttribute("estados", EstadoSolicitud.values());
        model.addAttribute("prioridades", Prioridad.values());
        model.addAttribute("clientes", clienteService.listarTodos());
        model.addAttribute("tecnicos", tecnicoService.listarTodos());
        return "solicitudes/lista";
    }

    @GetMapping("/nueva")
    public String mostrarFormularioNueva(Model model) {
        model.addAttribute("solicitudForm", new SolicitudCrearDto());
        prepararCatalogosCreacion(model);
        return "solicitudes/formulario";
    }

    @PostMapping
    public String registrar(
            @Valid @ModelAttribute("solicitudForm") SolicitudCrearDto form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepararCatalogosCreacion(model);
            return "solicitudes/formulario";
        }
        try {
            SolicitudDto creada = solicitudService.registrar(form);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Solicitud " + creada.codigo() + " registrada con costo total S/ " + creada.costoTotal() + ".");
            return "redirect:/solicitudes/" + creada.id();
        } catch (ValidacionNegocioException | RecursoNoEncontradoException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
            prepararCatalogosCreacion(model);
            return "solicitudes/formulario";
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            SolicitudDto solicitud = solicitudService.buscarPorId(id);
            model.addAttribute("paginaActiva", "solicitudes");
            model.addAttribute("tituloPagina", "Detalle " + solicitud.codigo());
            model.addAttribute("solicitud", solicitud);
            model.addAttribute("historial", solicitudService.obtenerHistorial(id));
            model.addAttribute("tecnicosCompatibles",
                    tecnicoService.listarActivosCompatibles(solicitud.tipoServicio()));
            model.addAttribute("todosTecnicos", tecnicoService.listarTodos());
            return "solicitudes/detalle";
        } catch (RecursoNoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/solicitudes";
        }
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            SolicitudDto solicitud = solicitudService.buscarPorId(id);
            if (solicitud.esTerminal()) {
                redirectAttributes.addFlashAttribute("mensajeError",
                        "Las solicitudes en estado " + solicitud.estado() + " no pueden editarse.");
                return "redirect:/solicitudes/" + id;
            }
            SolicitudEditarDto form = new SolicitudEditarDto();
            form.setTipoServicio(solicitud.tipoServicio());
            form.setCantidadEquipos(solicitud.cantidadEquipos());
            form.setPrioridad(solicitud.prioridad());
            form.setDescripcion(solicitud.descripcion());
            form.setVersion(solicitud.version());

            model.addAttribute("paginaActiva", "solicitudes");
            model.addAttribute("tituloPagina", "Editar " + solicitud.codigo());
            model.addAttribute("solicitud", solicitud);
            model.addAttribute("editarForm", form);
            model.addAttribute("tiposServicio", TipoServicio.values());
            model.addAttribute("prioridades", Prioridad.values());
            return "solicitudes/editar";
        } catch (RecursoNoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/solicitudes";
        }
    }

    @PostMapping("/{id}/editar")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("editarForm") SolicitudEditarDto form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("paginaActiva", "solicitudes");
            model.addAttribute("tituloPagina", "Editar Solicitud");
            model.addAttribute("solicitud", solicitudService.buscarPorId(id));
            model.addAttribute("tiposServicio", TipoServicio.values());
            model.addAttribute("prioridades", Prioridad.values());
            return "solicitudes/editar";
        }
        try {
            SolicitudDto actualizada = solicitudService.editar(id, form);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Solicitud " + actualizada.codigo() + " actualizada. Nuevo total: S/ " + actualizada.costoTotal() + ".");
            return "redirect:/solicitudes/" + id;
        } catch (ConflictoNegocioException | ValidacionNegocioException | ObjectOptimisticLockingFailureException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/solicitudes/" + id;
        }
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(
            @PathVariable Long id,
            @ModelAttribute CambioEstadoDto dto,
            RedirectAttributes redirectAttributes
    ) {
        try {
            SolicitudDto actualizada = solicitudService.cambiarEstado(id, dto);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Estado actualizado correctamente a " + actualizada.estado().getEtiqueta()
                            + " (versión " + actualizada.version() + ").");
        } catch (TransicionNoPermitidaException
                 | ConflictoNegocioException
                 | ValidacionNegocioException
                 | RecursoNoEncontradoException
                 | ObjectOptimisticLockingFailureException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/solicitudes/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            solicitudService.eliminar(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Solicitud eliminada correctamente.");
            return "redirect:/solicitudes";
        } catch (ConflictoNegocioException | RecursoNoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/solicitudes/" + id;
        }
    }

    private void prepararCatalogosCreacion(Model model) {
        model.addAttribute("paginaActiva", "nueva-solicitud");
        model.addAttribute("tituloPagina", "Registrar Solicitud");
        model.addAttribute("clientes", clienteService.listarTodos());
        model.addAttribute("tiposServicio", TipoServicio.values());
        model.addAttribute("prioridades", Prioridad.values());
    }
}
