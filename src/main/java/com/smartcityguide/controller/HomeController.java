package com.smartcityguide.controller;

import com.smartcityguide.service.CityService;
import com.smartcityguide.service.PlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CityService cityService;
    private final PlaceService placeService;

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("featuredCities", cityService.findFeatured());
        model.addAttribute("featuredPlaces", placeService.findFeaturedPlaces());
        model.addAttribute("cityCount", cityService.count());
        model.addAttribute("placeCount", placeService.count());
        return "public/home";
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String q, Model model) {
        if (q != null && !q.isBlank()) {
            model.addAttribute("cities", cityService.search(q));
            model.addAttribute("query", q);
        }
        return "public/search";
    }

    @GetMapping("/about")
    public String about() {
        return "public/about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "public/contact";
    }

    @GetMapping("/map")
    public String map(Model model) {
        model.addAttribute("cities", cityService.findAll());
        return "public/map";
    }
}
