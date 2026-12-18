package io.github.miskaminkkinen.server;

import io.github.miskaminkkinen.server.food.Food;
import io.github.miskaminkkinen.server.food.FoodRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
public class FoodController {

    private final FoodRepository foodRepository;

    public FoodController(FoodRepository foodRepository){
        this.foodRepository = foodRepository;
    }

    @GetMapping
    public List<Food> search(@RequestParam String q){
        String query = q.trim();
        if(query.length() < 2){
            return List.of();
        }
        return foodRepository.search(query);
    }

}
