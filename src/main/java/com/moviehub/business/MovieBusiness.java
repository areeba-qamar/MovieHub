package com.moviehub.business;

import com.moviehub.dto.ApiResponseDTO;
import com.moviehub.dto.MovieDataDTO;
import com.moviehub.dto.MovieResponseDTO;
import com.moviehub.entity.MovieEntity;
import com.moviehub.entity.UserEntity;
import com.moviehub.repository.MovieRepository;
import com.moviehub.repository.UserRepository;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpEntity;
import java.util.Optional;




@Component
public class MovieBusiness {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private UserRepository userRepository;


    //using api key //

   /* @Value("${tmdb.api.key}")
    private String apiKey; */

    //using JWT Token//

    @Value("${tmdb.api.token}")
    private String apiToken;

    @Value("${tmdb.api.baseurl}")
    private String baseUrl;


    public ApiResponseDTO getMoviesFromDb(String category) {

        System.out.println("=====================");
        try {
            List<MovieEntity> entities = movieRepository.findByCategoryContainingIgnoreCase(category);
            // map entities -> MovieResponseDTO
            System.out.println("test");
            List<MovieResponseDTO> dtoList = new ArrayList<>();
            if(!entities.isEmpty()) {
                System.out.println("test1");
                for (MovieEntity e : entities) {
                    System.out.println("test.....");
                    MovieResponseDTO dto = new MovieResponseDTO(
                            e.getId(),
                            e.getOriginalTitle(),
                            e.getOverview(),
                            category
                    );
                    dtoList.add(dto);
                }
            }else {
                System.out.println("test");

                return  fetchMovies(category);
            }
            MovieDataDTO data = new MovieDataDTO(dtoList);
            System.out.println("data: "+ data.toString());
            return new ApiResponseDTO("200", "Success", data);
        } catch (Exception ex) {
            return new ApiResponseDTO("500", "Error: " + ex.getMessage(), null);
        }
    }


    // Generic method to fetch movies by category (popular, top_rated, upcoming, now_playing, etc.)
    public ApiResponseDTO fetchMovies(String category) {
        System.out.println("fetchMovies");

        try {

            //Retrieving data using rest template//


            // Using api key //

            RestTemplate restTemplate = new RestTemplate();
            /*String url = baseUrl + category + "?api_key=" + apiKey;
            String response = restTemplate.getForObject(url, String.class);
            System.out.println("Response: " + response); */

            //using JWT Token //
            String url = baseUrl + category;
            System.out.println("API URL =========: " +url);

            // set JWT tokens in headers //

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiToken);
            headers.set("Accept", "application/json");

            System.out.println("API Headers  =========: " +headers);

            // Combine url and header //

            HttpEntity<String> entity = new HttpEntity<>(headers);


            // --- Make API Call with Headers ---
            String response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    String.class
            ).getBody();

            System.out.println("API Final Response =========: " +response);

            //Parse JSON List//

            List<MovieResponseDTO> movieList = parseMoviesFromJson(response);


            System.out.println("Came out after taking result from parseMoviesFromJson  =========: " +movieList);


            //Save to DB

            saveMoviesToDb(movieList, category);


            //pass list of movies into data DTO//
            System.out.println(" Now passing list of movies into data DTO// =========: ");

            MovieDataDTO data = new MovieDataDTO(movieList);


            System.out.println(" Final Response >>>>>>>>>>>>>>>>>: " + data);

            //Api response DTO for final response//

            return new ApiResponseDTO("200", "Success", data);


        } catch (Exception e) {
            // Error case : ApiResponseDTO with description error //
            System.out.println(" Exception Response " );

            return new ApiResponseDTO("500", "Error: " + e.getMessage(), null);
        }

    }

    //converting the response into jason object//
    //make a list of retrieved data//

    private List<MovieResponseDTO> parseMoviesFromJson(String response) {

        System.out.println(" Enter in json parser method to convert the Response in json  " );


        JSONObject json = new JSONObject(response);
        JSONArray results = json.getJSONArray("results");

        System.out.println(" Entering in json parser method " + results.toString());

        List<MovieResponseDTO> movieList = new ArrayList<>();
        for (int i = 0; i < results.length(); i++) {
            JSONObject m = results.getJSONObject(i);
            MovieResponseDTO movie = new MovieResponseDTO(
                    m.getInt("id"),
                    m.getString("original_title"),
                    m.getString("overview"),
                    null

            );

            System.out.println("  save movie list in  db before returning the final result " + movie);

            movieList.add(movie);
        }
        return movieList;
    }

    //Method to save movies to DB//

    public void saveMoviesToDb(List<MovieResponseDTO> movieList, String category) {


        System.out.println("Enter in Method for save movies list to DB =========: ");

        for (MovieResponseDTO dto : movieList) {

            // Step 1: Check if movie already exists
            Optional<MovieEntity> existing = movieRepository.findById(dto.getId());
            System.out.println(" Check if movie are existing : " + existing);

            if (existing.isPresent()) {

                // if movie already exists then skip that movie
                continue;

            }else{
                MovieEntity newMovie = new MovieEntity(
                        dto.getId(),
                        dto.getOriginal_title(),
                        dto.getOverview(),
                        category  // set category manually
                );

                movieRepository.save(newMovie);
                System.out.println("Saved NEW movie =======> " + newMovie);
            }

                // Step 2: Update categories only if not already added !

                //String oldCat = movie.getCategory();

                //String oldCat = movie.toString();

              //  System.out.println(" OLD Category : " + oldCat);


             //   if (!oldCat.contains(category)) {
              //      movie.setCategory(oldCat + "," + category);
              //  }

        }
    }

    public ApiResponseDTO addMovieToDb(MovieResponseDTO dto) {
        MovieEntity entity = new MovieEntity(
                dto.getId(),
                dto.getOriginal_title(),
                dto.getOverview(),
                dto.getCategory()

        );
        movieRepository.save(entity);
        return new ApiResponseDTO("200", "Movie added successfully", null);
    }

    public ApiResponseDTO updateMovieInDb(int id, MovieResponseDTO dto) {
        Optional<MovieEntity> opt = movieRepository.findById(id);
        if (opt.isPresent()) {
            MovieEntity movie = opt.get();
            movie.setOriginalTitle(dto.getOriginal_title());
            movie.setOverview(dto.getOverview());
            movieRepository.save(movie);
            return new ApiResponseDTO("200", "Movie updated successfully", null);
        } else {
            return new ApiResponseDTO("404", "Movie not found", null);
        }
    }

    public ApiResponseDTO deleteMovieFromDb(int id) {

        System.out.println("Enter in Method for delete movie from DB =========: ");
        if (movieRepository.existsById(id)) {
            movieRepository.deleteById(id);
            return new ApiResponseDTO("200", "Movie deleted successfully", null);
        } else {
            return new ApiResponseDTO("404", "Movie not found", null);
        }
    }

    // Search movies by title
    public ApiResponseDTO searchMovies(String query) {

        List<MovieEntity> results = movieRepository.findByOriginalTitleContainingIgnoreCase(query);

        if (results == null || results.isEmpty()) {
            // No movie found
            return new ApiResponseDTO(
                    "404",
                    "Movie not found",
                    null
            );
        }

        // If movies found → convert to DTO list
        List<MovieResponseDTO> dtoList = new ArrayList<>();

        for (MovieEntity e : results) {
            dtoList.add(new MovieResponseDTO(
                    e.getId(),
                    e.getOriginalTitle(),
                    e.getOverview(),
                    e.getCategory()
            ));
        }

        MovieDataDTO data = new MovieDataDTO(dtoList);

        return new ApiResponseDTO(
                "200",
                "Success",
                data
        );
    }


    /** Add movie to user's favourites **/
    public String addToFavourites(Long userId, Integer movieId) {
        Optional<UserEntity> userOpt = userRepository.findById(userId);
        Optional<MovieEntity> movieOpt = movieRepository.findById(movieId);

        if (userOpt.isPresent() && movieOpt.isPresent()) {
            UserEntity user = userOpt.get();
            MovieEntity movie = movieOpt.get();

            if (user.getFavourites() == null) {
                user.setFavourites(new ArrayList<>());
            }

            if (!user.getFavourites().contains(movie)) {
                user.getFavourites().add(movie);
                userRepository.save(user);
            }

            return "Movie added to favourites!";
        } else {
            return "User or Movie not found!";
        }
    }

    /** Get user's favourite movies **/
    public List<MovieEntity> getFavourites(Long userId) {
        Optional<UserEntity> userOpt = userRepository.findById(userId);
        return userOpt.map(user -> {
                    List<MovieEntity> favs = user.getFavourites();
                    return favs != null ? favs : new ArrayList<MovieEntity>();
                })
                .orElse(new ArrayList<MovieEntity>());
    }//

}











