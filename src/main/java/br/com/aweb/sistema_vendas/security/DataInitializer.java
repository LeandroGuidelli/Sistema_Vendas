package br.com.aweb.sistema_vendas.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import br.com.aweb.sistema_vendas.model.Role;
import br.com.aweb.sistema_vendas.model.Usuario;
import br.com.aweb.sistema_vendas.repository.RoleRepository;
import br.com.aweb.sistema_vendas.repository.UsuarioRepository;
import br.com.aweb.sistema_vendas.service.UsuarioService;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Override
    public void run(String... args) throws Exception {
        // Cria as roles padrão se não existirem
        criarRoleSeNaoExistir("ADMIN");
        criarRoleSeNaoExistir("USER");

        // Cria um usuário admin padrão se não existir
        criarUsuarioAdminSeNaoExistir();
    }

    private void criarRoleSeNaoExistir(String nome) {
        if (!roleRepository.existsByNome(nome)) {
            roleRepository.save(new Role(nome));
            System.out.println("Role '" + nome + "' criada com sucesso!");
        }
    }

    private void criarUsuarioAdminSeNaoExistir() {
        String emailAdmin = "admin@sistema.com";
        
        if (!usuarioRepository.existsByEmail(emailAdmin)) {
            Usuario admin = new Usuario();
            admin.setNome("Administrador");
            admin.setEmail(emailAdmin);
            admin.setSenha("admin123"); // Será criptografada pelo serviço
            admin.setAtivo(true);
            
            usuarioService.salvarComRole(admin, "ADMIN");
            
            System.out.println("======================================");
            System.out.println("Usuário ADMIN criado com sucesso!");
            System.out.println("E-mail: admin@sistema.com");
            System.out.println("Senha: admin123");
            System.out.println("======================================");
        }
    }
}
