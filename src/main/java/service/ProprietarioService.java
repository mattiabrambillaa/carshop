package service;

import jakarta.enterprise.context.ApplicationScoped;
import persistance.entity.Proprietario;
import persistance.repository.ProprietarioRepository;

import java.util.List;

@ApplicationScoped
public class ProprietarioService {

    private final ProprietarioRepository proprietarioRepository;

    public ProprietarioService(ProprietarioRepository proprietarioRepository) {
        this.proprietarioRepository = proprietarioRepository;
    }

    public List<Proprietario> getAll() {
        return proprietarioRepository.findAllOrdinati();
    }

    public Proprietario getById(Integer id) {
        return proprietarioRepository.findById(id);
    }

    public Long count() {
        return proprietarioRepository.countProprietari();
    }
}
