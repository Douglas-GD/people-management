package com.douglasgd.peoplemanagement.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

@AnalyzeClasses(
        packages = "com.douglasgd.peoplemanagement",
        importOptions = ImportOption.DoNotIncludeTests.class)
class DomainArchitectureTest {

    private static final String DOMAIN_PACKAGE = "..domain..";
    private static final String APPLICATION_PACKAGE = "..application..";

    @ArchTest
    static final ArchRule domainShouldNotDependOnSpring = noClasses()
            .that().resideInAPackage(DOMAIN_PACKAGE)
            .should().dependOnClassesThat().resideInAnyPackage("org.springframework..");

    @ArchTest
    static final ArchRule domainShouldNotDependOnJpaOrHibernate = noClasses()
            .that().resideInAPackage(DOMAIN_PACKAGE)
            .should().dependOnClassesThat().resideInAnyPackage("jakarta.persistence..", "org.hibernate..");

    @ArchTest
    static final ArchRule domainShouldNotDependOnKafka = noClasses()
            .that().resideInAPackage(DOMAIN_PACKAGE)
            .should().dependOnClassesThat().resideInAnyPackage("org.apache.kafka..", "org.springframework.kafka..");

    @ArchTest
    static final ArchRule domainShouldNotDependOnExternalLayers = noClasses()
            .that().resideInAPackage(DOMAIN_PACKAGE)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..application..", "..infrastructure..", "..interfaces..");

    @ArchTest
    static final ArchRule applicationShouldNotDependOnInfrastructure = noClasses()
            .that().resideInAPackage(APPLICATION_PACKAGE)
            .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..");

    @ArchTest
    static final ArchRule applicationShouldNotDependOnInboundAdapters = noClasses()
            .that().resideInAPackage(APPLICATION_PACKAGE)
            .should().dependOnClassesThat().resideInAnyPackage("..interfaces..");

    @ArchTest
    static final ArchRule applicationShouldNotDependOnFrameworks = noClasses()
            .that().resideInAPackage(APPLICATION_PACKAGE)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta.persistence..", "org.hibernate..", "org.apache.kafka..");

    @ArchTest
    static final ArchRule jpaEntitiesShouldRemainInInfrastructure = noClasses()
            .that().areAnnotatedWith(Entity.class)
            .should().resideOutsideOfPackage("..infrastructure..");

    @ArchTest
    static final ArchRule modulesShouldBeFreeOfCycles = slices()
            .matching("com.douglasgd.peoplemanagement.(*)..")
            .should().beFreeOfCycles();

    @ArchTest
    static final ArchRule coreModulesShouldNotDependOnOtherModulesInfrastructure = noClasses()
            .that().resideInAnyPackage(
                    "..department.domain..", "..department.application..", "..employee.domain..", "..employee.application..",
                    "..position.domain..", "..position.application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..department.infrastructure..", "..employee.infrastructure..", "..position.infrastructure..");

    @ArchTest
    static final ArchRule controllersShouldNotAccessRepositories = noClasses()
            .that().resideInAPackage("..interfaces.rest..")
            .should().dependOnClassesThat().resideInAnyPackage("..infrastructure.persistence..");

    @ArchTest
    static final ArchRule interfacesShouldNotExposeJpaEntities = noClasses()
            .that().resideInAPackage("..interfaces.rest..")
            .should().dependOnClassesThat().areAnnotatedWith(Entity.class);
}
