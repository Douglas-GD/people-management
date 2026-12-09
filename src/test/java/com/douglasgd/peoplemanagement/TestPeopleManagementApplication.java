package com.douglasgd.peoplemanagement;

import org.springframework.boot.SpringApplication;

public class TestPeopleManagementApplication {

    public static void main(String[] args) {
        SpringApplication.from(PeopleManagementApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
