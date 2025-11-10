package com.sena.skyletters.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sena.skyletters.model.usuarioModel;
import com.sena.skyletters.repository.usuarioRepository;

@RestController
@RequestMapping("/usuarios")
public class usuarioController {

    @Autowired
    private usuarioRepository usuarioRepository;

    // CREATE - Crear un nuevo usuario
    @PostMapping("/")
    public ResponseEntity<?> crearUsuario(@RequestBody usuarioModel usuario) {
        try {
            // Validar que el correo no esté duplicado
            if (usuarioRepository.existsByCorreoUsuario(usuario.getCorreoUsuario())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("El correo " + usuario.getCorreoUsuario() + " ya está registrado");
            }
            
            // Si no se especifica el estado, establecerlo como activo por defecto
            if (usuario.getEstadoUsuario() == null) {
                usuario.setEstadoUsuario(true);
            }
            
            usuarioModel usuarioGuardado = usuarioRepository.save(usuario);
            return ResponseEntity.status(HttpStatus.CREATED).body(usuarioGuardado);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error al crear usuario: " + e.getMessage());
        }
    }

    // READ - Obtener todos los usuarios
    @GetMapping("/")
    public ResponseEntity<List<usuarioModel>> obtenerTodosLosUsuarios() {
        List<usuarioModel> usuarios = usuarioRepository.findAll();
        return ResponseEntity.ok(usuarios);
    }

    // READ - Obtener un usuario por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerUsuarioPorId(@PathVariable Integer id) {
        Optional<usuarioModel> usuario = usuarioRepository.findById(id);
        
        if (usuario.isPresent()) {
            return ResponseEntity.ok(usuario.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Usuario con ID " + id + " no encontrado");
        }
    }

    // READ - Obtener usuarios por estado
    @GetMapping("/estado")
    public ResponseEntity<List<usuarioModel>> obtenerUsuariosPorEstado(@RequestParam Boolean estado) {
        List<usuarioModel> usuarios = usuarioRepository.findByEstadoUsuario(estado);
        return ResponseEntity.ok(usuarios);
    }

    // UPDATE - Actualizar un usuario existente
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarUsuario(@PathVariable Integer id, @RequestBody usuarioModel usuarioActualizado) {
        try {
            Optional<usuarioModel> usuarioExistente = usuarioRepository.findById(id);
            
            if (usuarioExistente.isPresent()) {
                usuarioModel usuario = usuarioExistente.get();
                
                // Validar que si se cambia el correo, no esté duplicado
                if (!usuario.getCorreoUsuario().equals(usuarioActualizado.getCorreoUsuario())) {
                    if (usuarioRepository.existsByCorreoUsuario(usuarioActualizado.getCorreoUsuario())) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                            .body("El correo " + usuarioActualizado.getCorreoUsuario() + " ya está registrado");
                    }
                }
                
                // Actualizar los campos
                usuario.setNombreUsuario(usuarioActualizado.getNombreUsuario());
                usuario.setCorreoUsuario(usuarioActualizado.getCorreoUsuario());
                usuario.setContrasenaUsuario(usuarioActualizado.getContrasenaUsuario());
                usuario.setRolUsuario(usuarioActualizado.getRolUsuario());
                
                // Solo actualizar estado si se proporciona
                if (usuarioActualizado.getEstadoUsuario() != null) {
                    usuario.setEstadoUsuario(usuarioActualizado.getEstadoUsuario());
                }
                
                usuarioModel usuarioGuardado = usuarioRepository.save(usuario);
                return ResponseEntity.ok(usuarioGuardado);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Usuario con ID " + id + " no encontrado");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error al actualizar usuario: " + e.getMessage());
        }
    }

    // DELETE - Eliminar un usuario por ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Integer id) {
        try {
            Optional<usuarioModel> usuario = usuarioRepository.findById(id);
            
            if (usuario.isPresent()) {
                usuarioRepository.deleteById(id);
                return ResponseEntity.ok("Usuario con ID " + id + " eliminado correctamente");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Usuario con ID " + id + " no encontrado");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error al eliminar usuario: " + e.getMessage());
        }
    }

}
