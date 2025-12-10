package com.moviehub.controller;

import com.moviehub.business.MovieBusiness;
import com.moviehub.dto.ApiResponseDTO;
import com.moviehub.dto.MovieDataDTO;
import com.moviehub.dto.MovieResponseDTO;
import com.moviehub.entity.MovieEntity;
import com.moviehub.service.MovieService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movies")
public class MovieController {

    @Autowired
    private MovieService movieService;
    @Autowired
    private MovieBusiness movieBusiness;


    @GetMapping("/{category}")
    public ApiResponseDTO FetchMovies(@PathVariable String category) {


        System.out.println("fetchMovies------------- IN controller " + movieService.getMoviesByCategory(category));

        return movieService.getMoviesByCategory(category);
       // ApiResponseDTO jsonObjectresponseMovies;
       // jsonObjectresponseMovies = movieService.getMoviesByCategory(category);

      //  return jsonObjectresponseMovies;
        //return movieService.getMoviesByCategory(category);
    }
    // CREATE movie (Admin only)
    @PostMapping("/add")
    public ApiResponseDTO addMovie(@RequestBody MovieResponseDTO movie) {
        return movieService.addMovie(movie);
    }

    // UPDATE movie (Admin only)
    @PutMapping("/{id}")
    public ApiResponseDTO updateMovie(@PathVariable int id, @RequestBody MovieResponseDTO movie) {
        return movieService.updateMovie(id, movie);
    }

    // DELETE movie (Admin only)
    @DeleteMapping("/{id}")
    public ApiResponseDTO deleteMovie(@PathVariable int id) {
        return movieService.deleteMovie(id);
    }

    // ================= New Endpoints for Users =================

    // Search movies (all roles)
    @GetMapping("/search")
    public ApiResponseDTO searchMovies(@RequestParam String query) {
        return movieService.searchMovies(query);
    }

    // Add movie to favourites (all roles)
    @PostMapping("/favourites")
    public String addToFavourites(@RequestParam Long userId, @RequestParam Integer movieId) {
        return movieService.addToFavourites(userId, movieId);
    }

    // Get user favourites (all roles)
    @GetMapping("/favourites")
    public List<MovieEntity> getFavourites(@RequestParam Long userId) {
        return movieService.getFavourites(userId);
    }


}


