package com.example.devnunes.apirestcliente.domain.repository;

import com.example.devnunes.apirestcliente.domain.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository {

    List<Cliente> findAll();

    Optional<Cliente> findById(Long id);

    Cliente save(Cliente cliente);

    void deleteById(Long id);
}
