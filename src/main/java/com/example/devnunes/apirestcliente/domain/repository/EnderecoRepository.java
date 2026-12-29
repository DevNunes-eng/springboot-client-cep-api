package com.example.devnunes.apirestcliente.domain.repository;

import com.example.devnunes.apirestcliente.domain.model.Endereco;

import java.util.Optional;

public interface EnderecoRepository {

    Optional<Endereco> findByCep(String cep);

    Endereco save(Endereco endereco);
}
