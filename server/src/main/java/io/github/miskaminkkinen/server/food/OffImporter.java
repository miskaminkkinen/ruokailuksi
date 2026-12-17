package io.github.miskaminkkinen.server.food;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Path;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

import static com.sun.org.apache.xpath.internal.compiler.Token.contains;

@Component
@ConditionalOnProperty(name="off.import-dir")

public class OffImporter implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(OffImporter.class);
    private static final Set<String> NEEDED_COLUMNS = List.of("code", "product_name", "brands", "countries_tags",
            "energy-kcal_100g", "proteins_100g", "carbohydrates_100g", "fat_100g");
    private final FoodRepository foodrepository;
    private final Path importFile;

    public OffImporter(FoodRepository foodRepository, @Value("${off.import-dir}")String importFile){
        this.foodrepository = foodRepository;
        this.importFile = Path.of(importFile);
    }
    @Override

    public void run(String... args) throws IOException{

        if(foodrepository.existsBySource("off")){
            return;
        }



    }
    private List<Food> readProducts(Path file) throws IOException{
        List<Food> foods = new ArrayList<>();

        try(BufferedReader reader = openGzip(file)){
            List<String> header = Arrays.asList(reader.readLine().split("\t", -1));
            int codeCol    = header.indexOf("code");
            int nameCol    = header.indexOf("product_name");
            int brandCol   = header.indexOf("brands");
            int countryCol = header.indexOf("countries_tags");
            int kcalCol    = header.indexOf("energy-kcal_100g");
            int proteinCol = header.indexOf("proteins_100g");
            int carbsCol   = header.indexOf("carbohydrates_100g");
            int fatCol     = header.indexOf("fat_100g");

            String line;


            while((line = reader.readLine()) != null){
                String[] cols = line.split("\t", -1);

                if(!cols[countryCol].contains("en:finland")){
                    continue;
                }



            }
        }
    }

}
