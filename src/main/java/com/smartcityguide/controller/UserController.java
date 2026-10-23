package com.smartcityguide.controller;

import com.smartcityguide.dto.ReviewRequest;
import com.smartcityguide.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FavouriteService favouriteService;
    private final ReviewService reviewService;
    private final TripService tripService;

    // ── Profile ───────────────────────────────────────────────────────
    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails ud, Model model) {
        var user = userService.getCurrentUser(ud.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("trips", tripService.getUserTrips(ud.getUsername()));
        model.addAttribute("reviews", reviewService.findByUser(ud.getUsername()));
        model.addAttribute("favourites", favouriteService.getUserFavourites(ud.getUsername()));
        return "user/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails ud,
                                @RequestParam String fullName,
                                @RequestParam(required = false) String phone,
                                RedirectAttributes ra) {
        var user = userService.getCurrentUser(ud.getUsername());
        userService.updateProfile(user.getId(), fullName, phone);
        ra.addFlashAttribute("successMessage", "Profile updated successfully.");
        return "redirect:/profile";
    }

    // ── Favourites ────────────────────────────────────────────────────
    @GetMapping("/favourites")
    public String favourites(@AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("favourites", favouriteService.getUserFavourites(ud.getUsername()));
        return "user/favourites";
    }

    @PostMapping("/favourites/toggle/{placeId}")
    public String toggleFavourite(@PathVariable Long placeId,
                                  @AuthenticationPrincipal UserDetails ud,
                                  @RequestHeader(value = "Referer", defaultValue = "/places") String referer,
                                  RedirectAttributes ra) {
        boolean added = favouriteService.toggleFavourite(placeId, ud.getUsername());
        ra.addFlashAttribute("successMessage", added ? "Added to favourites!" : "Removed from favourites.");
        return "redirect:" + referer;
    }

    // ── Reviews ───────────────────────────────────────────────────────
    @PostMapping("/reviews/add")
    public String addReview(@Valid @ModelAttribute ReviewRequest request,
                            BindingResult result,
                            @AuthenticationPrincipal UserDetails ud,
                            RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("reviewError", "Invalid review. Please check your input.");
        } else {
            try {
                reviewService.addReview(request, ud.getUsername());
                ra.addFlashAttribute("successMessage", "Review submitted successfully!");
            } catch (Exception e) {
                ra.addFlashAttribute("reviewError", e.getMessage());
            }
        }
        return "redirect:/places/" + request.getPlaceId();
    }

    @PostMapping("/reviews/delete/{id}")
    public String deleteReview(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails ud,
                               @RequestHeader(value = "Referer", defaultValue = "/profile") String referer,
                               RedirectAttributes ra) {
        reviewService.deleteReview(id, ud.getUsername(), false);
        ra.addFlashAttribute("successMessage", "Review deleted.");
        return "redirect:" + referer;
    }
}
