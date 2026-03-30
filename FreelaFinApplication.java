package com.freelafin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "FreelaFin API",
        version = "1.0.0",
        description = "Backend para gestão financeira de freelancers MEI. " +
                      "Gerencie clientes, projetos, notas fiscais, contratos e impostos."
    )
)
public class FreelaFinApplication {
    public static void main(String[] args) {
        SpringApplication.run(FreelaFinApplication.class, args);
    }
}