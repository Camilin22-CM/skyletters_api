package com.sena.skyletters.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sena.skyletters.model.usuarioModel;

@Repository
public interface usuarioRepository extends JpaRepository<usuarioModel, Integer> {

    List<usuarioModel> findByEstadoUsuario(Boolean estadoUsuario);
    
    boolean existsByCorreoUsuario(String correoUsuario);
}
