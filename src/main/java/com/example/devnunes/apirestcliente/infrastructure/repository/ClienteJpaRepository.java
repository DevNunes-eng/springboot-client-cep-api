package com.example.devnunes.apirestcliente.infrastructure.repository;

import com.example.devnunes.apirestcliente.entity.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteJpaRepository extends JpaRepository<ClienteEntity, Long> {
}
