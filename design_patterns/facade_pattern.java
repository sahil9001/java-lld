package design_patterns;


public class facade_pattern {
    public static void main(String[] args) {
        DVDPlayer dvd = new DVDPlayer();
        Projector projector = new Projector();
        SoundSystem sound = new SoundSystem();
        HomeTheater theater = new HomeTheater(dvd, projector, sound);
        theater.watchMovie("movieee");
    }
}


class DVDPlayer {
    public void on() {
        System.out.println("DVD Player ON");
    }
    public void play(String movie) {
        System.out.println("Playing movie: " + movie);
    }
    public void off() {
        System.out.println("DVD Player OFF");
    }
}

class Projector {
    public void on() {
        System.out.println("Projector ON");
    }
    public void setInput(String source) {
        System.out.println("Projector source set to: " + source);
    }
    public void off() {
        System.out.println("Projector OFF");
    }
}

class SoundSystem {
    public void on() {
        System.out.println("Sound System ON");
    }
    public void setVolume(int level) {
        System.out.println("Sound volume set to " + level);
    }
    public void off() {
        System.out.println("Sound System OFF");
    }
}


class HomeTheater {
    private DVDPlayer dvdPlayer;
    private Projector projector;
    private SoundSystem soundSystem;

    public HomeTheater(DVDPlayer dvdPlayer, Projector projector, SoundSystem soundSystem) {
        this.dvdPlayer = dvdPlayer;
        this.projector = projector;
        this.soundSystem = soundSystem;
    }

     public void watchMovie(String movie) {
        System.out.println("\n🎬 Get ready to watch a movie...");
        projector.on();
        projector.setInput("DVD Player");
        soundSystem.on();
        soundSystem.setVolume(8);
        dvdPlayer.on();
        dvdPlayer.play(movie);
        System.out.println("Movie is now playing! 🍿");
    }
}