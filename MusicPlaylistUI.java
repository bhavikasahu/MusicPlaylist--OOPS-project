import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class MusicPlaylistUI extends JFrame {
    private static final Color BACKGROUND = new Color(232, 241, 247);
    private static final Color SURFACE = Color.WHITE;
    private static final Color INK = new Color(32, 37, 46);
    private static final Color MUTED = new Color(101, 111, 126);
    private static final Color ACCENT = new Color(32, 121, 122);
    private static final Color ACCENT_DARK = new Color(18, 86, 88);
    private static final Color SKY = new Color(55, 111, 208);
    private static final Color SKY_DARK = new Color(34, 77, 155);
    private static final Color GOLD = new Color(231, 164, 48);
    private static final Color GOLD_DARK = new Color(171, 111, 20);
    private static final Color DANGER = new Color(186, 62, 62);
    private static final Color DANGER_DARK = new Color(132, 38, 38);
    private static final Color ROW_SELECTION = new Color(219, 241, 239);
    private static final Color SOFT_GREEN = new Color(218, 247, 228);
    private static final Color SOFT_PINK = new Color(255, 224, 235);
    private static final Color SOFT_BLUE = new Color(220, 233, 255);

    private final CardLayout rootLayout = new CardLayout();
    private final JPanel root = new JPanel(rootLayout);
    private final ArrayList<Song> library = new ArrayList<>();
    private final BasicMusicPlayer player = new BasicMusicPlayer();
    private final Random random = new Random();

    private User currentUser;
    private Song currentSong;
    private boolean playing;

    private final DefaultTableModel songTableModel = new DefaultTableModel(
            new Object[] {"ID", "Title", "Artist", "Duration", "Favorite"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable songTable = new JTable(songTableModel);
    private final JTextField searchField = new JTextField();
    private final DefaultListModel<Playlist> playlistListModel = new DefaultListModel<>();
    private final JList<Playlist> playlistList = new JList<>(playlistListModel);
    private final DefaultTableModel playlistSongModel = new DefaultTableModel(
            new Object[] {"Title", "Artist", "Duration"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable playlistSongTable = new JTable(playlistSongModel);
    private final JLabel userLabel = new JLabel();
    private final JLabel statsLabel = new JLabel();
    private final JLabel nowPlayingLabel = new JLabel("No song selected");
    private final JLabel playerStateLabel = new JLabel("Stopped");
    private final JLabel activityLabel = new JLabel("Ready");
    private final JLabel songDetailLabel = new JLabel("Select a song to see details.");
    private final JLabel moodLabel = new JLabel("Mood: Fresh");
    private final JSlider volumeSlider = new JSlider(0, 100, 72);
    private final EqualizerPanel equalizerPanel = new EqualizerPanel();

    public MusicPlaylistUI() {
        super("Music Playlist Management System");
        initializeLibrary();
        configureLookAndFeel();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 640));
        setLocationByPlatform(true);
        root.add(createLoginPanel(), "login");
        root.add(createMainPanel(), "main");
        setContentPane(root);
        rootLayout.show(root, "login");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MusicPlaylistUI().setVisible(true));
    }

    private void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // The default Swing look and feel is a fine fallback.
        }
    }

    private JPanel createLoginPanel() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(BACKGROUND);

        JPanel form = panel();
        form.setLayout(new GridBagLayout());
        form.setBorder(new EmptyBorder(28, 32, 28, 32));

        JLabel title = new JLabel("Music Playlist System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(ACCENT_DARK);

        JLabel subtitle = new JLabel("Create a user profile to manage songs, playlists, favorites, and playback.");
        subtitle.setForeground(MUTED);

        JTextField usernameField = new JTextField(22);
        JComboBox<String> typeBox = new JComboBox<>(new String[] {"Free User", "Premium User"});
        JTextField planField = new JTextField("Student", 22);
        JButton startButton = primaryButton("Start");

        typeBox.addActionListener(event -> planField.setEnabled(typeBox.getSelectedIndex() == 1));
        planField.setEnabled(false);

        startButton.addActionListener(event -> {
            String username = usernameField.getText().trim();
            if (username.isEmpty()) {
                showMessage("Please enter a username.");
                return;
            }

            if (typeBox.getSelectedIndex() == 1) {
                currentUser = new PremiumUser(username, planField.getText().trim().isEmpty()
                        ? "Premium" : planField.getText().trim());
            } else {
                currentUser = new User(username);
            }
            currentUser.createPlaylist("My Favorites");
            player.setQueue(library);
            refreshAll();
            setActivity("Welcome, " + currentUser.getUsername() + "!");
            rootLayout.show(root, "main");
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(title, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 24, 0);
        form.add(subtitle, gbc);

        addFormRow(form, gbc, "Username", usernameField);
        addFormRow(form, gbc, "Account Type", typeBox);
        addFormRow(form, gbc, "Plan Name", planField);

        gbc.gridy++;
        gbc.gridx = 1;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(16, 0, 0, 0);
        form.add(startButton, gbc);

        page.add(form);
        return page;
    }

    private JPanel createMainPanel() {
        JPanel page = new JPanel(new BorderLayout(16, 16));
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(16, 16, 16, 16));

        page.add(createHeader(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createLibraryPanel(), createPlaylistPanel());
        split.setResizeWeight(0.66);
        split.setBorder(null);
        split.setDividerSize(8);
        page.add(split, BorderLayout.CENTER);
        page.add(createPlayerPanel(), BorderLayout.SOUTH);
        return page;
    }

    private JPanel createHeader() {
        JPanel header = panel();
        header.setLayout(new BorderLayout(16, 8));
        header.setBorder(new EmptyBorder(16, 18, 16, 18));
        header.setBackground(new Color(223, 242, 241));

        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Simple Music Player");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(ACCENT_DARK);
        userLabel.setForeground(MUTED);
        statsLabel.setForeground(MUTED);
        copy.add(title);
        copy.add(userLabel);
        copy.add(statsLabel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton infoButton = secondaryButton("Project Info");
        JButton resetButton = secondaryButton("Switch User");
        infoButton.addActionListener(event -> showInfoDialog());
        resetButton.addActionListener(event -> rootLayout.show(root, "login"));
        actions.add(infoButton);
        actions.add(resetButton);

        header.add(copy, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel createLibraryPanel() {
        JPanel libraryPanel = panel();
        libraryPanel.setLayout(new BorderLayout(12, 12));
        libraryPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        libraryPanel.setBackground(new Color(255, 252, 244));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);
        JPanel headingPanel = new JPanel();
        headingPanel.setOpaque(false);
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        JLabel heading = sectionTitle("1. Choose a song");
        JLabel hint = mutedText("Select a song, then use the buttons below.");
        headingPanel.add(heading);
        headingPanel.add(hint);
        searchField.putClientProperty("JTextField.placeholderText", "Search title or artist");
        JButton searchButton = secondaryButton("Search");
        JButton clearButton = secondaryButton("Clear");
        searchButton.addActionListener(event -> refreshSongTable(searchField.getText()));
        clearButton.addActionListener(event -> {
            searchField.setText("");
            refreshSongTable("");
        });
        searchField.addActionListener(event -> refreshSongTable(searchField.getText()));

        JPanel searchActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchActions.setOpaque(false);
        searchActions.add(searchButton);
        searchActions.add(clearButton);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchActions, BorderLayout.EAST);
        top.add(headingPanel, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);

        configureTable(songTable);
        songTable.getColumnModel().getColumn(0).setMinWidth(0);
        songTable.getColumnModel().getColumn(0).setMaxWidth(0);
        songTable.getColumnModel().getColumn(0).setPreferredWidth(0);
        songTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(event)) {
                    playSelectedSong();
                }
            }
        });
        songTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                Song song = getSelectedLibrarySong(false);
                if (song != null) {
                    songDetailLabel.setText(song.getTitle() + " by " + song.getArtist()
                            + " | " + song.getFormattedDuration()
                            + (song.isFavorite() ? " | Favorite" : ""));
                }
            }
        });
        JScrollPane tableScroll = new JScrollPane(songTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(225, 229, 235)));
        tableScroll.getViewport().setBackground(Color.WHITE);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setOpaque(false);
        songDetailLabel.setForeground(ACCENT_DARK);
        songDetailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton playButton = primaryButton("Play Selected");
        JButton favoriteButton = secondaryButton("Favorite");
        JButton addToPlaylistButton = secondaryButton("Add to Playlist");

        playButton.addActionListener(event -> playSelectedSong());
        favoriteButton.addActionListener(event -> toggleFavorite());
        addToPlaylistButton.addActionListener(event -> addSelectedSongToPlaylist());

        actions.add(playButton);
        actions.add(favoriteButton);
        actions.add(addToPlaylistButton);

        bottom.add(songDetailLabel, BorderLayout.NORTH);
        bottom.add(actions, BorderLayout.CENTER);

        libraryPanel.add(top, BorderLayout.NORTH);
        libraryPanel.add(tableScroll, BorderLayout.CENTER);
        libraryPanel.add(bottom, BorderLayout.SOUTH);
        return libraryPanel;
    }

    private JPanel createPlaylistPanel() {
        JPanel playlistPanel = panel();
        playlistPanel.setLayout(new BorderLayout(12, 12));
        playlistPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        playlistPanel.setBackground(new Color(246, 249, 255));

        playlistList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        playlistList.setCellRenderer(new PlaylistRenderer());
        playlistList.setBackground(Color.WHITE);
        playlistList.setForeground(INK);
        playlistList.setSelectionBackground(new Color(227, 239, 255));
        playlistList.setSelectionForeground(INK);
        playlistList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                refreshPlaylistSongs();
            }
        });

        configureTable(playlistSongTable);
        playlistSongTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(event)) {
                    removeSelectedSongFromPlaylist();
                }
            }
        });

        JPanel listPanel = new JPanel(new BorderLayout(8, 8));
        listPanel.setOpaque(false);
        JPanel playlistHeading = new JPanel();
        playlistHeading.setOpaque(false);
        playlistHeading.setLayout(new BoxLayout(playlistHeading, BoxLayout.Y_AXIS));
        playlistHeading.add(sectionTitle("2. Your playlists"));
        playlistHeading.add(mutedText("Choose where songs should go."));
        listPanel.add(playlistHeading, BorderLayout.NORTH);
        JScrollPane playlistScroll = new JScrollPane(playlistList);
        playlistScroll.setBorder(BorderFactory.createLineBorder(new Color(225, 229, 235)));
        playlistScroll.getViewport().setBackground(Color.WHITE);
        listPanel.add(playlistScroll, BorderLayout.CENTER);

        JPanel playlistActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        playlistActions.setOpaque(false);
        JButton createButton = primaryButton("New Playlist");
        JButton deleteButton = dangerButton("Delete");
        createButton.addActionListener(event -> createPlaylistDialog(false));
        deleteButton.addActionListener(event -> deleteSelectedPlaylist());
        playlistActions.add(createButton);
        playlistActions.add(deleteButton);
        listPanel.add(playlistActions, BorderLayout.SOUTH);

        JPanel songsPanel = new JPanel(new BorderLayout(8, 8));
        songsPanel.setOpaque(false);
        JPanel playlistSongsHeading = new JPanel();
        playlistSongsHeading.setOpaque(false);
        playlistSongsHeading.setLayout(new BoxLayout(playlistSongsHeading, BoxLayout.Y_AXIS));
        playlistSongsHeading.add(sectionTitle("3. Songs inside playlist"));
        playlistSongsHeading.add(mutedText("Double-click a song here to remove it."));
        songsPanel.add(playlistSongsHeading, BorderLayout.NORTH);
        JScrollPane playlistSongScroll = new JScrollPane(playlistSongTable);
        playlistSongScroll.setBorder(BorderFactory.createLineBorder(new Color(225, 229, 235)));
        playlistSongScroll.getViewport().setBackground(Color.WHITE);
        songsPanel.add(playlistSongScroll, BorderLayout.CENTER);
        JButton removeButton = dangerButton("Remove From Playlist");
        removeButton.addActionListener(event -> removeSelectedSongFromPlaylist());
        JPanel removeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        removeRow.setOpaque(false);
        removeRow.add(removeButton);
        songsPanel.add(removeRow, BorderLayout.SOUTH);

        JSplitPane vertical = new JSplitPane(JSplitPane.VERTICAL_SPLIT, listPanel, songsPanel);
        vertical.setResizeWeight(0.42);
        vertical.setBorder(null);
        vertical.setDividerSize(8);

        JPanel toolsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolsPanel.setOpaque(false);
        JButton addSongButton = secondaryButton("Add Song");
        JButton deleteSongButton = dangerButton("Delete Song");
        addSongButton.addActionListener(event -> addSongDialog());
        deleteSongButton.addActionListener(event -> deleteSelectedSong());
        JLabel toolsLabel = new JLabel("Library tools:");
        toolsLabel.setForeground(INK);
        toolsPanel.add(toolsLabel);
        toolsPanel.add(addSongButton);
        toolsPanel.add(deleteSongButton);

        playlistPanel.add(vertical, BorderLayout.CENTER);
        playlistPanel.add(toolsPanel, BorderLayout.SOUTH);
        return playlistPanel;
    }

    private JPanel createPlayerPanel() {
        JPanel playerPanel = panel();
        playerPanel.setLayout(new BorderLayout(16, 0));
        playerPanel.setBorder(new EmptyBorder(14, 16, 14, 16));
        playerPanel.setBackground(new Color(235, 248, 244));

        JPanel nowPlaying = new JPanel();
        nowPlaying.setOpaque(false);
        nowPlaying.setLayout(new BoxLayout(nowPlaying, BoxLayout.Y_AXIS));
        JLabel label = new JLabel("4. Now playing");
        label.setForeground(MUTED);
        nowPlayingLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nowPlayingLabel.setForeground(INK);
        playerStateLabel.setForeground(MUTED);
        activityLabel.setForeground(SKY);
        nowPlaying.add(label);
        nowPlaying.add(nowPlayingLabel);
        nowPlaying.add(playerStateLabel);
        nowPlaying.add(activityLabel);
        equalizerPanel.setPreferredSize(new Dimension(120, 38));
        nowPlaying.add(equalizerPanel);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        controls.setOpaque(false);
        JButton previousButton = secondaryButton("Back");
        JButton pauseButton = secondaryButton("Pause");
        JButton resumeButton = primaryButton("Play / Resume");
        JButton nextButton = secondaryButton("Next");
        JButton stopButton = dangerButton("Stop");
        previousButton.addActionListener(event -> previousSong());
        pauseButton.addActionListener(event -> pauseSong());
        resumeButton.addActionListener(event -> resumeSong());
        nextButton.addActionListener(event -> nextSong());
        stopButton.addActionListener(event -> stopSong());
        controls.add(previousButton);
        controls.add(pauseButton);
        controls.add(resumeButton);
        controls.add(nextButton);
        controls.add(stopButton);

        playerPanel.add(nowPlaying, BorderLayout.WEST);
        playerPanel.add(controls, BorderLayout.EAST);
        return playerPanel;
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, String labelText, Component field) {
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.insets = new Insets(8, 0, 8, 16);
        JLabel label = new JLabel(labelText);
        label.setForeground(INK);
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(8, 0, 8, 0);
        form.add(field, gbc);
    }

    private void initializeLibrary() {
        library.add(new Song("S01", "Blinding Lights", "The Weeknd", 200));
        library.add(new Song("S02", "Shape of You", "Ed Sheeran", 233));
        library.add(new Song("S03", "Bohemian Rhapsody", "Queen", 354));
        library.add(new Song("S04", "Lose Yourself", "Eminem", 326));
        library.add(new Song("S05", "Someone Like You", "Adele", 285));
        library.add(new Song("S06", "Uptown Funk", "Bruno Mars", 270));
        library.add(new Song("S07", "Bad Guy", "Billie Eilish", 194));
        library.add(new Song("S08", "Humble", "Kendrick Lamar", 177));
    }

    private void refreshAll() {
        refreshSongTable(searchField.getText());
        refreshPlaylistList();
        refreshPlaylistSongs();
        refreshHeader();
        refreshPlayer();
    }

    private void refreshHeader() {
        userLabel.setText(currentUser.getUsername() + " - " + currentUser.getUserType());
        statsLabel.setText(library.size() + " songs | "
                + currentUser.playlists.size() + " playlists | "
                + currentUser.getFavoriteSongs().size() + " favorites");
    }

    private void refreshSongTable(String query) {
        songTableModel.setRowCount(0);
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        for (Song song : library) {
            if (normalizedQuery.isEmpty()
                    || song.getTitle().toLowerCase().contains(normalizedQuery)
                    || song.getArtist().toLowerCase().contains(normalizedQuery)) {
                songTableModel.addRow(new Object[] {
                        song.getId(),
                        song.getTitle(),
                        song.getArtist(),
                        song.getFormattedDuration(),
                        song.isFavorite() ? "Yes" : "No"
                });
            }
        }
    }

    private void refreshPlaylistList() {
        Playlist selected = playlistList.getSelectedValue();
        playlistListModel.clear();
        for (Playlist playlist : currentUser.playlists) {
            playlistListModel.addElement(playlist);
        }
        if (selected != null) {
            playlistList.setSelectedValue(selected, true);
        }
        if (playlistList.getSelectedIndex() == -1 && !playlistListModel.isEmpty()) {
            playlistList.setSelectedIndex(0);
        }
    }

    private void refreshPlaylistSongs() {
        playlistSongModel.setRowCount(0);
        Playlist playlist = playlistList.getSelectedValue();
        if (playlist == null) {
            return;
        }
        for (Song song : playlist.getSongs()) {
            playlistSongModel.addRow(new Object[] {
                    song.getTitle(),
                    song.getArtist(),
                    song.getFormattedDuration()
            });
        }
    }

    private void refreshPlayer() {
        if (currentSong == null) {
            nowPlayingLabel.setText("No song selected");
            playerStateLabel.setText("Stopped");
        } else {
            nowPlayingLabel.setText(currentSong.getTitle() + " - " + currentSong.getArtist());
            playerStateLabel.setText(playing ? "Playing" : "Paused");
        }
        equalizerPanel.setActive(playing);
    }

    private Song getSelectedLibrarySong() {
        return getSelectedLibrarySong(true);
    }

    private Song getSelectedLibrarySong(boolean showWarning) {
        int row = songTable.getSelectedRow();
        if (row == -1) {
            if (showWarning) {
                showMessage("Select a song first.");
            }
            return null;
        }
        String id = songTable.getValueAt(row, 0).toString();
        for (Song song : library) {
            if (song.getId().equals(id)) {
                return song;
            }
        }
        return null;
    }

    private void playRandomSong() {
        if (library.isEmpty()) {
            showMessage("Add songs before using Surprise Me.");
            return;
        }
        Song song = library.get(random.nextInt(library.size()));
        player.play(song);
        currentSong = song;
        playing = true;
        refreshPlayer();
        setActivity("Surprise pick: " + song.getTitle());
    }

    private void setMood(String mood, String searchTerm) {
        moodLabel.setText("Mood: " + mood);
        searchField.setText(searchTerm);
        refreshSongTable(searchTerm);
        setActivity("Mood changed to " + mood);
    }

    private void playSelectedSong() {
        Song song = getSelectedLibrarySong();
        if (song == null) {
            return;
        }
        player.play(song);
        currentSong = song;
        playing = true;
        refreshPlayer();
        setActivity("Playing: " + song.getTitle());
    }

    private void toggleFavorite() {
        Song song = getSelectedLibrarySong();
        if (song == null) {
            return;
        }
        if (song.isFavorite()) {
            currentUser.removeFromFavorites(song);
            setActivity("Removed from favorites: " + song.getTitle());
        } else {
            currentUser.addToFavorites(song);
            setActivity("Added to favorites: " + song.getTitle());
        }
        refreshAll();
    }

    private void addSelectedSongToPlaylist() {
        Song song = getSelectedLibrarySong();
        Playlist playlist = playlistList.getSelectedValue();
        if (song == null) {
            return;
        }
        if (playlist == null) {
            showMessage("Create or select a playlist first.");
            return;
        }
        playlist.addSong(song);
        refreshAll();
        setActivity("Added to " + playlist.getName() + ": " + song.getTitle());
    }

    private void addSongDialog() {
        JTextField idField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField artistField = new JTextField();
        JTextField durationField = new JTextField();
        JPanel form = dialogForm(new String[] {"ID", "Title", "Artist", "Duration (seconds)"},
                new JTextField[] {idField, titleField, artistField, durationField});

        int result = JOptionPane.showConfirmDialog(this, form, "Add New Song",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String id = idField.getText().trim();
            String title = titleField.getText().trim();
            String artist = artistField.getText().trim();
            int duration = Integer.parseInt(durationField.getText().trim());
            if (id.isEmpty() || title.isEmpty() || artist.isEmpty() || duration <= 0) {
                showMessage("Enter valid song details.");
                return;
            }
            library.add(new Song(id, title, artist, duration));
            player.setQueue(library);
            refreshAll();
            setActivity("Song added: " + title);
        } catch (NumberFormatException ex) {
            showMessage("Duration must be a number.");
        }
    }

    private void deleteSelectedSong() {
        Song song = getSelectedLibrarySong();
        if (song == null) {
            return;
        }
        int result = JOptionPane.showConfirmDialog(this,
                "Delete \"" + song.getTitle() + "\" from the library?",
                "Delete Song", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            library.remove(song);
            currentUser.removeFromFavorites(song);
            for (Playlist playlist : currentUser.playlists) {
                playlist.removeSong(song);
            }
            if (song == currentSong) {
                stopSong();
            }
            player.setQueue(library);
            refreshAll();
            setActivity("Deleted song: " + song.getTitle());
        }
    }

    private void createPlaylistDialog(boolean smart) {
        if (smart && !(currentUser instanceof PremiumUser)) {
            showMessage("Smart playlists are available for premium users.");
            return;
        }

        JTextField nameField = new JTextField();
        JTextField genreField = new JTextField();
        JPanel form = smart
                ? dialogForm(new String[] {"Playlist Name", "Genre"}, new JTextField[] {nameField, genreField})
                : dialogForm(new String[] {"Playlist Name"}, new JTextField[] {nameField});

        int result = JOptionPane.showConfirmDialog(this, form,
                smart ? "Create Smart Playlist" : "Create Playlist",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showMessage("Enter a playlist name.");
            return;
        }

        if (smart) {
            String genre = genreField.getText().trim().isEmpty() ? "Custom" : genreField.getText().trim();
            ((PremiumUser) currentUser).createSmartPlaylist(name, genre);
        } else {
            currentUser.createPlaylist(name);
        }
        refreshAll();
        setActivity("Playlist created: " + name);
    }

    private void deleteSelectedPlaylist() {
        Playlist playlist = playlistList.getSelectedValue();
        if (playlist == null) {
            showMessage("Select a playlist first.");
            return;
        }
        int result = JOptionPane.showConfirmDialog(this,
                "Delete playlist \"" + playlist.getName() + "\"?",
                "Delete Playlist", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            currentUser.deletePlaylist(playlist.getName());
            refreshAll();
            setActivity("Deleted playlist: " + playlist.getName());
        }
    }

    private void removeSelectedSongFromPlaylist() {
        Playlist playlist = playlistList.getSelectedValue();
        int row = playlistSongTable.getSelectedRow();
        if (playlist == null || row == -1) {
            showMessage("Select a playlist song first.");
            return;
        }
        Song song = playlist.getSongs().get(row);
        playlist.removeSong(song);
        refreshAll();
        setActivity("Removed from " + playlist.getName() + ": " + song.getTitle());
    }

    private void previousSong() {
        player.previous();
        moveCurrentSong(-1);
    }

    private void nextSong() {
        player.next();
        moveCurrentSong(1);
    }

    private void pauseSong() {
        player.pause();
        if (currentSong != null) {
            playing = false;
        }
        refreshPlayer();
        setActivity("Paused");
    }

    private void resumeSong() {
        if (currentSong == null && !library.isEmpty()) {
            currentSong = library.get(0);
            player.play(currentSong);
        } else {
            player.resume();
        }
        playing = currentSong != null;
        refreshPlayer();
        setActivity(playing ? "Resumed playback" : "Nothing to play");
    }

    private void stopSong() {
        player.stop();
        playing = false;
        refreshPlayer();
        setActivity("Stopped");
    }

    private void moveCurrentSong(int direction) {
        if (library.isEmpty()) {
            currentSong = null;
            playing = false;
            refreshPlayer();
            return;
        }
        int index = currentSong == null ? 0 : library.indexOf(currentSong);
        if (index < 0) {
            index = 0;
        } else {
            index = (index + direction + library.size()) % library.size();
        }
        currentSong = library.get(index);
        playing = true;
        refreshPlayer();
        setActivity("Playing: " + currentSong.getTitle());
    }

    private void setActivity(String message) {
        activityLabel.setText(message);
        Timer timer = new Timer(2600, event -> activityLabel.setText("Ready"));
        timer.setRepeats(false);
        timer.start();
    }

    private void showInfoDialog() {
        String message = "OOP concepts demonstrated:\n"
                + "1. Encapsulation - private fields with getters and setters in Song\n"
                + "2. Inheritance - PremiumUser extends User\n"
                + "3. Abstraction - abstract MusicPlayer class\n"
                + "4. Polymorphism - overridden user account behavior\n"
                + "5. Composition - Playlist contains Song objects\n"
                + "6. Method Overloading - multiple Song constructors\n"
                + "7. Collections - ArrayList for songs, playlists, favorites, and queue";
        JOptionPane.showMessageDialog(this, message, "Project Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel dialogForm(String[] labels, JTextField[] fields) {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0;
            form.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1;
            gbc.weightx = 1;
            fields[i].setColumns(18);
            form.add(fields[i], gbc);
        }
        return form;
    }

    private JPanel panel() {
        JPanel panel = new RoundedPanel();
        panel.setBackground(SURFACE);
        panel.setBorder(new EmptyBorder(1, 1, 1, 1));
        return panel;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(INK);
        return label;
    }

    private JLabel mutedText(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(MUTED);
        return label;
    }

    private JButton primaryButton(String text) {
        return styledButton(text, ACCENT, ACCENT_DARK, Color.WHITE);
    }

    private JButton secondaryButton(String text) {
        return styledButton(text, new Color(233, 238, 242), new Color(194, 204, 214), INK);
    }

    private JButton darkSideButton(String text) {
        JButton button = styledButton(text, new Color(18, 18, 18), new Color(46, 46, 46), Color.WHITE);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(150, 38));
        return button;
    }

    private JButton skyButton(String text) {
        return styledButton(text, SKY, SKY_DARK, Color.WHITE);
    }

    private JButton goldButton(String text) {
        return styledButton(text, GOLD, GOLD_DARK, Color.WHITE);
    }

    private JButton pastelButton(String text) {
        Color normal = SOFT_PINK;
        if ("Chill".equals(text)) {
            normal = SOFT_BLUE;
        } else if ("Focus".equals(text)) {
            normal = SOFT_GREEN;
        }
        return styledButton(text, normal, new Color(74, 74, 74), new Color(36, 36, 36));
    }

    private JButton dangerButton(String text) {
        return styledButton(text, new Color(249, 231, 231), DANGER_DARK, DANGER);
    }

    private JButton styledButton(String text, Color normal, Color hover, Color foreground) {
        return new HoverButton(text, normal, hover, foreground);
    }

    private void configureTable(JTable table) {
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(new Color(232, 239, 246));
        table.getTableHeader().setForeground(INK);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setBackground(Color.WHITE);
        table.setForeground(INK);
        table.setSelectionBackground(ROW_SELECTION);
        table.setSelectionForeground(INK);
        table.setDefaultRenderer(Object.class, new CuteTableRenderer());
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private static class RoundedPanel extends JPanel {
        RoundedPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(new Color(200, 211, 222));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class CuteTableRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                component.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 246, 255));
                component.setForeground(INK);
            }
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return component;
        }
    }

    private static class EqualizerPanel extends JPanel {
        private final int[] bars = {8, 18, 12, 24, 15};
        private final Random random = new Random();
        private final Timer timer;
        private boolean active;

        EqualizerPanel() {
            setOpaque(false);
            timer = new Timer(180, event -> {
                for (int i = 0; i < bars.length; i++) {
                    bars[i] = 6 + random.nextInt(28);
                }
                repaint();
            });
        }

        void setActive(boolean active) {
            this.active = active;
            if (active && !timer.isRunning()) {
                timer.start();
            } else if (!active && timer.isRunning()) {
                timer.stop();
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int x = 8;
            int base = getHeight() - 6;
            Color[] colors = {ACCENT, SKY, GOLD, new Color(218, 91, 128), ACCENT_DARK};
            for (int i = 0; i < bars.length; i++) {
                int height = active ? bars[i] : 8;
                g2.setColor(colors[i]);
                g2.fillRoundRect(x, base - height, 10, height, 8, 8);
                x += 16;
            }
            g2.dispose();
        }
    }

    private static class PlaylistRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Playlist) {
                Playlist playlist = (Playlist) value;
                setText(playlist.getName() + "    " + playlist.getSongCount() + " songs");
                setBorder(new EmptyBorder(8, 10, 8, 10));
                setHorizontalAlignment(SwingConstants.LEFT);
                if (!isSelected) {
                    setBackground(Color.WHITE);
                    setForeground(INK);
                }
            }
            return this;
        }
    }

    private static class HoverButton extends JButton {
        private final Color normal;
        private final Color hover;
        private final Color normalText;
        private boolean hovered;

        HoverButton(String text, Color normal, Color hover, Color normalText) {
            super(text);
            this.normal = normal;
            this.hover = hover;
            this.normalText = normalText;
            setForeground(normalText);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setFocusPainted(false);
            setBorder(new EmptyBorder(8, 14, 8, 14));
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    hovered = true;
                    setForeground(Color.WHITE);
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    hovered = false;
                    setForeground(normalText);
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? hover : normal);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }
}
