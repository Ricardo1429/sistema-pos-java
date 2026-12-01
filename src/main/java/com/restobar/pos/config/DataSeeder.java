package com.restobar.pos.config;

import com.restobar.pos.model.EstadoMesa;
import com.restobar.pos.model.Mesa;
import com.restobar.pos.model.Rol;
import com.restobar.pos.model.Usuario;
import com.restobar.pos.model.ZonaMesa;
import com.restobar.pos.repository.MesaRepository;
import com.restobar.pos.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final MesaRepository mesaRepository;
    private final PasswordEncoder passwordEncoder;
    private final String seedPassword;

    public DataSeeder(UsuarioRepository usuarioRepository,
                      MesaRepository mesaRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.seed.password}") String seedPassword) {
        this.usuarioRepository = usuarioRepository;
        this.mesaRepository = mesaRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedPassword = seedPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        String password = passwordEncoder.encode(seedPassword);

        List<Usuario> usuarios = List.of(
                nuevoUsuario("Administrador", "admin", password, Rol.ADMIN),
                nuevoUsuario("Juan Mesero", "mesero1", password, Rol.MESERO),
                nuevoUsuario("Ana Cocina", "cocina1", password, Rol.COCINERO_BARMAN),
                nuevoUsuario("Carlos Cajero", "cajero1", password, Rol.CAJERO),
                nuevoUsuario("Marta Supervisora", "supervisor1", password, Rol.SUPERVISOR));

        List<Mesa> mesas = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            ZonaMesa zona = i <= 6 ? ZonaMesa.SALON : i <= 10 ? ZonaMesa.TERRAZA : ZonaMesa.BARRA;
            int capacidad = i <= 3 ? 2 : i <= 8 ? 4 : 6;
            mesas.add(nuevaMesa(String.valueOf(i), zona, capacidad));
        }

        usuarioRepository.saveAll(usuarios);
        mesaRepository.saveAll(mesas);
    }

    private Usuario nuevoUsuario(String nombre, String username, String password, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setUsername(username);
        usuario.setPassword(password);
        usuario.setRol(rol);
        usuario.setActivo(true);
        return usuario;
    }

    private Mesa nuevaMesa(String numero, ZonaMesa zona, int capacidad) {
        Mesa mesa = new Mesa();
        mesa.setNumero(numero);
        mesa.setZona(zona);
        mesa.setCapacidad(capacidad);
        mesa.setEstado(EstadoMesa.DISPONIBLE);
        return mesa;
    }
}
