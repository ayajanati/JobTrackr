package com.aya.jobtrackr.application;

import java.util.List;

public interface ApplicationService {
    Application saveApplication(Application application);

    Application getById(Long id);

    List<Application> getAll();

    Application updateApplication(Application updated, Long id);

    void delete(Long id);
}
