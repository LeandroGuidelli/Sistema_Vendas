package br.com.aweb.sistema_vendas.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.com.aweb.sistema_vendas.model.Usuario;
import br.com.aweb.sistema_vendas.service.UsuarioService;

@Controller
@RequestMapping("/perfil")
public class PerfilController {

    @Autowired
    private UsuarioService usuarioService;

    // Ver perfil
    @GetMapping
    public ModelAndView verPerfil(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = usuarioService.buscarPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        return new ModelAndView("perfil/view", Map.of("usuario", usuario));
    }

    // Formulário de edição do perfil
    @GetMapping("/editar")
    public ModelAndView editarPerfil(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = usuarioService.buscarPorEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        
        return new ModelAndView("perfil/form", Map.of("usuario", usuario));
    }

    // Salvar alterações do perfil
    @PostMapping("/editar")
    public String salvarPerfil(Authentication authentication,
                               @RequestParam String nome,
                               @RequestParam String email,
                               @RequestParam(required = false) String senhaAtual,
                               @RequestParam(required = false) String novaSenha,
                               @RequestParam(required = false) String confirmarSenha,
                               RedirectAttributes redirectAttributes) {
        
        String emailLogado = authentication.getName();
        Usuario usuarioLogado = usuarioService.buscarPorEmail(emailLogado)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        try {
            // Atualiza nome e email
            usuarioLogado.setNome(nome);
            usuarioLogado.setEmail(email);

            // Verifica se quer alterar a senha
            boolean alterarSenha = novaSenha != null && !novaSenha.isEmpty();
            
            if (alterarSenha) {
                // Valida se as senhas conferem
                if (!novaSenha.equals(confirmarSenha)) {
                    redirectAttributes.addFlashAttribute("erro", "A nova senha e a confirmação não conferem.");
                    return "redirect:/perfil/editar";
                }
                
                // Valida tamanho mínimo
                if (novaSenha.length() < 6) {
                    redirectAttributes.addFlashAttribute("erro", "A nova senha deve ter no mínimo 6 caracteres.");
                    return "redirect:/perfil/editar";
                }
                
                usuarioLogado.setSenha(novaSenha);
            }

            usuarioService.atualizar(usuarioLogado.getId(), usuarioLogado, alterarSenha);
            
            redirectAttributes.addFlashAttribute("mensagem", "Perfil atualizado com sucesso!");
            
            // Se alterou o email, precisa fazer logout
            if (!emailLogado.equals(email)) {
                redirectAttributes.addFlashAttribute("mensagem", "Perfil atualizado! Faça login novamente com o novo e-mail.");
                return "redirect:/logout";
            }
            
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/perfil/editar";
        }

        return "redirect:/perfil";
    }
}
