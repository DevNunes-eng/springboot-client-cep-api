package com.example.devnunes.apirestcliente.infrastructure.client;

import com.example.devnunes.apirestcliente.application.mapper.ClienteMapper;
import com.example.devnunes.apirestcliente.domain.model.Endereco;
import com.example.devnunes.apirestcliente.domain.service.ViaCepService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ViaCepClientAdapter implements ViaCepService {

    private final ViaCepFeignClient viaCepFeignClient;
    private final ClienteMapper mapper;

    @Override
    public Endereco consultarCep(String cep) {
        return mapper.toDomain(viaCepFeignClient.consultarCep(cep));
    }
}
