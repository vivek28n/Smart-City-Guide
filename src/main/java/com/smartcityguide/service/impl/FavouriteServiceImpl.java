package com.smartcityguide.service.impl;

import com.smartcityguide.entity.Favourite;
import com.smartcityguide.entity.Place;
import com.smartcityguide.entity.User;
import com.smartcityguide.exception.ResourceNotFoundException;
import com.smartcityguide.repository.FavouriteRepository;
import com.smartcityguide.repository.PlaceRepository;
import com.smartcityguide.repository.UserRepository;
import com.smartcityguide.service.FavouriteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavouriteServiceImpl implements FavouriteService {

    private final FavouriteRepository favouriteRepository;
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;

    @Override
    @Transactional
    public boolean toggleFavourite(Long placeId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new ResourceNotFoundException("Place", placeId));

        if (favouriteRepository.existsByUserIdAndPlaceId(user.getId(), placeId)) {
            favouriteRepository.deleteByUserIdAndPlaceId(user.getId(), placeId);
            log.info("Removed favourite: user={} place={}", username, placeId);
            return false; // removed
        } else {
            Favourite fav = Favourite.builder().user(user).place(place).build();
            favouriteRepository.save(fav);
            log.info("Added favourite: user={} place={}", username, placeId);
            return true; // added
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Favourite> getUserFavourites(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return favouriteRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFavourite(Long placeId, String username) {
        return userRepository.findByUsername(username)
                .map(u -> favouriteRepository.existsByUserIdAndPlaceId(u.getId(), placeId))
                .orElse(false);
    }
}
