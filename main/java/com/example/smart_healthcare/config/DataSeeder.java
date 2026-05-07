package com.example.smart_healthcare.config;

import com.example.smart_healthcare.model.Specialty;
import com.example.smart_healthcare.model.TestType;
import com.example.smart_healthcare.repository.SpecialtyRepository;
import com.example.smart_healthcare.repository.TestTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(1) // Chay truoc cac seeder khac
public class DataSeeder implements CommandLineRunner {

    private final SpecialtyRepository specialtyRepository;
    private final TestTypeRepository testTypeRepository;

    @Override
    public void run(String... args) {
        seedSpecialties();
        seedTestTypes();
        log.info("=== DataSeeder hoan thanh ===");
        log.info("Truy cap http://localhost:8080/auth/setup de tao tai khoan test");
    }

    private void seedSpecialties() {
        if (specialtyRepository.count() > 0) {
            log.info("Specialties da co san, bo qua seed");
            return;
        }
        List<Specialty> specialties = List.of(
                Specialty.builder().name("Tim mach")
                        .description("Kham va dieu tri cac benh ve tim mach").build(),
                Specialty.builder().name("Than kinh")
                        .description("Kham va dieu tri cac benh ve than kinh").build(),
                Specialty.builder().name("Co xuong khop")
                        .description("Kham va dieu tri cac benh co xuong khop").build(),
                Specialty.builder().name("Tieu hoa")
                        .description("Kham va dieu tri cac benh ve tieu hoa").build(),
                Specialty.builder().name("Da lieu")
                        .description("Kham va dieu tri cac benh ve da lieu").build(),
                Specialty.builder().name("Mat")
                        .description("Kham va dieu tri cac benh ve mat").build(),
                Specialty.builder().name("Tai mui hong")
                        .description("Kham va dieu tri cac benh tai mui hong").build(),
                Specialty.builder().name("Nhi khoa")
                        .description("Kham va dieu tri cac benh tre em").build()
        );
        specialtyRepository.saveAll(specialties);
        log.info("Seeded {} specialties", specialties.size());
    }

    private void seedTestTypes() {
        if (testTypeRepository.count() > 0) {
            log.info("TestTypes da co san, bo qua seed");
            return;
        }
        List<TestType> testTypes = List.of(
                TestType.builder().name("Xet nghiem mau")
                        .description("Phan tich cac chi so trong mau").build(),
                TestType.builder().name("Sieu am bung")
                        .description("Sieu am cac co quan vung bung").build(),
                TestType.builder().name("Chup X-quang")
                        .description("Chup phim X-quang").build(),
                TestType.builder().name("Chup MRI")
                        .description("Chup cong huong tu").build(),
                TestType.builder().name("Dien tim ECG")
                        .description("Do dien tim").build(),
                TestType.builder().name("Xet nghiem nuoc tieu")
                        .description("Phan tich mau nuoc tieu").build(),
                TestType.builder().name("Noi soi da day")
                        .description("Noi soi kiem tra da day").build()
        );
        testTypeRepository.saveAll(testTypes);
        log.info("Seeded {} test types", testTypes.size());
    }
}