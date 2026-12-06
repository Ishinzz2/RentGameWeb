package id.ac.rentgame.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Titik masuk aplikasi web RentGameWeb.
 *
 * Modul core berada di paket id.ac.rentgame.core, sehingga entity, repository,
 * dan service harus dipindai secara eksplisit (aplikasi ini tinggal di
 * id.ac.rentgame.app).
 */
@SpringBootApplication(scanBasePackages = "id.ac.rentgame")
@EntityScan(basePackages = "id.ac.rentgame.core.domain")
@EnableJpaRepositories(basePackages = "id.ac.rentgame.core.repository")
public class RentGameApplication {

    public static void main(String[] args) {
        SpringApplication.run(RentGameApplication.class, args);
    }
}
