package com.gms.backend.seeder;

import com.gms.backend.hr.employeemaster.entity.EmployeeMasterEntity;
import com.gms.backend.hr.employeemaster.repository.EmployeeMasterRepository;
import com.gms.backend.serviceadvisor.jobcard.entity.JobCardEntity;
import com.gms.backend.serviceadvisor.jobcard.repository.JobCardRepository;
import com.gms.backend.mechanic.training.Entity.Certification;
import com.gms.backend.mechanic.training.Entity.Training;
import com.gms.backend.mechanic.training.Entity.UserCertification;
import com.gms.backend.mechanic.training.Entity.UserTraining;
import com.gms.backend.mechanic.training.Repository.CertificationRepository;
import com.gms.backend.mechanic.training.Repository.TrainingRepository;
import com.gms.backend.mechanic.training.Repository.UserCertificationRepository;
import com.gms.backend.mechanic.training.Repository.UserTrainingRepository;
import com.gms.backend.superadmin.userAccess.repository.UserJdbcRepository;
import com.gms.backend.serviceadvisor.customers.repository.CustomerRepository;
import com.gms.backend.serviceadvisor.customers.entity.Customer;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DummyDataSeeder implements CommandLineRunner {

    private final EmployeeMasterRepository employeeRepo;
    private final JobCardRepository jobCardRepo;
    private final TrainingRepository trainingRepo;
    private final UserTrainingRepository userTrainingRepo;
    private final CertificationRepository certificationRepo;
    private final UserCertificationRepository userCertificationRepo;
    private final UserJdbcRepository userJdbcRepo;
    private final CustomerRepository customerRepo;

    public DummyDataSeeder(
            EmployeeMasterRepository employeeRepo,
            JobCardRepository jobCardRepo,
            TrainingRepository trainingRepo,
            UserTrainingRepository userTrainingRepo,
            CertificationRepository certificationRepo,
            UserCertificationRepository userCertificationRepo,
            UserJdbcRepository userJdbcRepo,
            CustomerRepository customerRepo
    ) {
        this.employeeRepo = employeeRepo;
        this.jobCardRepo = jobCardRepo;
        this.trainingRepo = trainingRepo;
        this.userTrainingRepo = userTrainingRepo;
        this.certificationRepo = certificationRepo;
        this.userCertificationRepo = userCertificationRepo;
        this.userJdbcRepo = userJdbcRepo;
        this.customerRepo = customerRepo;
    }

    @Override
    public void run(String... args) throws Exception {
        // 0. Seed authentication data
        seedAuthData();

        // 1. Create a mechanic if not exists
        if (employeeRepo.count() == 0) {
            EmployeeMasterEntity mechanic = new EmployeeMasterEntity();
            mechanic.setFullName("Dummy Mechanic");
            mechanic.setEmail("mechanic@gms.com");
            mechanic.setPhoneNumber("9876543210");
            mechanic.setRole("Mechanic");
            mechanic.setStatus("Active");
            mechanic.setPassword("password123");
            mechanic.setJoiningDate(LocalDate.now().minusYears(2).toString());
            mechanic = employeeRepo.save(mechanic);

            EmployeeMasterEntity mechanic2 = new EmployeeMasterEntity();
            mechanic2.setFullName("John Doe");
            mechanic2.setEmail("john@gms.com");
            mechanic2.setPhoneNumber("9876543211");
            mechanic2.setRole("Mechanic");
            mechanic2.setStatus("Active");
            mechanic2.setPassword("password123");
            mechanic2.setJoiningDate(LocalDate.now().minusYears(1).toString());
            mechanic2 = employeeRepo.save(mechanic2);

            seedPerformance(mechanic);
            seedPerformance(mechanic2);
            seedTraining(mechanic);
            seedTraining(mechanic2);
        } else {
            // Delete any dummy or Sairam mechanics so only real mechanics remain
            employeeRepo.findAll().forEach(e -> {
                if ("Sairam Mechanic".equals(e.getFullName()) || "Dummy Mechanic".equals(e.getFullName())) {
                    employeeRepo.delete(e);
                }
            });
            jobCardRepo.findAll().forEach(j -> {
                if ("Sairam Mechanic".equals(j.getMechanicName()) || "Dummy Mechanic".equals(j.getMechanicName())) {
                    jobCardRepo.delete(j);
                }
            });
        }
    }

    private void seedAuthData() {
        if (userJdbcRepo.findByEmail("superadmin@gms.com") == null) {
            System.out.println("Seeding dummy authentication data...");
            userJdbcRepo.create("Super Admin User", "superadmin@gms.com", "Super Admin", "Active", "$2a$10$Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z", false, 365, null, "SA-001", "");
            userJdbcRepo.create("Admin User", "admin@gms.com", "Admin", "Active", "$2a$10$Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z", false, 365, null, "ADM-001", "");
            userJdbcRepo.create("Regional Manager User", "rm@gms.com", "Regional Manager", "Active", "$2a$10$Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z", false, 365, null, "RM-001", "");
            userJdbcRepo.create("Service Manager User", "sm@gms.com", "Service Manager", "Active", "$2a$10$Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z", false, 365, null, "SM-001", "");
            userJdbcRepo.create("Inventory Manager", "inventory@gms.com", "Inventory Manager", "Active", "$2a$10$Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z", false, 365, null, "INV-001", "");
            userJdbcRepo.create("HR Manager", "hr@gms.com", "HRManager", "Active", "$2a$10$Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z", false, 365, null, "HR-001", "");
            userJdbcRepo.create("Mechanic User", "mechanic@gms.com", "Mechanic", "Active", "$2a$10$Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z", false, 365, null, "MEC-001", "");
            userJdbcRepo.create("Service Advisor", "advisor@gms.com", "Service Advisor", "Active", "$2a$10$Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z9.Yw3P9Z", false, 365, null, "SA-002", "");

            System.out.println("Seeding employee profile data...");
            createEmployeeProfile("HR Manager", "hr@gms.com", "HRManager");
            createEmployeeProfile("Mechanic User", "mechanic@gms.com", "Mechanic");
            createEmployeeProfile("Service Advisor", "advisor@gms.com", "ServiceAdvisor");
            createEmployeeProfile("Inventory Manager", "inventory@gms.com", "InventoryManager");

            System.out.println("Seeding customer profile data...");
            if (customerRepo.count() == 0) {
                Customer c = new Customer();
                c.setName("Customer User");
                c.setEmail("customer@gms.com");
                c.setPhone("9876543210");
                c.setAddress("Dummy Customer Address");
                c.setType("Regular");
                customerRepo.save(c);
            }
        } else {
            System.out.println("Auth data already exists. Skipping auth seeding.");
        }
    }

    private void createEmployeeProfile(String name, String email, String role) {
        EmployeeMasterEntity emp = new EmployeeMasterEntity();
        emp.setFullName(name);
        emp.setEmail(email);
        emp.setPhoneNumber("0000000000");
        emp.setRole(role);
        emp.setStatus("Active");
        emp.setJoiningDate(LocalDate.now().toString());
        emp.setPassword("password123");
        employeeRepo.save(emp);
    }

    private void seedPerformance(EmployeeMasterEntity mechanic) {
        // Create some completed jobs for performance metrics
        for (int i = 0; i < 24; i++) {
            JobCardEntity jc = new JobCardEntity();
            jc.setJobCardId("JC/GEN/2026/000" + mechanic.getId() + (i + 100));
            jc.setCustomerName("Dummy Customer " + i);
            jc.setMechanicName(mechanic.getFullName());
            jc.setVehicle("Toyota Camry - AB12CD" + i);
            jc.setServiceRequirements(i % 2 == 0 ? "General Service, Oil Change" : "Brake Inspection, Wheel Alignment");
            jc.setCustomerComplaints("Regular maintenance required");
            
            if (i == 0) {
                jc.setStatus("Assigned");
                jc.setProgress(0);
                jc.setQcStatus("Pending");
            } else if (i == 1) {
                jc.setStatus("In-Progress");
                jc.setProgress(50);
                jc.setQcStatus("Pending");
            } else {
                jc.setStatus("Completed");
                jc.setProgress(100);
                jc.setQcStatus("Passed");
            }
            
            jc.setActualTime("3 hours");
            jc.setCreatedAt(LocalDateTime.now().minusDays(i));
            jobCardRepo.save(jc);
        }
    }

    private void seedTraining(EmployeeMasterEntity mechanic) {
        // Seed Trainings
        Training t1 = trainingRepo.findAll().stream()
                .filter(t -> "EV-DIAG-01".equals(t.getCode()))
                .findFirst()
                .orElseGet(() -> {
                    Training t = new Training();
                    t.setTitle("EV Powertrain Diagnostics");
                    t.setCode("EV-DIAG-01");
                    return trainingRepo.save(t);
                });

        UserTraining ut1 = new UserTraining();
        ut1.setUserId(mechanic.getId());
        ut1.setTrainingId(t1.getId());
        ut1.setProgress(60);
        ut1.setStatus("IN_PROGRESS");
        ut1.setDueDate(LocalDate.now().plusDays(15));
        userTrainingRepo.save(ut1);

        // Seed Certifications
        Certification c1 = certificationRepo.findAll().stream()
                .filter(c -> "CERT-EV-MASTER".equals(c.getCode()))
                .findFirst()
                .orElseGet(() -> {
                    Certification c = new Certification();
                    c.setName("Master EV Mechanic");
                    c.setCode("CERT-EV-MASTER");
                    return certificationRepo.save(c);
                });

        UserCertification uc1 = new UserCertification();
        uc1.setUserId(mechanic.getId());
        uc1.setCertificationId(c1.getId());
        uc1.setIssueDate(LocalDate.now().minusYears(1));
        uc1.setExpiryDate(LocalDate.now().plusYears(1));
        userCertificationRepo.save(uc1);
    }
}
