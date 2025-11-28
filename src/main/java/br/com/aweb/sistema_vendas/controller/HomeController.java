package br.com.aweb.sistema_vendas.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class HomeController {

    @GetMapping("/")
    public ModelAndView home(Authentication authentication) {
        ModelAndView mv = new ModelAndView("home");
        if (authentication != null) {
            mv.addObject("usuario", authentication.getName());
            mv.addObject("roles", authentication.getAuthorities());
        }
        return mv;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/acesso-negado")
    public String acessoNegado() {
        return "acesso-negado";
    }
}
