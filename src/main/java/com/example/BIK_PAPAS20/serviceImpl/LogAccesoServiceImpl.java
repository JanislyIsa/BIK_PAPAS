package com.example.BIK_PAPAS20.serviceImpl;

import com.example.BIK_PAPAS20.modelo.LogAcceso;
import com.example.BIK_PAPAS20.modelo.Usuario;
import com.example.BIK_PAPAS20.repository.LogAccesoRepository;
import com.example.BIK_PAPAS20.service.LogAccesoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LogAccesoServiceImpl implements LogAccesoService {

    private static final Logger log = LoggerFactory.getLogger(LogAccesoServiceImpl.class);
    private final LogAccesoRepository logAccesoRepository;

    public LogAccesoServiceImpl(LogAccesoRepository logAccesoRepository) {
        this.logAccesoRepository = logAccesoRepository;
    }

    @Override
    @Transactional
    public void registrarExito(String username, Usuario usuario, String ip) {
        try {
            LogAcceso entrada = new LogAcceso();
            entrada.setUsernameIntento(username);
            entrada.setExitosoBoolean(true);   // usa Integer 1
            entrada.setFechaHora(LocalDateTime.now());
            entrada.setIpOrigen(ip);
            entrada.setUsuario(usuario);
            logAccesoRepository.save(entrada);
        } catch (Exception e) {
            log.error("No se pudo guardar log de acceso exitoso para '{}': {}", username, e.getMessage());
        }
    }

    @Override
    @Transactional
    public void registrarFallo(String username, String motivo, String ip) {
        try {
            LogAcceso entrada = new LogAcceso();
            entrada.setUsernameIntento(username);
            entrada.setExitosoBoolean(false);  // usa Integer 0
            entrada.setFechaHora(LocalDateTime.now());
            entrada.setIpOrigen(ip);
            entrada.setMotivoFallo(motivo);
            logAccesoRepository.save(entrada);
        } catch (Exception e) {
            log.error("No se pudo guardar log de acceso fallido para '{}': {}", username, e.getMessage());
        }
    }
}