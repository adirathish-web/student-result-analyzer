package com.studentresultanalyzer.config;

import com.studentresultanalyzer.model.Student;
import com.studentresultanalyzer.model.User;
import com.studentresultanalyzer.repository.StudentRepository;
import com.studentresultanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DataLoader {

    @Bean
    CommandLineRunner initData(UserRepository userRepository, StudentRepository studentRepository) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                userRepository.save(User.builder().username("admin").password("admin").role("admin").build());
            }
            if (userRepository.findByUsername("teacher").isEmpty()) {
                userRepository.save(User.builder().username("teacher").password("teacher").role("teacher").build());
            }
            if (userRepository.findByUsername("student").isEmpty()) {
                userRepository.save(User.builder().username("student").password("student").role("student").build());
            }

            if (studentRepository.count() == 0) {
                studentRepository.save(Student.builder().rollNo("CSE001").name("Alice").branch("CSE").cgpa(8.7).totalBacklogs(0).clearedBacklogs(0).build());
                studentRepository.save(Student.builder().rollNo("ECE002").name("Bob").branch("ECE").cgpa(7.9).totalBacklogs(1).clearedBacklogs(2).build());
                studentRepository.save(Student.builder().rollNo("ME003").name("Charlie").branch("ME").cgpa(9.1).totalBacklogs(0).clearedBacklogs(1).build());
            }
        };
    }
}
