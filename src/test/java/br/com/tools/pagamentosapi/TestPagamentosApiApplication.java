package br.com.tools.pagamentosapi;

import org.springframework.boot.SpringApplication;

public class TestPagamentosApiApplication {

    public static void main(String[] args) {
        SpringApplication.from(PagamentosApiApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
