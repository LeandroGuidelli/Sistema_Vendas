package br.com.aweb.sistema_vendas.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.com.aweb.sistema_vendas.model.Role;
import br.com.aweb.sistema_vendas.model.Usuario;
import br.com.aweb.sistema_vendas.repository.RoleRepository;
import br.com.aweb.sistema_vendas.repository.UsuarioRepository;
import jakarta.transaction.Transactional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // CREATE
    @Transactional
    public Usuario salvar(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }
        
        // Criptografa a senha antes de salvar
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario salvarComRole(Usuario usuario, String roleNome) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }
        
        // Criptografa a senha antes de salvar
        usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        
        // Busca ou cria a role
        Role role = roleRepository.findByNome(roleNome)
                .orElseGet(() -> roleRepository.save(new Role(roleNome)));
        
        usuario.adicionarRole(role);
        
        return usuarioRepository.save(usuario);
    }

    // READ
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    // UPDATE
    @Transactional
    public Usuario atualizar(Long id, Usuario usuarioAtualizado, boolean alterarSenha) {
        Optional<Usuario> optionalUsuario = usuarioRepository.findById(id);
        if (!optionalUsuario.isPresent()) {
            throw new IllegalArgumentException("Usuário não encontrado.");
        }

        Usuario usuarioExistente = optionalUsuario.get();

        // Valida e-mail se alterado
        if (!usuarioExistente.getEmail().equals(usuarioAtualizado.getEmail())) {
            if (usuarioRepository.existsByEmail(usuarioAtualizado.getEmail())) {
                throw new IllegalArgumentException("E-mail já cadastrado.");
            }
        }

        // Atualiza os campos
        usuarioExistente.setNome(usuarioAtualizado.getNome());
        usuarioExistente.setEmail(usuarioAtualizado.getEmail());
        usuarioExistente.setAtivo(usuarioAtualizado.isAtivo());
        
        // Apenas atualiza a senha se for informada
        if (alterarSenha && usuarioAtualizado.getSenha() != null && !usuarioAtualizado.getSenha().isEmpty()) {
            usuarioExistente.setSenha(passwordEncoder.encode(usuarioAtualizado.getSenha()));
        }

        return usuarioRepository.save(usuarioExistente);
    }

    @Transactional
    public void adicionarRole(Long usuarioId, String roleNome) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
        
        Role role = roleRepository.findByNome(roleNome)
                .orElseGet(() -> roleRepository.save(new Role(roleNome)));
        
        usuario.adicionarRole(role);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void removerRole(Long usuarioId, String roleNome) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
        
        roleRepository.findByNome(roleNome).ifPresent(usuario::removerRole);
        
        usuarioRepository.save(usuario);
    }

    // DELETE
    @Transactional
    public void excluir(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new IllegalArgumentException("Usuário não encontrado.");
        }
        usuarioRepository.deleteById(id);
    }

    // Métodos auxiliares para Roles
    public List<Role> listarTodasRoles() {
        return roleRepository.findAll();
    }

    @Transactional
    public Role criarRole(String nome) {
        if (roleRepository.existsByNome(nome)) {
            throw new IllegalArgumentException("Role já existe.");
        }
        return roleRepository.save(new Role(nome));
    }
}
