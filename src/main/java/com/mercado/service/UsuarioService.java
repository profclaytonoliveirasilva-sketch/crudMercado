package com.mercado.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.mercado.model.*;
import com.mercado.repository.*;

public class UsuarioService {

	@Autowired
	private UsuarioRepository usuarioRepository;
	@Autowired
	private ClienteRepository clienteRepository;
	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	
	@Transactional
	public Usuario registrar(Cliente cliente, String role) {
		if(usuarioRepository.findByEmail(cliente.getEmail()).isPresent()) {
			throw new RuntimeException("Este e-mail já está cadastrado no sistema");
		}
		cliente.setCpf(apenasNumeros(cliente.getCpf()));
		cliente.setCep(apenasNumeros(cliente.getCep()));
		
		String senhaCripto = passwordEncoder.encode(cliente.getSenha());
		
		if("CLIENTE".equals(role)) {
			cliente.setSenha(senhaCripto);
			cliente.setRole("CLIENTE");
			return clienteRepository.save(cliente);
		}else {
			Usuario admin = new Usuario();
			admin.setEmail(cliente.getEmail());
			admin.setSenha(senhaCripto);
			admin.setRole("ADMIN");
			return usuarioRepository.save(admin);
		}
	}
	private String apenasNumeros(String valor) {
        if (valor == null) return null;
        return valor.replaceAll("\\D", ""); 
    }

    @Transactional
    public String gerarTokenRecuperacao(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("E-mail não encontrado"));
        
        String token = UUID.randomUUID().toString();
        usuario.setResetToken(token);
        usuarioRepository.save(usuario);
        return token;
    }
}











