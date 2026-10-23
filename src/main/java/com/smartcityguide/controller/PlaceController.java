package com.smartcityguide.controller;

import com.smartcityguide.dto.ReviewRequest;
import com.smartcityguide.entity.Place;
import com.smartcityguide.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/places")
@RequiredArgsConstructor
public class PlaceController {

    private final PlaceService placeService;
    private final CityService cityService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;
    private final FavouriteService favouriteService;

    @GetMapping
    public String listPlaces(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "averageRating") String sort,
            Model model) {

        var pageable = PageRequest.of(page, 9, Sort.by(Sort.Direction.DESC, sort));
        var places = placeService.findWithFilters(cityId, categoryId, q, pageable);

        model.addAttribute("places", places);
        model.addAttribute("cities", cityService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("selectedCity", cityId);
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("query", q);
        model.addAttribute("sort", sort);
        return "public/places";
    }

    @GetMapping("/{id}")
    public String placeDetail(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        Place place = placeService.findById(id);
        var reviewPage = reviewService.findByPlace(id, PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")));

        model.addAttribute("place", place);
        model.addAttribute("reviews", reviewPage);
        model.addAttribute("reviewRequest", new ReviewRequest());

        if (userDetails != null) {
            model.addAttribute("isFavourite", favouriteService.isFavourite(id, userDetails.getUsername()));
            model.addAttribute("hasReviewed", reviewService.hasReviewed(id, userDetails.getUsername()));
        }
        return "public/place-detail";
    }
}
