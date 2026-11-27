import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.List;

/**
 * BAIT BATTLE - a Snake game with 1 PLAYER (high score) and 2 PLAYER LAN modes.
 * Player 1 hosts the game; Player 2 joins using the host computer's IPv4 address.
 */
public class LANSnakeArena {
    static final String GAME_NAME = "Bait Battle";
    static final int PORT = 5055;
    static final int COLS = 30, ROWS = 20, CELL = 24;
    static final int GAME_SECONDS = 120;
    static final Color BACKGROUND = new Color(18, 25, 38);
    static final Color PANEL = new Color(29, 39, 56);
    static final Color GREEN = new Color(76, 220, 130);
    static final Color BLUE = new Color(75, 165, 255);
    static final String[] COLOR_NAMES = {"Green", "Blue", "Red", "Purple", "Orange", "Pink", "Cyan", "Yellow"};
    static final Color[] SNAKE_COLORS = {new Color(76,220,130),new Color(75,165,255),new Color(255,92,104),new Color(180,120,255),new Color(255,160,65),new Color(255,110,190),new Color(70,220,220),new Color(245,220,75)};
    static Color chooseSnakeColor(Component parent, String title) {
        JComboBox<String> choices = new JComboBox<>(COLOR_NAMES);
        int result = JOptionPane.showConfirmDialog(parent, choices, title, JOptionPane.OK_CANCEL_OPTION);
        return result == JOptionPane.OK_OPTION ? SNAKE_COLORS[choices.getSelectedIndex()] : null;
    }
    static int colorIndex(Color c) { for(int i=0;i<SNAKE_COLORS.length;i++) if(SNAKE_COLORS[i].equals(c)) return i; return 0; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HomeFrame().setVisible(true));
    }

    /** Loads an image from the classpath (jar / out folder) or, failing that, from the assets folder. */
    static Image loadImage(String fileName) {
        try (java.io.InputStream in = LANSnakeArena.class.getResourceAsStream("/" + fileName)) {
            if (in != null) { Image img = javax.imageio.ImageIO.read(in); if (img != null) return img; }
        } catch (IOException ignored) { }
        try { File f = new File("assets/" + fileName); if (f.exists()) return javax.imageio.ImageIO.read(f); } catch (IOException ignored) { }
        return null;
    }

    static Image makeIcon() {
        Image logoIcon = loadImage("bait-battle-icon.png");
        if (logoIcon != null) return logoIcon;
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(BACKGROUND); g.fillRoundRect(0, 0, 64, 64, 16, 16);
        g.setColor(GREEN); g.fillRoundRect(10, 34, 17, 17, 5, 5);
        g.fillRoundRect(25, 34, 17, 17, 5, 5);
        g.fillRoundRect(25, 19, 17, 17, 5, 5);
        g.fillRoundRect(40, 19, 14, 17, 5, 5);
        g.setColor(Color.WHITE); g.fillOval(47, 23, 3, 3);
        g.dispose(); return image;
    }

    static class HomeFrame extends JFrame {
        final CardLayout cards = new CardLayout();
        final JPanel screens = new JPanel(cards);
        HomeFrame() { this("welcome"); }
        HomeFrame(String startCard) {
            setTitle(GAME_NAME); setIconImage(makeIcon());
            setDefaultCloseOperation(EXIT_ON_CLOSE); setResizable(false);
            screens.add(welcomeScreen(), "welcome");
            screens.add(modeScreen(), "mode");
            screens.add(multiplayerScreen(), "multiplayer");
            setContentPane(screens); pack(); setLocationRelativeTo(null);
            cards.show(screens, startCard);
        }
        JPanel wallpaperPanel() {
            return new JPanel() {
                Image bg;
                { try { java.io.InputStream in = LANSnakeArena.class.getResourceAsStream("/neon-snake-wallpaper.png");
                      if (in != null) { bg = javax.imageio.ImageIO.read(in); in.close(); }
                      if (bg == null) { File f = new File("assets/neon-snake-wallpaper.png"); if (f.exists()) bg = javax.imageio.ImageIO.read(f); }
                  } catch (IOException ignored) {} }
                protected void paintComponent(Graphics graphics) {
                    super.paintComponent(graphics); Graphics2D g=(Graphics2D)graphics.create();
                    if(bg!=null) g.drawImage(bg,0,0,getWidth(),getHeight(),this); else { g.setPaint(new GradientPaint(0,0,new Color(3,8,24),getWidth(),getHeight(),new Color(0,45,55))); g.fillRect(0,0,getWidth(),getHeight()); }
                    g.setColor(new Color(0,5,18,105)); g.fillRect(0,0,getWidth(),getHeight()); g.dispose();
                }
            };
        }
        JPanel welcomeScreen() {
            JPanel p=wallpaperPanel(); p.setPreferredSize(new Dimension(820,520)); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
            p.setBorder(new EmptyBorder(30,45,55,45));
            JLabel title;
            Image logo=loadImage("bait-battle-logo.png");
            if(logo!=null){ int lh=270, lw=logo.getWidth(null)*lh/logo.getHeight(null); title=new JLabel(new ImageIcon(logo.getScaledInstance(lw,lh,Image.SCALE_SMOOTH))); }
            else { title=new JLabel("BAIT BATTLE"); title.setForeground(Color.WHITE); title.setFont(new Font("SansSerif",Font.BOLD,48)); }
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel sub=new JLabel("ENTER THE NEON BATTLEFIELD"); sub.setForeground(new Color(90,245,220)); sub.setFont(new Font("SansSerif",Font.BOLD,16)); sub.setAlignmentX(Component.CENTER_ALIGNMENT);
            JButton play=button("▶   PLAY",new Color(70,245,190)); play.setFont(new Font("SansSerif",Font.BOLD,22)); play.setBorder(new EmptyBorder(17,65,17,65)); play.setAlignmentX(Component.CENTER_ALIGNMENT);
            play.addActionListener(e -> cards.show(screens,"mode"));
            p.add(title); p.add(Box.createVerticalStrut(6)); p.add(sub); p.add(Box.createVerticalGlue()); p.add(play); p.add(Box.createVerticalGlue());
            return p;
        }
        JPanel modeScreen() {
            JPanel p=wallpaperPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS)); p.setBorder(new EmptyBorder(85,45,65,45));
            JLabel title=new JLabel("CHOOSE YOUR MODE"); title.setForeground(Color.WHITE); title.setFont(new Font("SansSerif",Font.BOLD,32)); title.setAlignmentX(Component.CENTER_ALIGNMENT);
            JButton solo=button("1 PLAYER",new Color(75,225,170)); solo.setAlignmentX(Component.CENTER_ALIGNMENT); solo.setMaximumSize(new Dimension(260,58));
            JButton duo=button("2 PLAYERS",new Color(70,175,255)); duo.setAlignmentX(Component.CENTER_ALIGNMENT); duo.setMaximumSize(new Dimension(260,58));
            JButton back=button("BACK",new Color(190,200,215)); back.setAlignmentX(Component.CENTER_ALIGNMENT);
            solo.addActionListener(e -> { String name=askName("Enter your player name:","Player 1"); if(name!=null){Color c=chooseSnakeColor(this,"Choose your snake colour"); if(c!=null){dispose();new GameFrame(true,"",name,c,true).setVisible(true);}} });
            duo.addActionListener(e -> cards.show(screens,"multiplayer")); back.addActionListener(e -> cards.show(screens,"welcome"));
            JButton scores=button("HIGH SCORES",new Color(255,215,90)); scores.setAlignmentX(Component.CENTER_ALIGNMENT); scores.setMaximumSize(new Dimension(260,58));
            scores.addActionListener(e -> HighScores.showDialog(this));
            p.add(title); p.add(Box.createVerticalStrut(38)); p.add(solo); p.add(Box.createVerticalStrut(16)); p.add(duo); p.add(Box.createVerticalStrut(16)); p.add(scores); p.add(Box.createVerticalStrut(22)); p.add(back);
            return p;
        }
        JPanel multiplayerScreen() {
            JPanel p=wallpaperPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS)); p.setBorder(new EmptyBorder(115,45,85,45));
            JLabel title=new JLabel("2 PLAYER LAN GAME"); title.setForeground(Color.WHITE); title.setFont(new Font("SansSerif",Font.BOLD,30)); title.setAlignmentX(Component.CENTER_ALIGNMENT);
            JButton host=button("HOST GAME",GREEN), join=button("JOIN GAME",BLUE), back=button("BACK",new Color(190,200,215));
            host.setAlignmentX(Component.CENTER_ALIGNMENT); join.setAlignmentX(Component.CENTER_ALIGNMENT); back.setAlignmentX(Component.CENTER_ALIGNMENT);
            host.addActionListener(e -> { String name=askName("Enter your player name (Host):","Player 1"); if(name!=null){Color c=chooseSnakeColor(this,"Choose your snake colour"); if(c!=null){dispose();new GameFrame(true,"",name,c).setVisible(true);}} });
            join.addActionListener(e -> showJoinDialog()); back.addActionListener(e -> cards.show(screens,"mode"));
            JLabel note=new JLabel("Both computers must be connected to the same Wi-Fi/LAN."); note.setForeground(new Color(225,235,245)); note.setFont(new Font("SansSerif",Font.PLAIN,12)); note.setAlignmentX(Component.CENTER_ALIGNMENT);
            p.add(title); p.add(Box.createVerticalStrut(42)); p.add(host); p.add(Box.createVerticalStrut(14)); p.add(join); p.add(Box.createVerticalStrut(20)); p.add(note); p.add(Box.createVerticalStrut(24)); p.add(back);
            return p;
        }
        String askName(String message, String fallback) {
            String value=JOptionPane.showInputDialog(this,message,fallback); if(value==null)return null; value=value.trim(); return value.isEmpty()?fallback:value.substring(0,Math.min(16,value.length()));
        }
        void showJoinDialog() {
            JTextField ip=new JTextField("192.168.1.10",15); JPanel p=new JPanel(new GridLayout(0,1,4,4)); p.add(new JLabel("Enter Host Computer IPv4 Address:")); p.add(ip);
            int result=JOptionPane.showConfirmDialog(this,p,"Join LAN Game",JOptionPane.OK_CANCEL_OPTION);
            if(result==JOptionPane.OK_OPTION&&!ip.getText().trim().isEmpty()){String name=askName("Enter your player name (Client):","Player 2"); if(name!=null){Color c=chooseSnakeColor(this,"Choose your snake colour"); if(c!=null){dispose();new GameFrame(false,ip.getText().trim(),name,c).setVisible(true);}}}
        }
    }

    static JButton button(String text, Color color) {
        JButton b = new JButton(text); b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setForeground(new Color(15, 24, 35)); b.setBackground(color); b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(12, 28, 12, 28)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static class GameFrame extends JFrame {
        final boolean hostMode;
        final boolean soloMode;
        Engine soloEngine;
        final String hostAddress;
        final String localPlayerName;
        final Color localSnakeColor;
        final Board board = new Board();
        final JLabel status = new JLabel("Starting...");
        final JLabel scores = new JLabel("Player 1: 0       Player 2: 0");
        final JLabel timer = new JLabel("02:00");
        final JButton restart = button("RESTART", new Color(255, 205, 90));
        final JButton pause = button("PAUSE", new Color(255, 205, 90));
        volatile boolean pauseRequested = false;
        volatile Direction localDirection = Direction.RIGHT;
        volatile boolean restartRequested = false;
        volatile PrintWriter clientWriter;
        volatile GameSnapshot latest = GameSnapshot.empty();
        volatile boolean connected = false;
        Server server;
        // --- added in v1.2 ---
        final JButton back = button("\u25C0 BACK", new Color(190, 200, 215));          // returns to the menu
        final JButton highScoresBtn = button("HIGH SCORES", new Color(255, 215, 90));   // 1-player only
        volatile boolean leaving = false;      // true once the player pressed BACK (stops error pop-ups)
        volatile Socket clientSocket;          // kept so BACK can close the client connection
        int soloBest = 0;                      // best saved score when the solo game started
        boolean scoreRecorded = false;         // makes sure a round is saved only once

        GameFrame(boolean hostMode, String hostAddress, String playerName, Color snakeColor) { this(hostMode,hostAddress,playerName,snakeColor,false); }
        GameFrame(boolean hostMode, String hostAddress, String playerName, Color snakeColor, boolean soloMode) {
            this.soloMode=soloMode; this.hostMode = hostMode; this.hostAddress = hostAddress; this.localPlayerName = playerName; this.localSnakeColor=snakeColor;
            setTitle(GAME_NAME + " - " + (soloMode ? "1 Player" : hostMode ? "Host / Player 1" : "Player 2"));
            setIconImage(makeIcon()); setDefaultCloseOperation(EXIT_ON_CLOSE); setResizable(false);
            JPanel root = new JPanel(new BorderLayout(0, 12)); root.setBackground(BACKGROUND); root.setBorder(new EmptyBorder(18, 18, 18, 18));
            JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
            JLabel heading = new JLabel(soloMode ? "BAIT BATTLE - 1 PLAYER" : "BAIT BATTLE"); heading.setForeground(Color.WHITE); heading.setFont(new Font("SansSerif", Font.BOLD, 21));
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0)); right.setOpaque(false);
            scores.setForeground(Color.WHITE); scores.setFont(new Font("SansSerif", Font.BOLD, 14));
            timer.setForeground(new Color(255, 215, 110)); timer.setFont(new Font("SansSerif", Font.BOLD, 17));
            right.add(scores); right.add(timer);
            back.setBorder(new EmptyBorder(6, 14, 6, 14)); back.setFont(new Font("SansSerif", Font.BOLD, 12));
            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0)); left.setOpaque(false); left.add(back); left.add(heading);
            top.add(left, BorderLayout.WEST); top.add(right, BorderLayout.EAST);
            JPanel bottom = new JPanel(new BorderLayout()); bottom.setOpaque(false);
            status.setForeground(new Color(190, 204, 222)); status.setFont(new Font("SansSerif", Font.PLAIN, 12));
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); actions.setOpaque(false);
            highScoresBtn.setBorder(new EmptyBorder(12, 16, 12, 16));
            if (soloMode) actions.add(highScoresBtn);
            actions.add(pause); actions.add(restart);
            bottom.add(status, BorderLayout.CENTER); bottom.add(actions, BorderLayout.EAST);
            // In solo and host mode the game loop thread reads these flags, so both modes share the same code path.
            restart.addActionListener(e -> { if (hostMode) restartRequested = true; else send("R"); board.requestFocusInWindow(); });
            pause.addActionListener(e -> { if (hostMode) pauseRequested = !pauseRequested; else send("P"); board.requestFocusInWindow(); });
            back.addActionListener(e -> leaveToMenu());
            highScoresBtn.addActionListener(e -> HighScores.showDialog(this));
            root.add(top, BorderLayout.NORTH); root.add(board, BorderLayout.CENTER); root.add(bottom, BorderLayout.SOUTH);
            setContentPane(root); pack(); setLocationRelativeTo(null);
            installKeys();
            if (soloMode) startSoloGame(); else if (hostMode) startServer(); else startClient();
        }

        void startSoloGame() {
            soloBest = HighScores.best();
            soloEngine = new Engine(localPlayerName, localSnakeColor, BLUE); soloEngine.two.body.clear(); latest = soloEngine.snapshot();
            refresh();
            Thread loop = new Thread(() -> {
                try {
                    while (isDisplayable()) {
                        if (restartRequested) {            // RESTART pressed
                            soloEngine.reset(); soloEngine.two.body.clear();
                            localDirection = Direction.RIGHT; pauseRequested = false; scoreRecorded = false; restartRequested = false;
                        }
                        soloEngine.paused = pauseRequested;
                        soloEngine.tickSolo(localDirection);
                        if (soloEngine.over) finishSoloRound();   // save score when the round ends
                        latest = soloEngine.snapshot();
                        SwingUtilities.invokeLater(this::refresh);
                        Thread.sleep(125);
                    }
                } catch (InterruptedException ignored) { }
            }, "Snake-Solo-Game");
            loop.setDaemon(true); loop.start();
        }

        /** Saves the finished 1-player round to the high-score file (only once per round). */
        synchronized void finishSoloRound() {
            if (scoreRecorded || soloEngine == null) return;
            scoreRecorded = true;
            int score = soloEngine.score1;
            boolean newBest = score > 0 && HighScores.add(localPlayerName, score);
            if (newBest) soloBest = score;
            if (soloEngine.over) soloEngine.winner += newBest ? "\nNEW HIGH SCORE: " + score : "\nScore: " + score + "   Best: " + soloBest;
        }

        /** BACK button: stops the game/network cleanly and reopens the 1 PLAYER / 2 PLAYERS menu. */
        void leaveToMenu() {
            // Only ask for confirmation when a live 2-player match would be cut off.
            if (!soloMode && connected && !latest.over) {
                int ok = JOptionPane.showConfirmDialog(this, "Leave this match? The connection will be closed for both players.", "Back to menu", JOptionPane.YES_NO_OPTION);
                if (ok != JOptionPane.YES_OPTION) return;
            }
            leaving = true;
            if (soloMode) finishSoloRound();                       // keep the score if the player quits mid-game
            if (server != null) server.shutdown();                 // frees port 5055 so we can host again
            Socket s = clientSocket; if (s != null) { try { s.close(); } catch (IOException ignored) { } }
            dispose();                                              // also ends the solo game loop
            new HomeFrame("mode").setVisible(true);
        }

        void installKeys() {
            board.setFocusable(true); board.requestFocusInWindow();
            bind("UP", KeyEvent.VK_UP); bind("DOWN", KeyEvent.VK_DOWN); bind("LEFT", KeyEvent.VK_LEFT); bind("RIGHT", KeyEvent.VK_RIGHT);
            bind("UP", KeyEvent.VK_W); bind("DOWN", KeyEvent.VK_S); bind("LEFT", KeyEvent.VK_A); bind("RIGHT", KeyEvent.VK_D);
        }
        void bind(String direction, int key) {
            String name = direction + key;
            board.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0), name);
            board.getActionMap().put(name, new AbstractAction() { public void actionPerformed(ActionEvent e) {
                Direction d = Direction.valueOf(direction);
                if (hostMode) localDirection = d; else send("D|" + d.name());
            }});
        }
        void startServer() {
            status.setText("Hosting on port " + PORT + " — waiting for Player 2 to join...");
            server = new Server(this); server.start();
        }
        void startClient() {
            status.setText("Connecting to " + hostAddress + ":" + PORT + "...");
            Thread t = new Thread(() -> {
                try {
                    Socket socket = new Socket(); clientSocket = socket; socket.connect(new InetSocketAddress(hostAddress, PORT), 7000);
                    socket.setTcpNoDelay(true);
                    clientWriter = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
                    clientWriter.println("N|" + localPlayerName.replace("|", " ") + "|" + colorIndex(localSnakeColor));
                    BufferedReader handshake = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    String response = handshake.readLine();
                    if (!"OK".equals(response)) throw new IOException(response == null ? "Host closed the connection." : response.replace("ERR|", ""));
                    connected = true;
                    SwingUtilities.invokeLater(() -> status.setText("Connected — use W A S D or arrow keys to move."));
                    try (BufferedReader in = handshake) {
                        String line; while ((line = in.readLine()) != null) {
                            if (line.startsWith("S|")) {
                                latest = GameSnapshot.parse(line);
                                SwingUtilities.invokeLater(this::refresh);
                            }
                        }
                    }
                    connected = false;
                    if (!leaving) SwingUtilities.invokeLater(() -> status.setText("Disconnected from host."));
                } catch (IOException ex) {
                    if (leaving) return;   // we closed the socket ourselves with BACK
                    SwingUtilities.invokeLater(() -> { status.setText("Could not connect. Check IP, Wi-Fi and firewall."); JOptionPane.showMessageDialog(this, "Connection failed: " + ex.getMessage() + "\nMake sure the host is running and both PCs are on the same LAN.", "Connection Error", JOptionPane.ERROR_MESSAGE); });
                }
            }, "LAN-Client-Receiver"); t.setDaemon(true); t.start();
        }
        void send(String message) { PrintWriter w = clientWriter; if (w != null) w.println(message); }
        void refresh() {
            String first = latest.name1.isEmpty() ? "Player 1" : latest.name1;
            String second = latest.name2.isEmpty() ? "Player 2" : latest.name2;
            scores.setText(soloMode ? first + ": " + latest.score1 + "       BEST: " + Math.max(soloBest, latest.score1) : first + ": " + latest.score1 + "       " + second + ": " + latest.score2);
            timer.setText(String.format("%02d:%02d", latest.seconds / 60, latest.seconds % 60));
            pause.setText(latest.paused ? "RESUME" : "PAUSE");
            if (latest.over) status.setText(latest.winner.replace("\n", " - ") + (soloMode ? "" : "  |  Press RESTART to play again."));
            else if (latest.paused) status.setText("GAME PAUSED — press RESUME to continue.");
            else if (soloMode) status.setText("1 PLAYER MODE — use arrow keys or W A S D.");
            else if (connected) status.setText("Connected — " + (hostMode ? second + ": use W A S D" : first + " is hosting") + ".");
            board.repaint();
        }
    }

    /** Stores the top 5 one-player scores in a text file in the user's home folder (line format: score|date|name). */
    static class HighScores {
        static final int MAX = 5;
        static final File FILE = new File(System.getProperty("user.home"), "LANSnakeArena-highscores.txt");
        record Entry(String name, int score, String date) { }

        static List<Entry> load() {
            List<Entry> list = new ArrayList<>();
            if (!FILE.exists()) return list;
            try (BufferedReader r = new BufferedReader(new FileReader(FILE))) {
                String line;
                while ((line = r.readLine()) != null) {
                    String[] p = line.split("\\|", 3);
                    if (p.length == 3) { try { list.add(new Entry(p[2], Integer.parseInt(p[0].trim()), p[1])); } catch (NumberFormatException ignored) { } }
                }
            } catch (IOException ignored) { }
            list.sort((a, b) -> Integer.compare(b.score(), a.score()));
            return list;
        }
        static int best() { List<Entry> l = load(); return l.isEmpty() ? 0 : l.get(0).score(); }

        /** Adds a score, keeps the best MAX entries, and returns true if it beat the previous top score. */
        static synchronized boolean add(String name, int score) {
            List<Entry> list = load();
            boolean newBest = list.isEmpty() || score > list.get(0).score();
            list.add(new Entry(name.replace("|", " "), score, java.time.LocalDate.now().toString()));
            list.sort((a, b) -> Integer.compare(b.score(), a.score()));
            while (list.size() > MAX) list.remove(list.size() - 1);
            try (PrintWriter w = new PrintWriter(new FileWriter(FILE))) {
                for (Entry e : list) w.println(e.score() + "|" + e.date() + "|" + e.name());
            } catch (IOException ignored) { }   // if the file cannot be written the game still works
            return newBest;
        }

        static void showDialog(Component parent) {
            StringBuilder sb = new StringBuilder("<html><body style='width:300px'><h2 align='center'>TOP 5 HIGH SCORES</h2><table width='100%' cellpadding='4'>");
            List<Entry> list = load();
            if (list.isEmpty()) sb.append("<tr><td align='center'>No scores yet - play a 1 PLAYER game!</td></tr>");
            for (int i = 0; i < list.size(); i++) {
                Entry e = list.get(i);
                String safe = e.name().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
                sb.append("<tr><td>#").append(i + 1).append("</td><td>").append(safe).append("</td><td align='right'><b>")
                  .append(e.score()).append("</b></td><td align='right'>").append(e.date()).append("</td></tr>");
            }
            sb.append("</table></body></html>");
            JOptionPane.showMessageDialog(parent, new JLabel(sb.toString()), "High Scores", JOptionPane.PLAIN_MESSAGE);
        }
    }

    enum Direction { UP, DOWN, LEFT, RIGHT }
    static class Snake {
        final LinkedList<Point> body = new LinkedList<>();
        Direction direction;
        Snake(int x, int y, Direction d) { direction = d; for (int i=0;i<4;i++) body.add(new Point(x - (d == Direction.RIGHT ? i : d == Direction.LEFT ? -i : 0), y - (d == Direction.DOWN ? i : d == Direction.UP ? -i : 0))); }
        Point nextHead(Direction d) { Point h = body.getFirst(); return switch (d) { case UP -> new Point(h.x,h.y-1); case DOWN -> new Point(h.x,h.y+1); case LEFT -> new Point(h.x-1,h.y); case RIGHT -> new Point(h.x+1,h.y); }; }
    }
    static class Engine {
        Snake one, two; Point food; boolean bonusFood; int score1, score2, seconds = GAME_SECONDS; boolean over, paused; String winner = "", name1 = "Player 1", name2 = "Player 2"; Color color1=GREEN,color2=BLUE; long lastSecond = System.currentTimeMillis();
        Engine(String firstName,Color firstColor,Color secondColor) { name1=firstName;color1=firstColor;color2=secondColor;reset(); }
        void reset() { one = new Snake(5, 5, Direction.RIGHT); two = new Snake(COLS-6, ROWS-6, Direction.LEFT); score1=score2=0; seconds=GAME_SECONDS; over=false; paused=false; winner=""; lastSecond=System.currentTimeMillis(); placeFood(); }
        void placeFood() { Random r = new Random(); do { food = new Point(r.nextInt(COLS), r.nextInt(ROWS)); } while (one.body.contains(food) || two.body.contains(food)); bonusFood = r.nextInt(5) == 0; }
        void tick(Direction d1, Direction d2) {
            if (over) return;
            if (paused) { lastSecond = System.currentTimeMillis(); return; }
            one.direction = safeDirection(one.direction, d1); two.direction = safeDirection(two.direction, d2);
            Point h1 = one.nextHead(one.direction), h2 = two.nextHead(two.direction);
            boolean eat1 = h1.equals(food), eat2 = h2.equals(food);
            boolean hit1 = wall(h1) || one.body.contains(h1) || two.body.contains(h1) || h1.equals(h2);
            boolean hit2 = wall(h2) || two.body.contains(h2) || one.body.contains(h2) || h1.equals(h2);
            if (hit1 || hit2) { over=true; winner = hit1 && hit2 ? "DRAW!" : hit1 ? name2.toUpperCase() + " WINS!" : name1.toUpperCase() + " WINS!"; return; }
            move(one, h1, eat1); move(two, h2, eat2);
            int points = bonusFood ? 30 : 10;
            if (eat1) score1 += points; if (eat2) score2 += points;
            if (eat1 || eat2) placeFood();
            long now = System.currentTimeMillis(); if (now - lastSecond >= 1000) { seconds--; lastSecond = now; if (seconds <= 0) { over=true; winner = score1 == score2 ? "DRAW!" : score1 > score2 ? name1.toUpperCase() + " WINS!" : name2.toUpperCase() + " WINS!"; } }
        }
        void tickSolo(Direction requested) {
            if(over)return; if(paused){lastSecond=System.currentTimeMillis();return;}
            one.direction=safeDirection(one.direction,requested); Point head=one.nextHead(one.direction);
            if(wall(head)||one.body.contains(head)){over=true;winner="GAME OVER!";return;}
            boolean eat=head.equals(food); move(one,head,eat); if(eat){score1+=bonusFood?30:10;placeSoloFood();}
            long now=System.currentTimeMillis(); if(now-lastSecond>=1000){seconds--;lastSecond=now;if(seconds<=0){over=true;winner="TIME UP!";}}
        }
        void placeSoloFood(){Random r=new Random();do{food=new Point(r.nextInt(COLS),r.nextInt(ROWS));}while(one.body.contains(food));bonusFood=r.nextInt(5)==0;}
        Direction safeDirection(Direction current, Direction requested) {
            if ((current == Direction.UP && requested == Direction.DOWN) || (current == Direction.DOWN && requested == Direction.UP) || (current == Direction.LEFT && requested == Direction.RIGHT) || (current == Direction.RIGHT && requested == Direction.LEFT)) return current;
            return requested;
        }
        boolean wall(Point p) { return p.x<0 || p.x>=COLS || p.y<0 || p.y>=ROWS; }
        void move(Snake s, Point head, boolean grow) { s.body.addFirst(head); if (!grow) s.body.removeLast(); }
        GameSnapshot snapshot() { return new GameSnapshot(seconds, score1, score2, over, paused, winner, food, bonusFood, name1, name2, new ArrayList<>(one.body), new ArrayList<>(two.body),color1,color2); }
    }
    static class Server extends Thread {
        final GameFrame frame; volatile ServerSocket listener; volatile Socket peer; volatile Direction remoteDirection = Direction.LEFT; volatile boolean remoteRestart = false; volatile boolean stop;
        Server(GameFrame f) { super("LAN-Snake-Host"); frame=f; setDaemon(true); }
        /** Called by the BACK button: closes both sockets so accept()/read() stop and the port is released. */
        void shutdown() {
            stop = true;
            try { if (peer != null) peer.close(); } catch (IOException ignored) { }
            try { if (listener != null) listener.close(); } catch (IOException ignored) { }
        }
        public void run() {
            try (ServerSocket ss = new ServerSocket(PORT)) {
                listener = ss; if (stop) return;
                ss.setSoTimeout(0);
                Socket socket = ss.accept(); peer = socket; socket.setTcpNoDelay(true); frame.connected=true;
                PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String hello=in.readLine(); String[] hp=hello==null?new String[0]:hello.split("\\|",-1);
                if(hp.length<3 || !hp[0].equals("N")){out.println("ERR|Invalid player details.");socket.close();return;}
                final String[] engineNameHolder={hp[1]}; final int remoteColor;
                int parsed; try{parsed=Integer.parseInt(hp[2]);}catch(NumberFormatException ex){parsed=-1;} remoteColor=parsed;
                if(remoteColor<0 || remoteColor>=SNAKE_COLORS.length || SNAKE_COLORS[remoteColor].equals(frame.localSnakeColor)){
                    out.println("ERR|That snake colour is already selected by the host. Please choose another colour.");socket.close();return;
                }
                out.println("OK");
                Thread reader = new Thread(() -> {
                    try { String line; while ((line=in.readLine())!=null) {
                        if (line.startsWith("D|")) { try { remoteDirection=Direction.valueOf(line.substring(2)); } catch (IllegalArgumentException ignored) {} }
                        else if (line.equals("R")) remoteRestart=true;
                        else if (line.equals("P")) frame.pauseRequested = !frame.pauseRequested;
                    }} catch (IOException ignored) { }
                }, "LAN-Snake-Commands"); reader.setDaemon(true); reader.start();
                Engine engine = new Engine(frame.localPlayerName,frame.localSnakeColor,SNAKE_COLORS[remoteColor]);
                SwingUtilities.invokeLater(() -> frame.status.setText("Player 2 connected — use arrow keys to move."));
                while (!socket.isClosed() && !stop) {
                    if (frame.restartRequested || remoteRestart) { engine.reset(); frame.restartRequested=false; remoteRestart=false; }
                    engine.paused = frame.pauseRequested;
                    engine.name2 = engineNameHolder[0];
                    engine.tick(frame.localDirection, remoteDirection);
                    GameSnapshot snap = engine.snapshot(); out.println(snap.toWire());
                    frame.latest=snap;
                    SwingUtilities.invokeLater(frame::refresh);
                    if (out.checkError()) break;
                    Thread.sleep(125);
                }
                frame.connected=false; socket.close();
            } catch (BindException ex) {
                SwingUtilities.invokeLater(() -> { frame.status.setText("Port " + PORT + " is already in use."); JOptionPane.showMessageDialog(frame, "Another game may already be hosting on this computer.", "Host Error", JOptionPane.ERROR_MESSAGE); });
            } catch (IOException | InterruptedException ex) {
                if (!stop) SwingUtilities.invokeLater(() -> frame.status.setText("Network stopped: " + ex.getMessage()));
            }
        }
    }

    static class GameSnapshot {
        int seconds, score1, score2; boolean over, paused, bonusFood; String winner, name1, name2; Point food; List<Point> one,two; Color color1,color2;
        GameSnapshot(int s,int a,int b,boolean o,boolean p,String w,Point f,boolean bonus,String n1,String n2,List<Point> x,List<Point> y,Color c1,Color c2) { seconds=s;score1=a;score2=b;over=o;paused=p;winner=w;food=f;bonusFood=bonus;name1=n1;name2=n2;one=x;two=y;color1=c1;color2=c2; }
        static GameSnapshot empty() { return new GameSnapshot(GAME_SECONDS,0,0,false,false,"",new Point(15,10),false,"Player 1","Player 2",new ArrayList<>(),new ArrayList<>(),GREEN,BLUE); }
        String toWire() { return "S|"+seconds+"|"+score1+"|"+score2+"|"+over+"|"+paused+"|"+winner+"|"+food.x+","+food.y+"|"+bonusFood+"|"+name1.replace("|"," ")+"|"+name2.replace("|"," ")+"|"+encode(one)+"|"+encode(two)+"|"+colorIndex(color1)+"|"+colorIndex(color2); }
        static String encode(List<Point> ps) { StringJoiner j=new StringJoiner(";"); for(Point p:ps) j.add(p.x+","+p.y); return j.toString(); }
        static List<Point> decode(String s) { List<Point> a=new ArrayList<>(); if(s.isEmpty())return a; for(String pair:s.split(";")){String[] xy=pair.split(",");a.add(new Point(Integer.parseInt(xy[0]),Integer.parseInt(xy[1])));}return a; }
        static GameSnapshot parse(String line) { try { String[] a=line.split("\\|",-1); String[] f=a[7].split(","); return new GameSnapshot(Integer.parseInt(a[1]),Integer.parseInt(a[2]),Integer.parseInt(a[3]),Boolean.parseBoolean(a[4]),Boolean.parseBoolean(a[5]),a[6],new Point(Integer.parseInt(f[0]),Integer.parseInt(f[1])),Boolean.parseBoolean(a[8]),a[9],a[10],decode(a[11]),decode(a[12]),SNAKE_COLORS[Integer.parseInt(a[13])],SNAKE_COLORS[Integer.parseInt(a[14])]); } catch(Exception ex) { return empty(); } }
    }

    static class Board extends JPanel {
        GameFrame frame;
        Board() { setPreferredSize(new Dimension(COLS*CELL, ROWS*CELL)); setBackground(new Color(12,18,29)); setBorder(BorderFactory.createLineBorder(new Color(58,76,101),2)); }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics); Graphics2D g=(Graphics2D)graphics.create(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight(); g.setColor(new Color(28,39,56)); for(int x=0;x<=COLS;x++)g.drawLine(x*CELL,0,x*CELL,h); for(int y=0;y<=ROWS;y++)g.drawLine(0,y*CELL,w,y*CELL);
            // The active GameFrame is found through the component hierarchy.
            Window window=SwingUtilities.getWindowAncestor(this); if(!(window instanceof GameFrame gf)){g.dispose();return;} GameSnapshot s=gf.latest;
            drawSnake(g,s.one,s.color1); drawSnake(g,s.two,s.color2);
            g.setColor(s.bonusFood ? new Color(255, 205, 55) : new Color(255,92,104)); g.fillOval(s.food.x*CELL+5,s.food.y*CELL+5,CELL-10,CELL-10);
            g.setFont(new Font("SansSerif", Font.BOLD, 11)); g.setColor(new Color(220, 228, 240));
            g.drawString("RED FOOD: +10     GOLD FOOD: +30", 10, 16);
            if(s.over || s.paused){
                g.setColor(new Color(5,10,18,190)); g.fillRect(0,0,w,h);
                String[] lines=(s.over ? s.winner : "PAUSED").split("\n"); int y=h/2-(lines.length-1)*20;
                for(int i=0;i<lines.length;i++){
                    g.setFont(new Font("SansSerif",Font.BOLD,i==0?32:22));
                    g.setColor(lines[i].startsWith("NEW HIGH") ? new Color(255,215,90) : Color.WHITE);
                    FontMetrics fm=g.getFontMetrics(); g.drawString(lines[i],(w-fm.stringWidth(lines[i]))/2,y); y+=40;
                }
            }
            g.dispose();
        }
        void drawSnake(Graphics2D g,List<Point> body,Color color){ for(int i=0;i<body.size();i++){Point p=body.get(i);g.setColor(i==0?color.brighter():color);g.fillRoundRect(p.x*CELL+2,p.y*CELL+2,CELL-4,CELL-4,7,7);} }
    }
}
