/**
 * MUSIC PLAYLIST MANAGEMENT SYSTEM
 * A complete demonstration of Object-Oriented Programming concepts in Java
 * 
 * OOP Concepts Demonstrated:
 * 1. Encapsulation - Private fields with public getters/setters
 * 2. Inheritance - PremiumUser extends User
 * 3. Abstraction - Abstract MusicPlayer class
 * 4. Polymorphism - Overridden methods
 * 5. Composition - Playlist contains Song objects
 * 6. Method Overloading - Multiple constructors
 * 7. Collections - ArrayList usage
 * 
 * @author College Student
 */

import java.util.*;

// ==================== SONG CLASS ====================
// Encapsulation: private fields, public getters/setters
class Song {
    private String id;
    private String title;
    private String artist;
    private int duration;
    private boolean isFavorite;
    
    // Constructor 1 - Method Overloading
    public Song(String id, String title, String artist, int duration) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.duration = duration;
        this.isFavorite = false;
    }
    
    // Constructor 2 - Method Overloading
    public Song(String id, String title, String artist, int duration, boolean isFavorite) {
        this(id, title, artist, duration);
        this.isFavorite = isFavorite;
    }
    
    // Getters and Setters - Encapsulation
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public int getDuration() { return duration; }
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
    
    public String getFormattedDuration() {
        int minutes = duration / 60;
        int seconds = duration % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
    
    @Override
    public String toString() {
        return title + " - " + artist + " [" + getFormattedDuration() + "]";
    }
}

// ==================== PLAYLIST CLASS ====================
// Composition: Playlist contains Song objects
class Playlist {
    private String name;
    private ArrayList<Song> songs;  // Composition - Playlist owns songs
    
    public Playlist(String name) {
        this.name = name;
        this.songs = new ArrayList<>();
    }
    
    public String getName() { return name; }
    
    // Composition methods
    public void addSong(Song song) {
        if (song != null && !songs.contains(song)) {
            songs.add(song);
        }
    }
    
    public boolean removeSong(Song song) {
        return songs.remove(song);
    }
    
    public ArrayList<Song> getSongs() {
        return new ArrayList<>(songs);  // Return copy for encapsulation
    }
    
    public int getSongCount() {
        return songs.size();
    }
    
    public void displaySongs() {
        if (songs.isEmpty()) {
            System.out.println("  [Empty Playlist]");
        } else {
            for (int i = 0; i < songs.size(); i++) {
                System.out.println("  " + (i+1) + ". " + songs.get(i));
            }
        }
    }
}

// ==================== USER CLASS (BASE) ====================
// Base class for Inheritance
class User {
    protected String username;
    protected ArrayList<Playlist> playlists;
    protected ArrayList<Song> favorites;
    
    public User(String username) {
        this.username = username;
        this.playlists = new ArrayList<>();
        this.favorites = new ArrayList<>();
    }
    
    public String getUsername() { return username; }
    
    public void createPlaylist(String name) {
        Playlist playlist = new Playlist(name);
        playlists.add(playlist);
        System.out.println("✓ Playlist '" + name + "' created!");
    }
    
    public void deletePlaylist(String name) {
        playlists.removeIf(p -> p.getName().equals(name));
        System.out.println("✓ Playlist deleted!");
    }
    
    public void addToFavorites(Song song) {
        if (!favorites.contains(song)) {
            favorites.add(song);
            song.setFavorite(true);
            System.out.println("✓ Added to favorites: " + song.getTitle());
        }
    }
    
    public void removeFromFavorites(Song song) {
        if (favorites.remove(song)) {
            song.setFavorite(false);
            System.out.println("✓ Removed from favorites: " + song.getTitle());
        }
    }
    
    public ArrayList<Song> getFavorites() {
        return new ArrayList<>(favorites);
    }
    
    // Method to be overridden - Polymorphism
    public String getUserType() {
        return "Free User";
    }
    
    public void showPlaylists() {
        if (playlists.isEmpty()) {
            System.out.println("No playlists yet!");
        } else {
            for (Playlist p : playlists) {
                System.out.println("  📁 " + p.getName() + " (" + p.getSongCount() + " songs)");
            }
        }
    }
    
    public int getMaxPlaylists() {
        return 5; // Free users limit
    }
    
    public boolean canCreatePlaylist() {
        return playlists.size() < getMaxPlaylists();
    }
}

// ==================== PREMIUM USER CLASS ====================
// Inheritance + Polymorphism
class PremiumUser extends User {
    private String subscriptionPlan;
    
    public PremiumUser(String username, String subscriptionPlan) {
        super(username);
        this.subscriptionPlan = subscriptionPlan;
    }
    
    // Polymorphism - Overriding parent method
    public String getUserType() {
        return "Premium User (" + subscriptionPlan + ")";
    }
    
    // Override max playlists - Premium users have unlimited
    public int getMaxPlaylists() {
        return Integer.MAX_VALUE;
    }
    
    // Premium-only feature
    public void createSmartPlaylist(String name, String genre) {
        Playlist playlist = new Playlist(name + " (" + genre + ")");
        playlists.add(playlist);
        System.out.println("✓ Smart playlist '" + name + "' created for genre: " + genre);
    }
    
    public void downloadSong(Song song) {
        System.out.println("⬇️ Downloading: " + song.getTitle() + " (Premium feature)");
    }
}

// ==================== ABSTRACT MUSIC PLAYER ====================
// Abstraction
abstract class MusicPlayer {
    protected Song currentSong;
    protected boolean isPlaying;
    
    public abstract void play(Song song);
    public abstract void pause();
    public abstract void resume();
    public abstract void next();
    public abstract void previous();
    public abstract void stop();
    
    public void showStatus() {
        if (currentSong != null) {
            System.out.println("🎵 Now Playing: " + currentSong.getTitle() + " - " + currentSong.getArtist());
            System.out.println("   Status: " + (isPlaying ? "▶️ PLAYING" : "⏸️ PAUSED"));
        } else {
            System.out.println("No song playing");
        }
    }
}

// ==================== BASIC MUSIC PLAYER ====================
// Implementing abstract class
class BasicMusicPlayer extends MusicPlayer {
    private ArrayList<Song> queue;
    private int currentIndex;
    
    public BasicMusicPlayer() {
        this.queue = new ArrayList<>();
        this.currentIndex = -1;
    }
    
    public void setQueue(ArrayList<Song> songs) {
        this.queue = new ArrayList<>(songs);
        this.currentIndex = -1;
    }
    
    public void addToQueue(Song song) {
        queue.add(song);
    }
    
    public void clearQueue() {
        queue.clear();
        currentIndex = -1;
        currentSong = null;
        isPlaying = false;
    }
    
    public void play(Song song) {
        int index = queue.indexOf(song);
        if (index != -1) {
            currentIndex = index;
        } else {
            // If song not in queue, add it
            queue.add(song);
            currentIndex = queue.size() - 1;
        }
        this.currentSong = song;
        this.isPlaying = true;
        System.out.println("▶️ Playing: " + song.getTitle());
    }
    
    public void pause() {
        if (isPlaying) {
            isPlaying = false;
            System.out.println("⏸️ Paused");
        }
    }
    
    public void resume() {
        if (!isPlaying && currentSong != null) {
            isPlaying = true;
            System.out.println("▶️ Resumed: " + currentSong.getTitle());
        }
    }
    
    public void next() {
        if (queue.isEmpty()) {
            System.out.println("Queue is empty");
            return;
        }
        if (currentIndex == -1 && !queue.isEmpty()) {
            currentIndex = 0;
        } else {
            currentIndex = (currentIndex + 1) % queue.size();
        }
        play(queue.get(currentIndex));
    }
    
    public void previous() {
        if (queue.isEmpty()) {
            System.out.println("Queue is empty");
            return;
        }
        if (currentIndex == -1 && !queue.isEmpty()) {
            currentIndex = 0;
        } else {
            currentIndex = (currentIndex - 1 + queue.size()) % queue.size();
        }
        play(queue.get(currentIndex));
    }
    
    public void stop() {
        isPlaying = false;
        System.out.println("⏹️ Stopped");
    }
}

// ==================== MAIN APPLICATION ====================
public class MusicPlaylistSystem {
    private static Scanner scanner = new Scanner(System.in);
    private static ArrayList<Song> library = new ArrayList<>();
    private static User currentUser;
    private static BasicMusicPlayer player = new BasicMusicPlayer();
    
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║    🎵 MUSIC PLAYLIST MANAGEMENT 🎵     ║");
        System.out.println("║       OOP Concepts Demonstration      ║");
        System.out.println("╚════════════════════════════════════════╝");
        
        initializeLibrary();
        setupUser();
        
        boolean running = true;
        while (running) {
            displayMenu();
            int choice = getIntInput("Enter choice: ");
            
            switch (choice) {
                case 1: displayAllSongs(); break;
                case 2: searchSong(); break;
                case 3: manageFavorites(); break;
                case 4: managePlaylists(); break;
                case 5: musicPlayerMenu(); break;
                case 6: addSong(); break;
                case 7: deleteSong(); break;
                case 8: showUserInfo(); break;
                case 0: 
                    System.out.println("\n👋 Thank you for using Music System!");
                    running = false;
                    break;
                default: System.out.println("Invalid choice!");
            }
        }
        scanner.close();
    }
    
    private static void initializeLibrary() {
        library.add(new Song("S01", "Blinding Lights", "The Weeknd", 200));
        library.add(new Song("S02", "Shape of You", "Ed Sheeran", 233));
        library.add(new Song("S03", "Bohemian Rhapsody", "Queen", 354));
        library.add(new Song("S04", "Lose Yourself", "Eminem", 326));
        library.add(new Song("S05", "Someone Like You", "Adele", 285));
        library.add(new Song("S06", "Uptown Funk", "Bruno Mars", 270));
        library.add(new Song("S07", "Rolling Deep", "Adele", 228));
        library.add(new Song("S08", "Bad Guy", "Billie Eilish", 194));
        System.out.println("\n✓ Loaded " + library.size() + " songs into library\n");
    }
    
    private static void setupUser() {
        System.out.print("\nEnter your username: ");
        String name = scanner.nextLine();
        
        System.out.println("\nSelect User Type:");
        System.out.println("1. Free User");
        System.out.println("2. Premium User (Demonstrates Inheritance & Polymorphism)");
        int type = getIntInput("Choice: ");
        
        if (type == 2) {
            System.out.print("Enter plan name (Basic/Premium Plus): ");
            String plan = scanner.nextLine();
            currentUser = new PremiumUser(name, plan);
        } else {
            currentUser = new User(name);
        }
        
        System.out.println("\n✅ Welcome " + currentUser.getUsername() + "!");
        System.out.println("📋 User Type: " + currentUser.getUserType());
        
        // Create default playlist
        currentUser.createPlaylist("My Favorites");
    }
    
    private static void displayMenu() {
        System.out.println("\n" + "═".repeat(50));
        System.out.println("              MAIN MENU");
        System.out.println("═".repeat(50));
        System.out.println("1. 🎵 Display All Songs");
        System.out.println("2. 🔍 Search Song");
        System.out.println("3. ❤️ Manage Favorites");
        System.out.println("4. 📀 Manage Playlists");
        System.out.println("5. 🎮 Music Player");
        System.out.println("6. ➕ Add New Song");
        System.out.println("7. 🗑️ Delete Song");
        System.out.println("8. 👤 User Info");
        System.out.println("0. 🚪 Exit");
        System.out.println("═".repeat(50));
    }
    
    private static void displayAllSongs() {
        System.out.println("\n📀 ALL SONGS IN LIBRARY (" + library.size() + " songs)");
        System.out.println("-".repeat(40));
        for (int i = 0; i < library.size(); i++) {
            Song s = library.get(i);
            String fav = s.isFavorite() ? " ❤️" : "";
            System.out.printf("%d. %s - %s [%s]%s\n", 
                i+1, s.getTitle(), s.getArtist(), s.getFormattedDuration(), fav);
        }
    }
    
    private static void searchSong() {
        System.out.print("\n🔍 Enter song name or artist: ");
        String query = scanner.nextLine().toLowerCase();
        
        System.out.println("\nSearch Results:");
        boolean found = false;
        for (Song s : library) {
            if (s.getTitle().toLowerCase().contains(query) || 
                s.getArtist().toLowerCase().contains(query)) {
                System.out.println("  • " + s);
                found = true;
            }
        }
        if (!found) System.out.println("  No songs found!");
    }
    
    private static void manageFavorites() {
        System.out.println("\n❤️ FAVORITES MENU");
        System.out.println("1. View Favorites");
        System.out.println("2. Add to Favorites");
        System.out.println("3. Remove from Favorites");
        int choice = getIntInput("Choice: ");
        
        switch (choice) {
            case 1:
                ArrayList<Song> favs = currentUser.getFavorites();
                if (favs.isEmpty()) {
                    System.out.println("No favorite songs yet!");
                } else {
                    System.out.println("\nYour Favorite Songs:");
                    for (Song s : favs) {
                        System.out.println("  ❤️ " + s);
                    }
                }
                break;
            case 2:
                displayAllSongs();
                int songNum = getIntInput("Enter song number to add to favorites: ");
                if (songNum >= 1 && songNum <= library.size()) {
                    currentUser.addToFavorites(library.get(songNum - 1));
                }
                break;
            case 3:
                ArrayList<Song> favList = currentUser.getFavorites();
                if (favList.isEmpty()) {
                    System.out.println("No favorites to remove!");
                } else {
                    System.out.println("\nYour Favorite Songs:");
                    for (int i = 0; i < favList.size(); i++) {
                        System.out.println((i+1) + ". " + favList.get(i));
                    }
                    int removeNum = getIntInput("Enter number to remove: ");
                    if (removeNum >= 1 && removeNum <= favList.size()) {
                        Song toRemove = favList.get(removeNum - 1);
                        currentUser.removeFromFavorites(toRemove);
                    }
                }
                break;
        }
    }
    
    private static void managePlaylists() {
        System.out.println("\n📀 PLAYLIST MANAGEMENT");
        System.out.println("1. View My Playlists");
        System.out.println("2. Create New Playlist");
        System.out.println("3. Add Song to Playlist");
        System.out.println("4. Remove Song from Playlist");
        System.out.println("5. View Playlist Songs");
        
        if (currentUser instanceof PremiumUser) {
            System.out.println("6. Create Smart Playlist (Premium)");
            System.out.println("7. Download Song (Premium)");
        }
        
        int choice = getIntInput("Choice: ");
        
        switch (choice) {
            case 1:
                System.out.println("\nYour Playlists:");
                currentUser.showPlaylists();
                break;
            case 2:
                if (currentUser.canCreatePlaylist()) {
                    System.out.print("Enter playlist name: ");
                    String name = scanner.nextLine();
                    currentUser.createPlaylist(name);
                } else {
                    System.out.println("Cannot create more playlists! Free users limited to 5.");
                }
                break;
            case 3:
                addToPlaylist();
                break;
            case 4:
                removeFromPlaylist();
                break;
            case 5:
                viewPlaylistSongs();
                break;
            case 6:
                if (currentUser instanceof PremiumUser) {
                    System.out.print("Enter playlist name: ");
                    String smartName = scanner.nextLine();
                    System.out.print("Enter genre: ");
                    String genre = scanner.nextLine();
                    ((PremiumUser) currentUser).createSmartPlaylist(smartName, genre);
                }
                break;
            case 7:
                if (currentUser instanceof PremiumUser) {
                    displayAllSongs();
                    int songNum = getIntInput("Enter song number to download: ");
                    if (songNum >= 1 && songNum <= library.size()) {
                        ((PremiumUser) currentUser).downloadSong(library.get(songNum - 1));
                    }
                }
                break;
        }
    }
    
    private static void addToPlaylist() {
        if (currentUser.playlists.isEmpty()) {
            System.out.println("No playlists! Create one first.");
            return;
        }
        
        System.out.println("\nSelect Playlist:");
        for (int i = 0; i < currentUser.playlists.size(); i++) {
            System.out.println((i+1) + ". " + currentUser.playlists.get(i).getName());
        }
        int plNum = getIntInput("Choice: ") - 1;
        
        if (plNum >= 0 && plNum < currentUser.playlists.size()) {
            displayAllSongs();
            int songNum = getIntInput("Enter song number to add: ") - 1;
            if (songNum >= 0 && songNum < library.size()) {
                currentUser.playlists.get(plNum).addSong(library.get(songNum));
                System.out.println("✓ Song added to playlist!");
            }
        }
    }
    
    private static void removeFromPlaylist() {
        if (currentUser.playlists.isEmpty()) {
            System.out.println("No playlists!");
            return;
        }
        
        System.out.println("\nSelect Playlist:");
        for (int i = 0; i < currentUser.playlists.size(); i++) {
            System.out.println((i+1) + ". " + currentUser.playlists.get(i).getName());
        }
        int plNum = getIntInput("Choice: ") - 1;
        
        if (plNum >= 0 && plNum < currentUser.playlists.size()) {
            Playlist p = currentUser.playlists.get(plNum);
            if (p.getSongCount() == 0) {
                System.out.println("Playlist is empty!");
                return;
            }
            System.out.println("\nSongs in playlist:");
            p.displaySongs();
            int songNum = getIntInput("Enter song number to remove: ") - 1;
            ArrayList<Song> songs = p.getSongs();
            if (songNum >= 0 && songNum < songs.size()) {
                p.removeSong(songs.get(songNum));
                System.out.println("✓ Song removed from playlist!");
            }
        }
    }
    
    private static void viewPlaylistSongs() {
        if (currentUser.playlists.isEmpty()) {
            System.out.println("No playlists!");
            return;
        }
        
        System.out.println("\nSelect Playlist:");
        for (int i = 0; i < currentUser.playlists.size(); i++) {
            System.out.println((i+1) + ". " + currentUser.playlists.get(i).getName());
        }
        int plNum = getIntInput("Choice: ") - 1;
        
        if (plNum >= 0 && plNum < currentUser.playlists.size()) {
            Playlist p = currentUser.playlists.get(plNum);
            System.out.println("\n📀 " + p.getName() + " (" + p.getSongCount() + " songs)");
            System.out.println("-".repeat(40));
            p.displaySongs();
        }
    }
    
    private static void musicPlayerMenu() {
        System.out.println("\n🎮 MUSIC PLAYER");
        System.out.println("-".repeat(40));
        
        // Set player queue to all songs
        player.setQueue(library);
        
        boolean inPlayer = true;
        while (inPlayer) {
            player.showStatus();
            System.out.println("\nCommands:");
            System.out.println("  play <#>     - Play song by number");
            System.out.println("  pause        - Pause playback");
            System.out.println("  resume       - Resume playback");
            System.out.println("  next         - Next song");
            System.out.println("  prev         - Previous song");
            System.out.println("  stop         - Stop playback");
            System.out.println("  queue        - Show queue");
            System.out.println("  back         - Return to main menu");
            System.out.print("\n🎵 > ");
            String command = scanner.nextLine().toLowerCase();
            
            if (command.equals("back")) {
                inPlayer = false;
                continue;
            }
            
            String[] parts = command.split(" ");
            switch (parts[0]) {
                case "play":
                    if (parts.length > 1) {
                        try {
                            int index = Integer.parseInt(parts[1]) - 1;
                            if (index >= 0 && index < library.size()) {
                                player.play(library.get(index));
                            } else {
                                System.out.println("Invalid song number! Use 1-" + library.size());
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Usage: play <song_number>");
                        }
                    } else {
                        System.out.println("Usage: play <song_number>");
                    }
                    break;
                case "pause": player.pause(); break;
                case "resume": player.resume(); break;
                case "next": player.next(); break;
                case "prev": player.previous(); break;
                case "stop": player.stop(); break;
                case "queue":
                    System.out.println("\nCurrent Queue:");
                    for (int i = 0; i < player.queue.size(); i++) {
                        String current = (player.currentSong != null && 
                                         player.queue.get(i).equals(player.currentSong)) ? " ▶️" : "";
                        System.out.println("  " + (i+1) + ". " + player.queue.get(i) + current);
                    }
                    break;
                default: System.out.println("Unknown command! Available: play, pause, resume, next, prev, stop, queue, back");
            }
        }
    }
    
    private static void addSong() {
        System.out.println("\n➕ ADD NEW SONG");
        System.out.print("Song ID: ");
        String id = scanner.nextLine();
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Artist: ");
        String artist = scanner.nextLine();
        System.out.print("Duration (seconds): ");
        int duration = getIntInput("");
        
        Song newSong = new Song(id, title, artist, duration);
        library.add(newSong);
        System.out.println("✅ Song added successfully!");
    }
    
    private static void deleteSong() {
        displayAllSongs();
        System.out.print("\nEnter song number to delete: ");
        int num = getIntInput("") - 1;
        
        if (num >= 0 && num < library.size()) {
            Song removed = library.remove(num);
            System.out.println("✅ Deleted: " + removed.getTitle());
        } else {
            System.out.println("Invalid number!");
        }
    }
    
    private static void showUserInfo() {
        System.out.println("\n👤 USER INFORMATION");
        System.out.println("═".repeat(40));
        System.out.println("Username: " + currentUser.getUsername());
        System.out.println("User Type: " + currentUser.getUserType());
        System.out.println("Playlists: " + currentUser.playlists.size() + " / " + 
                          (currentUser.getMaxPlaylists() == Integer.MAX_VALUE ? "∞" : currentUser.getMaxPlaylists()));
        System.out.println("Favorites: " + currentUser.getFavorites().size());
        
        if (currentUser instanceof PremiumUser) {
            System.out.println("\n✨ Premium Benefits:");
            System.out.println("  • Unlimited playlists");
            System.out.println("  • Smart playlists");
            System.out.println("  • High quality audio");
            System.out.println("  • Offline downloading");
            System.out.println("  • No advertisements");
        }
        
        System.out.println("\n📚 OOP Concepts Demonstrated:");
        System.out.println("  1. Encapsulation - Private fields with public getters/setters in Song class");
        System.out.println("  2. Inheritance - PremiumUser extends User class");
        System.out.println("  3. Abstraction - Abstract MusicPlayer class with abstract methods");
        System.out.println("  4. Polymorphism - Overridden getUserType() and getMaxPlaylists() methods");
        System.out.println("  5. Composition - Playlist contains ArrayList of Song objects");
        System.out.println("  6. Method Overloading - Multiple constructors in Song class");
        System.out.println("  7. Collections - ArrayList used for library, playlists, favorites, and queue");
    }
    
    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a number: ");
            scanner.next();
        }
        int num = scanner.nextInt();
        scanner.nextLine();
        return num;
    }
}