package com.smartcityguide.service;

import com.smartcityguide.entity.Favourite;
import java.util.List;

public interface FavouriteService {
    boolean toggleFavourite(Long placeId, String username);
    List<Favourite> getUserFavourites(String username);
    boolean isFavourite(Long placeId, String username);
}
