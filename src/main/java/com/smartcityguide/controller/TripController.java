package com.smartcityguide.controller;

import com.smartcityguide.dto.TripRequest;
import com.smartcityguide.service.CityService;
import com.smartcityguide.service.PlaceService;
import com.smartcityguide.service.TripService;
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
@RequestMapping("/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;
    private final CityService cityService;
    private final PlaceService placeService;

    @GetMapping
    public String myTrips(@AuthenticationPrincipal UserDetails ud, Model model) {
        model.addAttribute("trips", tripService.getUserTrips(ud.getUsername()));
        return "user/trips";
    }

    @GetMapping("/new")
    public String newTripForm(Model model) {
        model.addAttribute("tripRequest", new TripRequest());
        model.addAttribute("cities", cityService.findAll());
        return "user/trip-form";
    }

    @PostMapping("/new")
    public String createTrip(@Valid @ModelAttribute TripRequest request,
                             BindingResult result,
                             @AuthenticationPrincipal UserDetails ud,
                             Model model,
                             RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("cities", cityService.findAll());
            return "user/trip-form";
        }
        try {
            var trip = tripService.createTrip(request, ud.getUsername());
            ra.addFlashAttribute("successMessage", "Trip '" + trip.getName() + "' created!");
            return "redirect:/trips/" + trip.getId();
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("cities", cityService.findAll());
            return "user/trip-form";
        }
    }

    @GetMapping("/{id}")
    public String tripDetail(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails ud,
                             Model model) {
        var trip = tripService.findByIdForUser(id, ud.getUsername());
        model.addAttribute("trip", trip);
        // Get places from the trip's city for adding to itinerary
        if (trip.getCity() != null) {
            model.addAttribute("cityPlaces",
                placeService.findWithFilters(trip.getCity().getId(), null, null,
                    org.springframework.data.domain.PageRequest.of(0, 50)));
        }
        return "user/trip-detail";
    }

    @PostMapping("/{id}/add-place")
    public String addPlace(@PathVariable Long id,
                           @RequestParam Long placeId,
                           @RequestParam(defaultValue = "1") int dayNumber,
                           @AuthenticationPrincipal UserDetails ud,
                           RedirectAttributes ra) {
        try {
            tripService.addPlace(id, placeId, dayNumber, ud.getUsername());
            ra.addFlashAttribute("successMessage", "Place added to itinerary!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/trips/" + id;
    }

    @PostMapping("/{id}/remove-place")
    public String removePlace(@PathVariable Long id,
                              @RequestParam Long placeId,
                              @AuthenticationPrincipal UserDetails ud,
                              RedirectAttributes ra) {
        tripService.removePlace(id, placeId, ud.getUsername());
        ra.addFlashAttribute("successMessage", "Place removed from itinerary.");
        return "redirect:/trips/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteTrip(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails ud,
                             RedirectAttributes ra) {
        tripService.deleteTrip(id, ud.getUsername());
        ra.addFlashAttribute("successMessage", "Trip deleted.");
        return "redirect:/trips";
    }
}
