package com.upsjb.soporte.ej03_web.controller;

import com.upsjb.soporte.ej03_web.dto.TecnicoDto;
import com.upsjb.soporte.ej03_web.dto.TecnicoFormDto;
import com.upsjb.soporte.ej03_web.entity.EspecialidadTecnico;
import com.upsjb.soporte.ej03_web.exception.ConflictoNegocioException;
import com.upsjb.soporte.ej03_web.exception.RecursoNoEncontradoException;
import com.upsjb.soporte.ej03_web.service.TecnicoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tecnicos")
public class TecnicoWebController {

    private final TecnicoService tecnicoService;

    public TecnicoWebController(TecnicoService tecnicoService) {
        this.tecnicoService = tecnicoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("paginaActiva", "tecnicos");
        model.addAttribute("tituloPagina", "Gestión de Técnicos");
        model.addAttribute("tecnicos", tecnicoService.listarTodos());
        return "tecnicos/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("tecnicoForm", new TecnicoFormDto());
        prepararFormulario(model, false, null);
        return "tecnicos/formulario";
    }

    @PostMapping
    public String crear(
            @Valid @ModelAttribute("tecnicoForm") TecnicoFormDto form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepararFormulario(model, false, null);
            return "tecnicos/formulario";
        }
        TecnicoDto creado = tecnicoService.crear(form);
        redirectAttributes.addFlashAttribute("mensajeExito",
                "Técnico '" + creado.nombre() + "' registrado correctamente.");
        return "redirect:/tecnicos";
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            TecnicoDto tecnico = tecnicoService.buscarPorId(id);
            TecnicoFormDto form = new TecnicoFormDto(
                    tecnico.nombre(),
                    tecnico.especialidad(),
                    tecnico.activo()
            );
            model.addAttribute("tecnicoForm", form);
            prepararFormulario(model, true, id);
            return "tecnicos/formulario";
        } catch (RecursoNoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/tecnicos";
        }
    }

    @PostMapping("/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("tecnicoForm") TecnicoFormDto form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepararFormulario(model, true, id);
            return "tecnicos/formulario";
        }
        try {
            TecnicoDto actualizado = tecnicoService.actualizar(id, form);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Técnico '" + actualizado.nombre() + "' actualizado correctamente.");
            return "redirect:/tecnicos";
        } catch (RecursoNoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/tecnicos";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            tecnicoService.eliminar(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Técnico eliminado correctamente.");
        } catch (ConflictoNegocioException | RecursoNoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/tecnicos";
    }

    private void prepararFormulario(Model model, boolean modoEdicion, Long tecnicoId) {
        model.addAttribute("paginaActiva", "tecnicos");
        model.addAttribute("tituloPagina", modoEdicion ? "Editar Técnico" : "Nuevo Técnico");
        model.addAttribute("especialidades", EspecialidadTecnico.values());
        model.addAttribute("modoEdicion", modoEdicion);
        model.addAttribute("tecnicoId", tecnicoId);
    }
}
