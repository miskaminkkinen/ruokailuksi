package io.github.miskaminkkinen.server.food;
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import static java.lang.Math.round;

@Component
@ConditionalOnProperty(name="fineli.import-dir")

public class FineliImporter implements CommandLineRunner{

    private static final Logger log = LoggerFactory.getLogger(FineliImporter.class);
    private static final Set<String> NEEDED = Set.of("ENERC", "PROT", "CHOAVL", "FAT");
    private static final BigDecimal KJ_PER_KCAL = new BigDecimal("4.184");
    private final FoodRepository foodRepository;
    private final Path importDir;

    public FineliImporter(FoodRepository foodrepository, @Value("${fineli.import-dir}") String importDir){
        this.foodRepository = foodrepository;
        this.importDir = Path.of(importDir);
    }

    @Override
    public void run(String... args) throws IOException {
        log.info("Fineli-tuonti käynnistyi. Kansio:{}", importDir);

        if(foodRepository.existsBySource("fineli")){
            log.info("Finelin data on jo tietokannassa, tuontia ei voi tehdä");
            return;
        }

        Map<String, Map<String, BigDecimal>> nutrients =
                readNutrients(importDir.resolve("component_value.csv"));
        List<Food> foods = readFoods(importDir.resolve("food.csv"),nutrients);
        log.info("Tuotavia ruokia: {}", foods.size());

        for(Food food: foods.subList(0,5)){
            log.info("{} | {} kcal | P {} | H {} | R {}",
            food.getName(), food.getKcal(), food.getProtein(), food.getCarbs(), food.getFat());
        }
        log.info("Ravintoarvoja löytyi {} ruoalle", nutrients.size());
        log.info("Esimerkki, ruoka 1: {}", nutrients.get("1"));
        foodRepository.saveAll(foods);
        log.info("Finelistä tallennettin {} ruoka ainetta.", foods.size());
    }
    private Map<String, Map<String, BigDecimal>> readNutrients(Path file) throws IOException {
        Map<String, Map<String, BigDecimal>> result = new HashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.ISO_8859_1)) {
            reader.readLine();

            String line;
            while ((line = reader.readLine()) != null) {
                String[] cols = line.split(";", -1);
                String foodId = cols[0];
                String code = cols[1];
                String value = cols[2];

                if (!NEEDED.contains(code) || value.isBlank()) {
                    continue;
                }
                BigDecimal number = new BigDecimal(value.replace(",", "."));
                result.computeIfAbsent(foodId, id -> new HashMap<>()).put(code, number);
            }

        }

        return result;
    }
    private List<Food> readFoods(Path file, Map<String, Map<String,BigDecimal>> nutrients)
        throws IOException {
        List<Food> foods = new ArrayList<>();
        try(BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.ISO_8859_1)){
            reader.readLine();

            String line;
            while ((line = reader.readLine()) != null){
                String[] cols = line.split(";", -1);
                String foodId = cols[0];
                String name = cols[1];
                Map<String, BigDecimal> values = nutrients.get(foodId);
                if(values == null || !values.keySet().containsAll(NEEDED) ){
                    continue;
                }
                
                BigDecimal kcal = values.get("ENERC").divide(KJ_PER_KCAL,2, RoundingMode.HALF_UP);
                foods.add(new Food(
                        "fineli",
                        foodId,
                        prettify(name),
                        null,
                        kcal,
                        round(values.get("PROT")),
                        round(values.get("CHOAVL")),
                        round(values.get("FAT"))
                ));
                


            }
        }
        return foods;
    }
    private static BigDecimal round(BigDecimal value){
        return value.setScale(2, RoundingMode.HALF_UP);
    }
    private static String prettify(String name){
        String lower = name.toLowerCase(Locale.of("fi"));
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);

    }

    }




