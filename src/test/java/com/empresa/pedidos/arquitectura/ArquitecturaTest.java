package com.empresa.pedidos.arquitectura;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Prueba de arquitectura con ArchUnit — verifica el desacoplamiento entre capas
 * según la arquitectura hexagonal del sistema.
 */
@AnalyzeClasses(
        packages = "com.empresa.pedidos",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class ArquitecturaTest {

    @ArchTest
    static final ArchRule dominioNoDependeDeInfraestructura =
            noClasses()
                    .that().resideInAPackage("..dominio..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..infraestructura..")
                    .because("El dominio no debe conocer los detalles de infraestructura");

    @ArchTest
    static final ArchRule dominioNoDependeDeAdaptadores =
            noClasses()
                    .that().resideInAPackage("..dominio..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..adaptadores..")
                    .because("El dominio no debe conocer los adaptadores");

    @ArchTest
    static final ArchRule aplicacionNoDependeDeInfraestructura =
            noClasses()
                    .that().resideInAPackage("..aplicacion..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..infraestructura..")
                    .because("La capa de aplicación no debe depender de infraestructura concreta");

    @ArchTest
    static final ArchRule controladorSoloDependeDeFachada =
            noClasses()
                    .that().resideInAPackage("..adaptadores.rest..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..infraestructura..")
                    .because("El controlador REST solo debe hablar con la Facade");

    @ArchTest
    static final ArchRule infraestructuraNoDependeDeAdaptadoresRest =
            noClasses()
                    .that().resideInAPackage("..infraestructura..")
                    .should().dependOnClassesThat()
                    .resideInAPackage("..adaptadores.rest..")
                    .because("La infraestructura no debe depender de los controladores REST");
}
