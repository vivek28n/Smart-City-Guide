package com.smartcityguide.controller;

import com.smartcityguide.entity.City;
import com.smartcityguide.service.CategoryService;
import com.smartcityguide.service.CityService;
import com.smartcityguide.service.PlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cities")
@RequiredArgsConstructor
public class CityController {

    private final CityService cityService;
    private final PlaceService placeService;
    private final CategoryService categoryService;

    @GetMapping
    public String listCities(@RequestParam(required = false) String q, Model model) {
        if (q != null && !q.isBlank()) {
            model.addAttribute("cities", cityService.search(q));
            model.addAttribute("query", q);
        } else {
            model.addAttribute("cities", cityService.findAll());
        }
        return "public/cities";
    }

    @GetMapping("/{id}")
    public String cityDetail(@PathVariable Long id, Model model) {
        City city = cityService.findById(id);
        model.addAttribute("city", city);
        model.addAttribute("featuredPlaces", placeService.findFeaturedByCity(id));
        model.addAttribute("categories", categoryService.findAll());
        return "public/city-detail";
    }
}
