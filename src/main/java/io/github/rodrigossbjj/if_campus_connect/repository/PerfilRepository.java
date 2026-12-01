package io.github.rodrigossbjj.if_campus_connect.repository;

import io.github.rodrigossbjj.if_campus_connect.model.Perfil;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {

    Optional<Perfil> findByNome(String nome);
}

