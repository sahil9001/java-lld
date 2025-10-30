package lld;

import java.time.LocalDateTime;
import java.util.*;

public class movie_booking {
    
}


class Movie {
    private String movieId;
    private String title; 
    private String language;
    private int duration;

    public Movie(String movieId, String title, String language, int duration) {
        this.movieId = movieId;
        this.title = title;
        this.language = language;
        this.duration = duration;
    }

    public String getMovieId() {
        return this.movieId; 
    }
    public String getTitle() {
        return this.title; 
    }
    public String getLanguage() {
        return this.language; 
    }
    public int getDuration() {
        return this.duration; 
    }
    
}

class CinemaHall {
    private String hallId;
    private String name;
    private String city;
    private List<Show> shows = new ArrayList<>();

    public void addShow(Show show) {
        shows.add(show);
        ShowPublisher.getInstance().notifyObservers(show); // notify all observers
    }

    public List<Show> getShows() {
        return shows;
    }
}

class Show {
    private String showId;
    private Movie movie;
    private CinemaHall cinemaHall;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<Seat> seats = new ArrayList<>();

    public Show(String showId, Movie movie, CinemaHall hall, LocalDateTime start, LocalDateTime end, int totalSeats) {
        this.showId = showId;
        this.movie = movie;
        this.cinemaHall = hall;
        this.startTime = start;
        this.endTime = end;
        for (int i = 1; i <= totalSeats; i++) seats.add(new Seat(i));
    }

    public List<Seat> getAvailableSeats() {
        return seats.stream().filter(Seat::isAvailable).toList();
    }
}

enum SeatStatus { AVAILABLE, BOOKED }

class Seat {
    private int seatNumber;
    private SeatStatus status = SeatStatus.AVAILABLE;

    public Seat(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public boolean isAvailable() {
        return status == SeatStatus.AVAILABLE;
    }

    public void book() {
        status = SeatStatus.BOOKED;
    }

    public void cancel() {
        status = SeatStatus.AVAILABLE;
    }
}
enum BookingStatus {
    CONFIRMED, CANCELLED
}
class Booking {
    private String bookingId;
    private User user;
    private List<Seat> seats;
    private Show show;
    private BookingStatus status = BookingStatus.CONFIRMED;

    public Booking(String id, User user, Show show, List<Seat> seats) {
        this.bookingId = id;
        this.user = user;
        this.show = show;
        this.seats = seats;
    }

    public void cancel() {
        for (Seat seat : seats) seat.cancel();
        status = BookingStatus.CANCELLED;
    }
}


class User {
    private String userId;
    private String name;

    public Booking bookTicket(Show show, List<Integer> seatNumbers) {
        List<Seat> bookedSeats = new ArrayList<>();
        for (Seat seat : show.getAvailableSeats()) {
            if (seatNumbers.contains(seat.getSeatNumber())) {
                seat.book();
                bookedSeats.add(seat);
            }
        }
        return new Booking(UUID.randomUUID().toString(), this, show, bookedSeats);
    }

    public void cancelBooking(Booking booking) {
        booking.cancel();
    }
}


interface Observer {
    void update(Show show);
}

interface Subject {
    void addObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers(Show show);
}

class ShowPublisher implements Subject {
    private static ShowPublisher instance = new ShowPublisher();
    private List<Observer> observers = new ArrayList<>();

    private ShowPublisher() {}

    public static ShowPublisher getInstance() {
        return instance;
    }

    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(Show show) {
        for (Observer obs : observers) {
            obs.update(show);
        }
    }
}


class MovieSearchService implements Observer {
    private Map<String, List<CinemaHall>> movieToCinemas = new HashMap<>();

    @Override
    public void update(Show show) {
        movieToCinemas.computeIfAbsent(show.getMovie().getTitle(), k -> new ArrayList<>())
                      .add(show.getHall());
    }

    public List<CinemaHall> getCinemasByMovie(String movieTitle) {
        return movieToCinemas.getOrDefault(movieTitle, List.of());
    }
}

class CinemaShowService implements Observer {
    private Map<String, List<Show>> cinemaToShows = new HashMap<>();

    @Override
    public void update(Show show) {
        cinemaToShows.computeIfAbsent(show.getHall().getHallId(), k -> new ArrayList<>()).add(show);
    }

    public List<Show> getShowsForCinema(String hallId) {
        return cinemaToShows.getOrDefault(hallId, List.of());
    }
}
