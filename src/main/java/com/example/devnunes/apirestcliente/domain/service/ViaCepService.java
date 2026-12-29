package com.example.devnunes.apirestcliente.domain.service;

import com.example.devnunes.apirestcliente.domain.model.Endereco;

public interface ViaCepService {

    Endereco consultarCep(String cep);
}
