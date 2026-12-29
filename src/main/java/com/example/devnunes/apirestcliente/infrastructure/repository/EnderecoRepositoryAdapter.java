package com.example.devnunes.apirestcliente.infrastructure.repository;

import com.example.devnunes.apirestcliente.application.mapper.ClienteMapper;
import com.example.devnunes.apirestcliente.domain.model.Endereco;
import com.example.devnunes.apirestcliente.domain.repository.EnderecoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EnderecoRepositoryAdapter implements EnderecoRepository {

    private final EnderecoJpaRepository jpaRepository;
    private final ClienteMapper mapper;

    @Override
    public Optional<Endereco> findByCep(String cep) {
        return jpaRepository.findById(cep)
                .map(mapper::toDomain);
    }

    @Override
    public Endereco save(Endereco endereco) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(endereco)));
    }
}
