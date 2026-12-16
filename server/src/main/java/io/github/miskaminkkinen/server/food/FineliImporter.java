package io.github.miskaminkkinen.server.food;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name="fineli.import-dir")

public class FineliImporter implements CommandLineRunner{

    private static final Logger log = LoggerFactory.getLogger(FineliImporter.class);

    private final FoodRepository foodRepository;
    private final Path importDir;

    public FineliImporter(FoodRepository foodrepository, @Value("${fineli.import-dir}") String importDir){
        this.foodRepository = foodrepository;
        this.importDir = Path.of(importDir);
    }

    @Override
    public void run(String... args){
        log.info("Fineli-tuonti käynnistyi. Kansio:{}", importDir);
        log.info("Löytyykö food.csv: {}", Files.exists(importDir.resolve("food.csv")));
        log.info("Onko Fineli jo kannassa: {}", foodRepository.existsBySource("fineli"));
    }
    }



