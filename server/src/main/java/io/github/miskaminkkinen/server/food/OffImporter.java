package io.github.miskaminkkinen.server.food;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.zip.GZIPInputStream;

import org.slf4j.Logger;

import static java.util.logging.Level.parse;


@Component
@ConditionalOnProperty(name="off.import-file")

public class OffImporter implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(OffImporter.class);
    private static final List<String> NEEDED_COLUMNS = List.of("code", "product_name", "brands", "countries_tags",
            "energy-kcal_100g", "proteins_100g", "carbohydrates_100g", "fat_100g");
    private final FoodRepository foodRepository;
    private final Path importFile;

    public OffImporter(FoodRepository foodRepository, @Value("${off.import-file}")String importFile){
        this.foodRepository = foodRepository;
        this.importFile = Path.of(importFile);
    }
    @Override

    public void run(String... args) throws IOException{

        if(foodRepository.existsBySource("off")){
            return;
        }

        List<Food> foods = readProducts(importFile);
        log.info("Tuotavia tuotteita: {}", foods.size());
        foodRepository.saveAll(foods);
        log.info("Open Food Factsista tallennettiin {} tuotetta.", foods.size());



    }
    private List<Food> readProducts(Path file) throws IOException{
        List<Food> foods = new ArrayList<>();
        Set<String> seenCodes = new HashSet<>();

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
                String name = cols[nameCol].trim();
                if(name.isBlank()){
                    continue;
                }
                BigDecimal protein = parse(cols[proteinCol]);
                BigDecimal kcal = parse(cols[kcalCol]);
                BigDecimal carbs = parse(cols[carbsCol]);
                BigDecimal fat = parse(cols[fatCol]);
                if (kcal == null || protein == null || carbs == null || fat == null) {
                    continue;
                }

                if(!between(kcal, 900) || !between(protein, 100)
                        || !between(carbs, 100) || !between(fat, 100)){
                   continue;

                }

                String code = cols[codeCol].trim();
                if (code.isBlank() || !seenCodes.add(code)) {
                    continue;
                }
                String brand = cols[brandCol].trim();

                foods.add(new Food(
                        "off",
                        code,
                        limit(name, 255),
                        brand.isBlank() ? null : limit(brand, 255),
                        round(kcal),
                        round(protein),
                        round(carbs),
                        round(fat)
                ));

            }

        }
        return foods;
    }
    private BufferedReader openGzip(Path file) throws IOException{
        InputStream in = new GZIPInputStream(Files.newInputStream(file));
        return new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
    }
    private static BigDecimal parse(String value){
        if(value == null || value.isBlank()) {
            return null;
        }
        try{
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    private static boolean between(BigDecimal value, int max) {
        return value.signum() >= 0 && value.compareTo(BigDecimal.valueOf(max)) <= 0;
    }

    private static String limit(String text, int maxLength) {
        return text.length() <= maxLength ? text : text.substring(0, maxLength);
    }

    private static BigDecimal round(BigDecimal value){
        return value.setScale(2, RoundingMode.HALF_UP);
    }



}
