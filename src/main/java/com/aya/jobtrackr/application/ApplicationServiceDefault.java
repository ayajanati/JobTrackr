package com.aya.jobtrackr.application;

import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ApplicationServiceDefault implements ApplicationService {
    private final ApplicationRepository repository;

    public ApplicationServiceDefault(ApplicationRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Application saveApplication(Application app) {
        return repository.save(app);
    }

    @Override
    public Application getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Candidature introuvable."));
    }

    @Override
    public List<Application> getAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(getById(id));
    }

    @Override
    @Transactional
    public Application updateApplication(Application updated, Long id) {
        Application existing = getById(id);
        existing.setCompanyName(updated.getCompanyName());
        existing.setRoleTitle(updated.getRoleTitle());
        existing.setStatus(updated.getStatus());
        existing.setAppliedDate(updated.getAppliedDate());
        existing.setNotes(updated.getNotes());
        return repository.save(existing);
    }
}
