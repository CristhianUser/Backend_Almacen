package org.example.Initializer;

import lombok.RequiredArgsConstructor;
import org.example.entity.*;
import org.example.repository.EmpresaRepository;
import org.example.repository.RolRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final RolRepository rolRepository;
    private final EmpresaRepository empresaRepository;

    @Override
    public void run(String... args) throws Exception {
        // 1. Inicializar USER
        if(rolRepository.findByNombreRol(Roles.USER.name()).isEmpty()){
            Rol rolUser = new Rol();
            rolUser.setNombreRol(Roles.USER.name());
            rolRepository.save(rolUser);
        }

        // 2. Inicializar ADMIN
        if(rolRepository.findByNombreRol(Roles.ADMIN.name()).isEmpty()){
            Rol rolAdmin = new Rol();
            rolAdmin.setNombreRol(Roles.ADMIN.name());
            rolRepository.save(rolAdmin);
        }

        if(empresaRepository.findByNomEmpresa(Empresas.CNA.name()).isEmpty()){
            EmpresaEntity empresaEntity = new EmpresaEntity();
            empresaEntity.setNomEmpresa(Empresas.CNA.name());
            empresaRepository.save(empresaEntity);
        }

        if(empresaRepository.findByNomEmpresa(Empresas.ETUL4SA.name()).isEmpty()){
            EmpresaEntity empresaEntity = new EmpresaEntity();
            empresaEntity.setNomEmpresa(Empresas.ETUL4SA.name());
            empresaRepository.save(empresaEntity);
        }

    }
}
