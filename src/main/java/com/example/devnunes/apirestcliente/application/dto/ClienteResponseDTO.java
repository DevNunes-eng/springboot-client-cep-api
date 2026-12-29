package com.example.devnunes.apirestcliente.application.dto;

public record ClienteResponseDTO(
        Long id,
        String nome,
        EnderecoDTO endereco
) {
}
