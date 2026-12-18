package com.medicare.store.config;

import com.medicare.store.model.Category;
import com.medicare.store.model.Medicine;
import com.medicare.store.model.User;
import com.medicare.store.repository.CategoryRepository;
import com.medicare.store.repository.MedicineRepository;
import com.medicare.store.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Override
    public void run(String... args) throws Exception {
        // Create Admin User if no users exist
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@carecart.com");
            // Base64 SHA-256 for 'password'
            admin.setPassword("XohImNooBHFR0OVvjcYpJ3NgPQ1qq73WKhHvch0VQtg=");
            admin.setRole("ADMIN");
            admin.setFullName("System Administrator");
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);

            User customer = new User();
            customer.setUsername("john");
            customer.setEmail("john@example.com");
            customer.setPassword("XohImNooBHFR0OVvjcYpJ3NgPQ1qq73WKhHvch0VQtg="); // password
            customer.setRole("CUSTOMER");
            customer.setFullName("John Doe");
            customer.setCreatedAt(LocalDateTime.now());
            userRepository.save(customer);
        }

        // Create initial categories and medicines if empty
        if (categoryRepository.count() == 0) {
            Category painRelief = new Category();
            painRelief.setName("Pain Relief");
            painRelief.setDescription("Medications for reducing pain and inflammation.");
            categoryRepository.save(painRelief);

            Category vitamins = new Category();
            vitamins.setName("Vitamins & Supplements");
            vitamins.setDescription("Daily nutritional supplements.");
            categoryRepository.save(vitamins);
            
            Category coldFlu = new Category();
            coldFlu.setName("Cold & Flu");
            coldFlu.setDescription("Remedies for common cold and influenza.");
            categoryRepository.save(coldFlu);

            if (medicineRepository.count() == 0) {
                Medicine ibuprofen = new Medicine();
                ibuprofen.setName("Ibuprofen 400mg");
                ibuprofen.setDescription("Fast-acting pain relief for headaches and muscle aches.");
                ibuprofen.setPrice(new BigDecimal("12.99"));
                ibuprofen.setStockQuantity(50);
                ibuprofen.setCategory(painRelief);
                medicineRepository.save(ibuprofen);

                Medicine paracetamol = new Medicine();
                paracetamol.setName("Paracetamol 500mg");
                paracetamol.setDescription("Effective relief for fever and mild pain.");
                paracetamol.setPrice(new BigDecimal("8.50"));
                paracetamol.setStockQuantity(100);
                paracetamol.setCategory(painRelief);
                medicineRepository.save(paracetamol);

                Medicine vitC = new Medicine();
                vitC.setName("Vitamin C 1000mg");
                vitC.setDescription("Immune system support. 60 tablets.");
                vitC.setPrice(new BigDecimal("15.00"));
                vitC.setStockQuantity(30);
                vitC.setCategory(vitamins);
                medicineRepository.save(vitC);
                
                Medicine coughSyrup = new Medicine();
                coughSyrup.setName("Honey & Lemon Cough Syrup");
                coughSyrup.setDescription("Soothes dry, tickly coughs and sore throats.");
                coughSyrup.setPrice(new BigDecimal("10.75"));
                coughSyrup.setStockQuantity(5); // Low stock to demonstrate the UI label
                coughSyrup.setCategory(coldFlu);
                medicineRepository.save(coughSyrup);
            }
        }
    }
}
