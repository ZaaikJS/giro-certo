package br.com.girocerto.domain;

public record Usuario(
        Long id,
        String nome,
        String nomeUsuario,
        String senhaHash,
        String perfil,
        boolean ativo) {
}
