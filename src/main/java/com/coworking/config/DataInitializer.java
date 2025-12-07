package com.coworking.config;

import com.coworking.entity.Role;
import com.coworking.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Ініціалізація початкових даних (ролей) при запуску.
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    private final RoleRepository roleRepository;
    
    public DataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }
    
    @Override
    public void run(String... args) {
        // Створюємо ролі якщо їх немає
        if (roleRepository.count() == 0) {
            logger.info("Initializing roles...");
            
            Role userRole = new Role();
            userRole.setName(Role.RoleName.USER);
            userRole.setDescription("Звичайний користувач");
            roleRepository.save(userRole);
            
            Role adminRole = new Role();
            adminRole.setName(Role.RoleName.ADMIN);
            adminRole.setDescription("Адміністратор системи");
            roleRepository.save(adminRole);
            
            Role managerRole = new Role();
            managerRole.setName(Role.RoleName.MANAGER);
            managerRole.setDescription("Менеджер коворкінгу");
            roleRepository.save(managerRole);
            
            logger.info("Roles initialized: USER, ADMIN, MANAGER");
        }
    }
}
