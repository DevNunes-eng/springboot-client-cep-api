package com.example.devnunes.apirestcliente.infrastructure.repository;

import com.example.devnunes.apirestcliente.entity.EnderecoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnderecoJpaRepository extends JpaRepository<EnderecoEntity, String> {
}
