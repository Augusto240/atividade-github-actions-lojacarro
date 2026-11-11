package br.org.edu.ifrn.lojacarro.dto;

import br.org.edu.ifrn.lojacarro.model.Perfil;
import br.org.edu.ifrn.lojacarro.model.Usuario;

public record UsuarioResponse(Long id, String nome, String email, String telefone, Perfil perfil) {

    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getTelefone(), usuario.getPerfil());
    }
}
