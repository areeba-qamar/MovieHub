package com.moviehub.service;

import com.moviehub.business.MovieBusiness;
import com.moviehub.dto.ApiResponseDTO;
import com.moviehub.dto.MovieResponseDTO;
import com.moviehub.entity.MovieEntity;
import com.moviehub.entity.UserEntity;
import com.moviehub.repository.MovieRepository;
import com.moviehub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MovieService {

    @Autowired
    private MovieBusiness movieBusiness;

    @Autowired

    private MovieRepository movieRepository;

    @Autowired

    private UserRepository userRepository;


    public ApiResponseDTO fetchMovies(String category) {


        System.out.println("fetchMoviesByCategory");

        return  movieBusiness.fetchMovies(category);

    }

    public ApiResponseDTO getMoviesByCategory(String category) {
            // Return DB result
            return  movieBusiness.getMoviesFromDb(category);

    }
    public ApiResponseDTO addMovie(MovieResponseDTO movie) {
        return movieBusiness.addMovieToDb(movie);
    }

    public ApiResponseDTO updateMovie(int id, MovieResponseDTO movie) {
        return movieBusiness.updateMovieInDb(id, movie);
    }

    public ApiResponseDTO deleteMovie(int id) {
        return movieBusiness.deleteMovieFromDb(id);
    }

    public ApiResponseDTO searchMovies(String query) {
        return movieBusiness.searchMovies(query);
    }

    // Add movie to user's favourites
    public String addToFavourites(Long userId, Integer movieId) {
        return movieBusiness.addToFavourites(userId, movieId);
    }

    // Get user's favourite movies
    public List<MovieEntity> getFavourites(Long userId) {
        return userRepository.findById(userId)
                .map(UserEntity::getFavourites)
                .orElseGet(ArrayList::new);
    }

}

