package br.com.aweb.sistema_vendas.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.com.aweb.sistema_vendas.model.Usuario;
import br.com.aweb.sistema_vendas.service.UsuarioService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    // Listar usuários
    @GetMapping
    public ModelAndView list() {
        return new ModelAndView("usuario/list", Map.of(
            "usuarios", usuarioService.listarTodos(),
            "roles", usuarioService.listarTodasRoles()
        ));
    }

    // Formulário de cadastro
    @GetMapping("/novo")
    public ModelAndView create() {
        return new ModelAndView("usuario/form", Map.of(
            "usuario", new Usuario(),
            "roles", usuarioService.listarTodasRoles(),
            "isNovo", true
        ));
    }

    // Salvar usuário
    @PostMapping("/novo")
    public String create(@Valid Usuario usuario, BindingResult result,
                        @RequestParam(required = false) String roleSelecionada,
                        RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "usuario/form";
        }

        try {
            if (roleSelecionada != null && !roleSelecionada.isEmpty()) {
                usuarioService.salvarComRole(usuario, roleSelecionada);
            } else {
                usuarioService.salvarComRole(usuario, "USER");
            }
            redirectAttributes.addFlashAttribute("mensagem", "Usuário cadastrado com sucesso!");
        } catch (IllegalArgumentException e) {
            result.rejectValue("email", "error.usuario", e.getMessage());
            return "usuario/form";
        }

        return "redirect:/usuarios";
    }

    // Formulário de edição
    @GetMapping("/edit/{id}")
    public ModelAndView edit(@PathVariable Long id) {
        var optionalUsuario = usuarioService.buscarPorId(id);
        if (optionalUsuario.isPresent()) {
            return new ModelAndView("usuario/form", Map.of(
                "usuario", optionalUsuario.get(),
                "roles", usuarioService.listarTodasRoles(),
                "isNovo", false
            ));
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    // Atualizar usuário
    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id, @Valid Usuario usuario, BindingResult result,
                      @RequestParam(required = false) String novaSenha,
                      RedirectAttributes redirectAttributes) {
        
        // Remove erro de validação da senha se não for alterar
        if (novaSenha == null || novaSenha.isEmpty()) {
            result.getFieldErrors().stream()
                .filter(error -> "senha".equals(error.getField()))
                .findFirst()
                .ifPresent(error -> {
                    // Ignora erro de senha se não estiver alterando
                });
        }
        
        if (result.hasErrors() && !(result.getFieldErrorCount() == 1 && result.hasFieldErrors("senha"))) {
            return "usuario/form";
        }

        try {
            boolean alterarSenha = novaSenha != null && !novaSenha.isEmpty();
            if (alterarSenha) {
                usuario.setSenha(novaSenha);
            }
            usuarioService.atualizar(id, usuario, alterarSenha);
            redirectAttributes.addFlashAttribute("mensagem", "Usuário atualizado com sucesso!");
        } catch (IllegalArgumentException e) {
            result.rejectValue("email", "error.usuario", e.getMessage());
            return "usuario/form";
        }

        return "redirect:/usuarios";
    }

    // Excluir usuário
    @GetMapping("/delete/{id}")
    public ModelAndView delete(@PathVariable Long id) {
        var optionalUsuario = usuarioService.buscarPorId(id);
        if (optionalUsuario.isPresent()) {
            return new ModelAndView("usuario/delete", Map.of("usuario", optionalUsuario.get()));
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        usuarioService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagem", "Usuário excluído com sucesso!");
        return "redirect:/usuarios";
    }

    // Adicionar role ao usuário
    @PostMapping("/{id}/add-role")
    public String adicionarRole(@PathVariable Long id, 
                                @RequestParam String roleNome,
                                RedirectAttributes redirectAttributes) {
        try {
            usuarioService.adicionarRole(id, roleNome);
            redirectAttributes.addFlashAttribute("mensagem", "Role adicionada com sucesso!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    // Remover role do usuário
    @PostMapping("/{id}/remove-role")
    public String removerRole(@PathVariable Long id, 
                              @RequestParam String roleNome,
                              RedirectAttributes redirectAttributes) {
        try {
            usuarioService.removerRole(id, roleNome);
            redirectAttributes.addFlashAttribute("mensagem", "Role removida com sucesso!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}
