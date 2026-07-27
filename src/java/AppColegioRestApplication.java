import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"Rest", "Service"})
public class AppColegioRestApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppColegioRestApplication.class, args);
    }
}
