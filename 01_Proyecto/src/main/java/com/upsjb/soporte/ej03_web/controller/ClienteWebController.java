package com.upsjb.soporte.ej03_web.controller;

import com.upsjb.soporte.ej03_web.dto.ClienteDto;
import com.upsjb.soporte.ej03_web.dto.ClienteFormDto;
import com.upsjb.soporte.ej03_web.entity.TipoCliente;
import com.upsjb.soporte.ej03_web.exception.ConflictoNegocioException;
import com.upsjb.soporte.ej03_web.exception.RecursoNoEncontradoException;
import com.upsjb.soporte.ej03_web.service.ClienteService;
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
@RequestMapping("/clientes")
public class ClienteWebController {

    private final ClienteService clienteService;

    public ClienteWebController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("paginaActiva", "clientes");
        model.addAttribute("tituloPagina", "Gestión de Clientes");
        model.addAttribute("clientes", clienteService.listarTodos());
        return "clientes/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("paginaActiva", "clientes");
        model.addAttribute("tituloPagina", "Nuevo Cliente");
        model.addAttribute("clienteForm", new ClienteFormDto());
        model.addAttribute("tiposCliente", TipoCliente.values());
        model.addAttribute("modoEdicion", false);
        return "clientes/formulario";
    }

    @PostMapping
    public String crear(
            @Valid @ModelAttribute("clienteForm") ClienteFormDto form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepararFormulario(model, false, null);
            return "clientes/formulario";
        }
        try {
            ClienteDto creado = clienteService.crear(form);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Cliente '" + creado.nombre() + "' registrado correctamente.");
            return "redirect:/clientes";
        } catch (ConflictoNegocioException ex) {
            bindingResult.rejectValue("documento", "duplicado", ex.getMessage());
            prepararFormulario(model, false, null);
            return "clientes/formulario";
        }
    }

    @GetMapping("/{id}/editar")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            ClienteDto cliente = clienteService.buscarPorId(id);
            ClienteFormDto form = new ClienteFormDto(
                    cliente.nombre(),
                    cliente.documento(),
                    cliente.correo(),
                    cliente.tipo()
            );
            model.addAttribute("clienteForm", form);
            prepararFormulario(model, true, id);
            return "clientes/formulario";
        } catch (RecursoNoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/clientes";
        }
    }

    @PostMapping("/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("clienteForm") ClienteFormDto form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepararFormulario(model, true, id);
            return "clientes/formulario";
        }
        try {
            ClienteDto actualizado = clienteService.actualizar(id, form);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Cliente '" + actualizado.nombre() + "' actualizado correctamente.");
            return "redirect:/clientes";
        } catch (ConflictoNegocioException ex) {
            bindingResult.rejectValue("documento", "duplicado", ex.getMessage());
            prepararFormulario(model, true, id);
            return "clientes/formulario";
        } catch (RecursoNoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/clientes";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clienteService.eliminar(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Cliente eliminado correctamente.");
        } catch (ConflictoNegocioException | RecursoNoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/clientes";
    }

    private void prepararFormulario(Model model, boolean modoEdicion, Long clienteId) {
        model.addAttribute("paginaActiva", "clientes");
        model.addAttribute("tituloPagina", modoEdicion ? "Editar Cliente" : "Nuevo Cliente");
        model.addAttribute("tiposCliente", TipoCliente.values());
        model.addAttribute("modoEdicion", modoEdicion);
        model.addAttribute("clienteId", clienteId);
    }
}
