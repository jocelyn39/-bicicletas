package cl.duoc.envios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "cl.duoc.envios")
public class EnviosApplication {
    public static void main(String[] args) {
        SpringApplication.run(EnviosApplication.class, args);
    }
}