package com.nous.recommender;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Verifica la regla de dependencias de 03-arquitectura-hexagonal.md: adapter -> application -> domain. */
class ArchitectureTest {

    private static final String BASE = "com.nous.recommender";
    private static final String DOMAIN = BASE + ".domain..";
    private static final String APPLICATION = BASE + ".application..";
    private static final String ADAPTER = BASE + ".adapter..";
    private static final String ADAPTER_IN = BASE + ".adapter.in..";
    private static final String ADAPTER_OUT = BASE + ".adapter.out..";
    private static final String PERSISTENCE = BASE + ".adapter.out.persistence..";
    private static final String CONFIG = BASE + ".config..";

    private static JavaClasses clases;

    @BeforeAll
    static void importarClases() {
        clases = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages(BASE);
    }

    @Test
    void laPruebaEncuentraLasClasesDelProyecto() {
        // Si el paquete estuviera mal escrito, las demás reglas pasarían "en vacío" sin avisar.
        assertThat(clases).isNotEmpty();
    }

    @Test
    void elDominioNoDependeDeFrameworksNiDeOtrasCapas() {
        noClasses().that().resideInAPackage(DOMAIN)
            .should().dependOnClassesThat().resideInAnyPackage(
                "org.springframework..", "jakarta..", "javax..", "org.hibernate..",
                "com.fasterxml..", "tools.jackson..",
                APPLICATION, ADAPTER, CONFIG)
            .allowEmptyShould(true)
            .check(clases);
    }

    @Test
    void laAplicacionSoloDependeDelDominioYDeSusPuertos() {
        noClasses().that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat().resideInAnyPackage(
                ADAPTER, CONFIG,
                "org.springframework.data..", "org.springframework.web..",
                "org.springframework.http..", "jakarta.persistence..", "org.hibernate..")
            .allowEmptyShould(true)
            .check(clases);
    }

    @Test
    void losAdaptadoresDeEntradaNoConocenALosDeSalida() {
        noClasses().that().resideInAPackage(ADAPTER_IN)
            .should().dependOnClassesThat().resideInAPackage(ADAPTER_OUT)
            .allowEmptyShould(true)
            .check(clases);
    }

    @Test
    void losAdaptadoresDeSalidaNoConocenALosDeEntrada() {
        noClasses().that().resideInAPackage(ADAPTER_OUT)
            .should().dependOnClassesThat().resideInAPackage(ADAPTER_IN)
            .allowEmptyShould(true)
            .check(clases);
    }

    @Test
    void lasEntidadesJpaSoloVivenEnElAdaptadorDePersistencia() {
        classes().that().areAnnotatedWith("jakarta.persistence.Entity")
            .should().resideInAPackage(PERSISTENCE)
            .allowEmptyShould(true)
            .check(clases);
    }
}
