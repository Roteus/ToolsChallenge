package br.com.tools.pagamentos;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

class ArquiteturaTest {

    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("br.com.tools.pagamentos");

    @Test
    void modeloNaoDependeDasOutrasCamadas() {
        noClasses().that().resideInAPackage("..pagamento.model..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..controller..", "..service..", "..repository..", "..dto..", "..mapper..", "..integracao..")
                .check(CLASSES);
    }

    @Test
    void servicoNaoConheceWebNemImplementacoesDeIntegracao() {
        noClasses().that().resideInAPackage("..service..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..controller..", "..dto..", "..mapper..", "..integracao..")
                .check(CLASSES);
    }

    @Test
    void controllerNaoAcessaRepositorioDiretamente() {
        noClasses().that().resideInAPackage("..controller..")
                .should().dependOnClassesThat().resideInAPackage("..repository..")
                .check(CLASSES);
    }

    @Test
    void codigoComumNaoDependeDeNenhumDominio() {
        noClasses().that().resideInAPackage("br.com.tools.pagamentos.common..")
                .should().dependOnClassesThat().resideInAPackage("br.com.tools.pagamentos.pagamento..")
                .check(CLASSES);
    }

    @Test
    void pacotesNaoTemDependenciasCiclicas() {
        slices().matching("br.com.tools.pagamentos.(**)")
                .should().beFreeOfCycles()
                .check(CLASSES);
    }
}
