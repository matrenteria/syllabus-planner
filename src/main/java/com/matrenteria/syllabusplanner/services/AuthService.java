package com.matrenteria.syllabusplanner.services;

import com.matrenteria.syllabusplanner.dto.AuthResponse;
import com.matrenteria.syllabusplanner.dto.LoginRequest;
import com.matrenteria.syllabusplanner.dto.RegistroRequest;
import com.matrenteria.syllabusplanner.entities.RolUsuario;
import com.matrenteria.syllabusplanner.entities.Usuario;
import com.matrenteria.syllabusplanner.repositories.UsuarioRepository;
import com.matrenteria.syllabusplanner.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            AuthenticationManager authenticationManager) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse registrar(RegistroRequest solicitud) {
        String correoNormalizado = solicitud.correo().trim().toLowerCase();

        if (usuarioRepository.existsByCorreo(correoNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un usuario registrado con el correo: " + correoNormalizado
            );
        }

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(solicitud.nombreCompleto().trim());
        usuario.setCorreo(correoNormalizado);
        usuario.setContrasena(passwordEncoder.encode(solicitud.contrasena()));
        usuario.setRol(RolUsuario.ESTUDIANTE);

        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        String token = jwtUtil.generarToken(usuarioGuardado);

        return new AuthResponse(
                token,
                "Bearer",
                usuarioGuardado.getCorreo(),
                usuarioGuardado.getNombreCompleto(),
                usuarioGuardado.getRol()
        );
    }

    public AuthResponse iniciarSesion(LoginRequest solicitud) {
        String correoNormalizado = solicitud.correo().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(correoNormalizado, solicitud.contrasena())
        );

        Usuario usuario = usuarioRepository.findByCorreo(correoNormalizado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciales inválidas"
                ));

        String token = jwtUtil.generarToken(usuario);

        return new AuthResponse(
                token,
                "Bearer",
                usuario.getCorreo(),
                usuario.getNombreCompleto(),
                usuario.getRol()
        );
    }
}