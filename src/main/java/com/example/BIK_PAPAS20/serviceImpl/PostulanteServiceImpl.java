package com.example.BIK_PAPAS20.serviceImpl;

import com.example.BIK_PAPAS20.dto.PostulanteResumen;
import com.example.BIK_PAPAS20.modelo.Evaluacion;
import com.example.BIK_PAPAS20.modelo.EstadoEvaluacion;
import com.example.BIK_PAPAS20.modelo.Persona;
import com.example.BIK_PAPAS20.modelo.Postulante;
import com.example.BIK_PAPAS20.repository.EstadoEvaluacionRepository;
import com.example.BIK_PAPAS20.repository.EvaluacionRepository;
import com.example.BIK_PAPAS20.repository.PersonaRepository;
import com.example.BIK_PAPAS20.repository.PostulanteRepository;
import com.example.BIK_PAPAS20.service.PostulanteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PostulanteServiceImpl implements PostulanteService {

    private final PostulanteRepository postulanteRepository;
    private final PersonaRepository personaRepository;
    private final EvaluacionRepository evaluacionRepository;
    private final EstadoEvaluacionRepository estadoEvaluacionRepository;

    public PostulanteServiceImpl(PostulanteRepository postulanteRepository,
                                  PersonaRepository personaRepository,
                                  EvaluacionRepository evaluacionRepository,
                                  EstadoEvaluacionRepository estadoEvaluacionRepository) {
        this.postulanteRepository = postulanteRepository;
        this.personaRepository = personaRepository;
        this.evaluacionRepository = evaluacionRepository;
        this.estadoEvaluacionRepository = estadoEvaluacionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostulanteResumen> listarResumen() {
        List<Postulante> postulantes = postulanteRepository.findTodosConPersona();
        List<PostulanteResumen> resultado = new ArrayList<>();
        for (Postulante p : postulantes) {
            Persona per = p.getPersona();
            Optional<Evaluacion> ultima = evaluacionRepository
                    .findTopByPostulante_IdPostulanteOrderByFechaEvaluacionDesc(p.getIdPostulante());
            String estado = ultima.map(e -> e.getEstadoEvaluacion().getNombre()).orElse("en evaluacion");
            resultado.add(new PostulanteResumen(
                    p.getIdPostulante(),
                    per.getNombre() + " " + per.getApellido(),
                    per.getDni(),
                    per.getTelefono(),
                    null,
                    estado
            ));
        }
        return resultado;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Postulante> listarSinContratar() {
        return postulanteRepository.findSinContratar();
    }

    @Override
    @Transactional
    public Postulante registrar(String nombre, String apellido, String dni, String sexo,
                                 String telefono, String direccion, String archivoCv) {
        Persona persona = new Persona();
        persona.setNombre(nombre);
        persona.setApellido(apellido);
        persona.setDni(dni);
        persona.setSexo((sexo == null || sexo.isBlank()) ? "M" : sexo);
        persona.setTelefono(telefono);
        persona.setDireccion(direccion);
        persona = personaRepository.save(persona);

        Postulante postulante = new Postulante();
        postulante.setPersona(persona);
        postulante.setArchivoCv(archivoCv);
        return postulanteRepository.save(postulante);
    }

    @Override
    @Transactional
    public void evaluar(Long idPostulante, String estadoNombre) {
        Postulante postulante = postulanteRepository.findById(idPostulante)
                .orElseThrow(() -> new IllegalArgumentException("Postulante no encontrado: " + idPostulante));
        EstadoEvaluacion estado = estadoEvaluacionRepository.findByNombreIgnoreCase(estadoNombre)
                .orElseThrow(() -> new IllegalArgumentException("Estado de evaluación no encontrado: " + estadoNombre));

        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setPostulante(postulante);
        evaluacion.setEstadoEvaluacion(estado);
        evaluacion.setFechaEvaluacion(LocalDate.now());
        evaluacionRepository.save(evaluacion);
    }
}
