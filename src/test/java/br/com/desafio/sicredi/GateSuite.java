package br.com.desafio.sicredi;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

/**
 * Gate de testes: ponto único que executa TODOS os testes do pacote "tests".
 *
 * - "mvn test" roda só este gate (ver includes do surefire no pom), então cada teste roda uma vez.
 * - Classe nova em "tests" entra sozinha no gate: não é preciso registrá-la aqui.
 * - O build falha se qualquer teste falhar ou se nenhum teste for encontrado
 *   (failIfNoTests, padrão do @Suite), evitando um gate "verde" vazio.
 */
@Suite
@SuiteDisplayName("Gate - todos os testes de API")
@SelectPackages("br.com.desafio.sicredi.tests")
public class GateSuite {
}
