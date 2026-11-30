package com.mycompany.schoolmanagement;

import com.mycompany.schoolmanagement.db.Repository;
import com.mycompany.schoolmanagement.exception.SmsException;
import com.mycompany.schoolmanagement.service.SchoolService;

public final class AppContext {
    private static Repository repo;
    private static SchoolService service;
    private static boolean demoMode;

    private AppContext() { }

    static void init(Repository repository, boolean demo) {
        repo = repository;
        demoMode = demo;
        service = null;
    }

    static Repository repo() {
        if (repo == null) throw new IllegalStateException("Start the app through SchoolManagement.main().");
        return repo;
    }


    static SchoolService service() throws SmsException {
        if (service == null) service = new SchoolService(repo());
        return service;
    }


    static void reset() {
        service = null;
    }

    static boolean isDemoMode() {
        return demoMode;
    }
}
