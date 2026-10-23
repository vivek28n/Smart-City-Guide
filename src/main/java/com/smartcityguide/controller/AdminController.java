package com.smartcityguide.controller;

import com.smartcityguide.entity.*;
import com.smartcityguide.repository.CityFacilityRepository;
import com.smartcityguide.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final CityService cityService;
    private final PlaceService placeService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;
    private final TripService tripService;
    private final CityFacilityRepository facilityRepository;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("userCount", userService.countUsers());
        model.addAttribute("cityCount", cityService.count());
        model.addAttribute("placeCount", placeService.count());
        model.addAttribute("tripCount", tripService.count());
        model.addAttribute("reviewCount", reviewService.count());
        model.addAttribute("recentReviews", reviewService.findAll(PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt"))));
        return "admin/dashboard";
    }

    // ── Cities ────────────────────────────────────────────────────────
    @GetMapping("/cities")
    public String manageCities(Model model) {
        model.addAttribute("cities", cityService.findAll());
        model.addAttribute("newCity", new City());
        return "admin/cities";
    }

    @PostMapping("/cities/save")
    public String saveCity(@ModelAttribute City city, RedirectAttributes ra) {
        cityService.save(city);
        ra.addFlashAttribute("successMessage", "City saved successfully.");
        return "redirect:/admin/cities";
    }

    @GetMapping("/cities/edit/{id}")
    public String editCity(@PathVariable Long id, Model model) {
        model.addAttribute("city", cityService.findById(id));
        return "admin/city-form";
    }

    @PostMapping("/cities/delete/{id}")
    public String deleteCity(@PathVariable Long id, RedirectAttributes ra) {
        cityService.delete(id);
        ra.addFlashAttribute("successMessage", "City removed.");
        return "redirect:/admin/cities";
    }

    // ── Places ────────────────────────────────────────────────────────
    @GetMapping("/places")
    public String managePlaces(Model model) {
        model.addAttribute("places", placeService.findWithFilters(null, null, null,
                PageRequest.of(0, 50, Sort.by("name"))));
        model.addAttribute("newPlace", new Place());
        model.addAttribute("cities", cityService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/places";
    }

    @GetMapping("/places/new")
    public String newPlaceForm(Model model) {
        model.addAttribute("place", new Place());
        model.addAttribute("cities", cityService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/place-form";
    }

    @GetMapping("/places/edit/{id}")
    public String editPlace(@PathVariable Long id, Model model) {
        model.addAttribute("place", placeService.findById(id));
        model.addAttribute("cities", cityService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/place-form";
    }

    @PostMapping("/places/save")
    public String savePlace(@ModelAttribute Place place,
                            @RequestParam Long cityId,
                            @RequestParam(required = false) Long categoryId,
                            RedirectAttributes ra) {
        place.setCity(cityService.findById(cityId));
        if (categoryId != null) place.setCategory(categoryService.findById(categoryId));
        placeService.save(place);
        ra.addFlashAttribute("successMessage", "Place saved successfully.");
        return "redirect:/admin/places";
    }

    @PostMapping("/places/delete/{id}")
    public String deletePlace(@PathVariable Long id, RedirectAttributes ra) {
        placeService.delete(id);
        ra.addFlashAttribute("successMessage", "Place removed.");
        return "redirect:/admin/places";
    }

    // ── Categories ────────────────────────────────────────────────────
    @GetMapping("/categories")
    public String manageCategories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("newCategory", new Category());
        return "admin/categories";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@ModelAttribute Category category, RedirectAttributes ra) {
        categoryService.save(category);
        ra.addFlashAttribute("successMessage", "Category saved.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes ra) {
        categoryService.delete(id);
        ra.addFlashAttribute("successMessage", "Category deleted.");
        return "redirect:/admin/categories";
    }

    // ── Reviews ───────────────────────────────────────────────────────
    @GetMapping("/reviews")
    public String manageReviews(Model model) {
        model.addAttribute("reviews", reviewService.findAll(PageRequest.of(0, 50, Sort.by(Sort.Direction.DESC, "createdAt"))));
        return "admin/reviews";
    }

    @PostMapping("/reviews/delete/{id}")
    public String deleteReview(@PathVariable Long id, RedirectAttributes ra) {
        reviewService.deleteReview(id, "admin", true);
        ra.addFlashAttribute("successMessage", "Review removed.");
        return "redirect:/admin/reviews";
    }

    // ── Users ─────────────────────────────────────────────────────────
    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.deleteUser(id);
        ra.addFlashAttribute("successMessage", "User deleted.");
        return "redirect:/admin/users";
    }
}
