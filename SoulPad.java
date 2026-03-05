/**
 * ╔═══════════════════════════════════════════════════════════════╗
 * ║                    S O U L _ P A D                           ║
 * ║            Advanced Text Editor  — LRD-TECH                  ║
 * ╠═══════════════════════════════════════════════════════════════╣
 * ║  Developer   : LRD_SOUL                                      ║
 * ║  Company     : LRD-TECH                                      ║
 * ║  Instagram   : lrd_soul                                      ║
 * ║  Telegram    : lrd_soul                                      ║
 * ║  WhatsApp    : 9944762900                                     ║
 * ╚═══════════════════════════════════════════════════════════════╝
 *
 * Cross-platform: Windows (7/8/10/11) & Linux
 * Built with Core Java (Swing/AWT) — No external dependencies
 */

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.*;
import javax.swing.undo.*;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.dnd.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.Timer;
import java.util.prefs.Preferences;

public class SoulPad extends JFrame {

    // ══════════════════════ CONSTANTS ══════════════════════
    static final String APP_NAME    = "SOUL_PAD";
    static final String VERSION     = "2.0.1";
    static final String COMPANY     = "LRD-TECH";
    static final String DEVELOPER   = "LRD_SOUL";
    static final String INSTAGRAM   = "lrd_soul";
    static final String TELEGRAM    = "lrd_soul";
    static final String WHATSAPP    = "9944762900";

    // ══════════════════════ THEME COLORS ══════════════════════
    static final Color BG_DEEP      = new Color(10,  12,  20);
    static final Color BG_PANEL     = new Color(16,  20,  32);
    static final Color BG_EDITOR    = new Color(13,  16,  26);
    static final Color BG_TAB       = new Color(20,  26,  42);
    static final Color BG_TAB_SEL   = new Color(25,  34,  55);
    static final Color BG_MENU      = new Color(14,  18,  30);
    static final Color BG_TOOLBAR   = new Color(18,  22,  36);
    static final Color BG_STATUS    = new Color(12,  16,  28);
    static final Color BG_LNUM      = new Color(16,  20,  34);
    static final Color BG_DIALOG    = new Color(18,  22,  36);
    static final Color BG_INPUT     = new Color(22,  28,  48);
    static final Color BG_HOVER     = new Color(30,  40,  65);
    static final Color BG_SCROLLBAR = new Color(28,  36,  55);

    static final Color ACCENT_CYAN  = new Color(0,   210, 255);
    static final Color ACCENT_BLUE  = new Color(50,  130, 255);
    static final Color ACCENT_PURP  = new Color(160, 80,  255);
    static final Color ACCENT_TEAL  = new Color(0,   230, 180);
    static final Color ACCENT_GOLD  = new Color(255, 200, 50);
    static final Color ACCENT_RED   = new Color(255, 70,  90);
    static final Color ACCENT_GREEN = new Color(60,  220, 130);

    static final Color FG_PRIMARY   = new Color(220, 230, 255);
    static final Color FG_SECONDARY = new Color(130, 150, 190);
    static final Color FG_MUTED     = new Color(70,  90,  130);
    static final Color FG_LNUM      = new Color(60,  80,  120);
    static final Color FG_LNUM_CUR  = new Color(0,   180, 220);
    static final Color FG_CURSOR    = new Color(0,   220, 255);
    static final Color SEL_COLOR    = new Color(0,   130, 200, 60);
    static final Color BORDER_DIM   = new Color(30,  40,  65);
    static final Color BORDER_GLOW  = new Color(0,   180, 230, 80);

    // Platform
    static final String OS          = System.getProperty("os.name","").toLowerCase();
    static final boolean IS_WINDOWS = OS.contains("windows");
    static final boolean IS_LINUX   = OS.contains("linux") || OS.contains("nix");
    static final boolean IS_MAC     = OS.contains("mac");
    static final String  PLATFORM   = IS_WINDOWS ? "Windows" : IS_LINUX ? "Linux" : IS_MAC ? "macOS" : "Unknown";

    // Preferences
    static Preferences PREFS = Preferences.userNodeForPackage(SoulPad.class);

    // ══════════════════════ FIELDS ══════════════════════
    private JTabbedPane   tabPane;
    private JLabel        statusFile, statusPos, statusWords, statusEnc, statusPlatform, statusTime;
    private JPanel        statusBar;
    private JMenuBar      menuBar;
    private JToolBar      toolBar;
    private FindReplaceDialog findReplaceDialog;
    private SettingsDialog    settingsDialog;
    private List<String>      recentFiles = new ArrayList<>();
    private JMenu             recentMenu;
    private Timer             clockTimer;
    private boolean           autoSaveEnabled = false;
    private Timer             autoSaveTimer;
    private int               tabCounter = 1;
    private String            currentFont = PREFS.get("font.name", "Monospaced");
    private int               currentFontSize = PREFS.getInt("font.size", 14);
    private boolean           darkMode = true;
    private boolean           wordWrap = PREFS.getBoolean("word.wrap", false);
    private boolean           showLineNumbers = PREFS.getBoolean("show.linenums", true);
    private int               zoomLevel = PREFS.getInt("zoom", 100);

    // ══════════════════════ MAIN ══════════════════════
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        applyPlatformHints();
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            applyGlobalTheme();
            SoulPad app = new SoulPad();
            app.setVisible(true);
            // Open file if passed as argument
            if (args.length > 0) {
                File f = new File(args[0]);
                if (f.exists()) app.openFile(f);
            }
        });
    }

    static void applyPlatformHints() {
        if (IS_LINUX) {
            System.setProperty("sun.java2d.opengl", "true");
        }
        if (IS_WINDOWS) {
            System.setProperty("sun.java2d.d3d", "true");
        }
    }

    // ══════════════════════ CONSTRUCTOR ══════════════════════
    public SoulPad() {
        super(APP_NAME + " — " + COMPANY);
        loadRecentFiles();
        buildUI();
        setupDragDrop();
        startClockTimer();
        setupAutoSave();
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { exitApp(); }
        });
        // New tab on startup
        newTab();
        // Size & Center
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int w = Math.min(1280, (int)(screen.width * 0.85));
        int h = Math.min(800,  (int)(screen.height * 0.85));
        setSize(w, h);
        setLocationRelativeTo(null);
        setIconImage(createAppIcon());
    }

    // ══════════════════════ UI BUILD ══════════════════════
    void buildUI() {
        setBackground(BG_DEEP);
        getContentPane().setBackground(BG_DEEP);
        setLayout(new BorderLayout(0, 0));

        menuBar = buildMenuBar();
        setJMenuBar(menuBar);

        toolBar = buildToolBar();
        add(toolBar, BorderLayout.NORTH);

        tabPane = buildTabPane();
        add(tabPane, BorderLayout.CENTER);

        statusBar = buildStatusBar();
        add(statusBar, BorderLayout.SOUTH);
    }

    // ══════════════════════ MENU BAR ══════════════════════
    JMenuBar buildMenuBar() {
        JMenuBar mb = new JMenuBar();
        mb.setBackground(BG_MENU);
        mb.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_DIM));

        mb.add(fileMenu());
        mb.add(editMenu());
        mb.add(viewMenu());
        mb.add(formatMenu());
        mb.add(toolsMenu());
        mb.add(helpMenu());

        // Right-aligned brand
        mb.add(Box.createHorizontalGlue());
        JLabel brand = new JLabel(APP_NAME + " ⬡ " + COMPANY + "  ");
        brand.setForeground(new Color(ACCENT_CYAN.getRed(), ACCENT_CYAN.getGreen(), ACCENT_CYAN.getBlue(), 120));
        brand.setFont(new Font("Monospaced", Font.BOLD, 11));
        mb.add(brand);
        return mb;
    }

    JMenu fileMenu() {
        JMenu m = styledMenu("File");
        m.add(menuItem("New",           "Ctrl+N", e -> newTab()));
        m.add(menuItem("New Window",    "Ctrl+Shift+N", e -> launchNewWindow()));
        m.addSeparator();
        m.add(menuItem("Open...",       "Ctrl+O", e -> openFileDialog()));
        recentMenu = styledMenu("Open Recent");
        refreshRecentMenu();
        m.add(recentMenu);
        m.addSeparator();
        m.add(menuItem("Save",          "Ctrl+S", e -> saveCurrentTab()));
        m.add(menuItem("Save As...",    "Ctrl+Shift+S", e -> saveAsCurrentTab()));
        m.add(menuItem("Save All",      "Ctrl+Alt+S", e -> saveAllTabs()));
        m.addSeparator();
        m.add(menuItem("Close Tab",     "Ctrl+W", e -> closeCurrentTab()));
        m.add(menuItem("Close All",     "Ctrl+Shift+W", e -> closeAllTabs()));
        m.addSeparator();
        m.add(menuItem("Print...",      "Ctrl+P", e -> printCurrentTab()));
        m.addSeparator();
        m.add(menuItem("Exit",          "Alt+F4", e -> exitApp()));
        return m;
    }

    JMenu editMenu() {
        JMenu m = styledMenu("Edit");
        m.add(menuItem("Undo",          "Ctrl+Z", e -> undoCurrent()));
        m.add(menuItem("Redo",          "Ctrl+Y", e -> redoCurrent()));
        m.addSeparator();
        m.add(menuItem("Cut",           "Ctrl+X", e -> editOp("cut")));
        m.add(menuItem("Copy",          "Ctrl+C", e -> editOp("copy")));
        m.add(menuItem("Paste",         "Ctrl+V", e -> editOp("paste")));
        m.add(menuItem("Select All",    "Ctrl+A", e -> editOp("selectAll")));
        m.add(menuItem("Duplicate Line","Ctrl+D", e -> duplicateLine()));
        m.addSeparator();
        m.add(menuItem("Find...",       "Ctrl+F", e -> showFind()));
        m.add(menuItem("Find & Replace","Ctrl+H", e -> showFindReplace()));
        m.add(menuItem("Go to Line...", "Ctrl+G", e -> gotoLine()));
        m.addSeparator();
        m.add(menuItem("Insert Date/Time","F5",   e -> insertDateTime()));
        m.add(menuItem("To UPPERCASE",  "Ctrl+U", e -> changeCase(true)));
        m.add(menuItem("To lowercase",  "Ctrl+L", e -> changeCase(false)));
        m.add(menuItem("Delete Line",   "Ctrl+Shift+K", e -> deleteLine()));
        m.add(menuItem("Comment Line",  "Ctrl+/", e -> commentLine()));
        return m;
    }

    JMenu viewMenu() {
        JMenu m = styledMenu("View");

        JCheckBoxMenuItem ww = new JCheckBoxMenuItem("Word Wrap", wordWrap);
        styleCheckItem(ww);
        ww.setAccelerator(KeyStroke.getKeyStroke("ctrl shift W"));
        ww.addActionListener(e -> toggleWordWrap());
        m.add(ww);

        JCheckBoxMenuItem ln = new JCheckBoxMenuItem("Line Numbers", showLineNumbers);
        styleCheckItem(ln);
        ln.addActionListener(e -> toggleLineNumbers());
        m.add(ln);

        m.addSeparator();
        m.add(menuItem("Zoom In",       "ctrl EQUALS", e -> zoom(10)));
        m.add(menuItem("Zoom Out",      "ctrl MINUS",  e -> zoom(-10)));
        m.add(menuItem("Reset Zoom",    "ctrl 0",      e -> { zoomLevel = 100; applyZoom(); }));
        m.addSeparator();
        m.add(menuItem("Status Bar",    null,          e -> statusBar.setVisible(!statusBar.isVisible())));
        m.add(menuItem("Tool Bar",      null,          e -> toolBar.setVisible(!toolBar.isVisible())));
        m.addSeparator();
        m.add(menuItem("Focus Mode",    "F11",         e -> toggleFocusMode()));
        return m;
    }

    JMenu formatMenu() {
        JMenu m = styledMenu("Format");
        m.add(menuItem("Font...",       null, e -> showFontDialog()));
        m.addSeparator();
        m.add(menuItem("Indent Lines",  "Tab",          e -> indentLines(true)));
        m.add(menuItem("Unindent Lines","shift Tab",     e -> indentLines(false)));
        m.add(menuItem("Sort Lines A-Z",null,            e -> sortLines(true)));
        m.add(menuItem("Sort Lines Z-A",null,            e -> sortLines(false)));
        m.add(menuItem("Remove Duplicates",null,         e -> removeDuplicates()));
        m.add(menuItem("Trim Whitespace",null,           e -> trimWhitespace()));
        m.addSeparator();
        m.add(menuItem("Encoding: UTF-8",null,           e -> setEncoding("UTF-8")));
        m.add(menuItem("Encoding: UTF-16",null,          e -> setEncoding("UTF-16")));
        m.add(menuItem("Encoding: ISO-8859-1",null,      e -> setEncoding("ISO-8859-1")));
        return m;
    }

    JMenu toolsMenu() {
        JMenu m = styledMenu("Tools");
        m.add(menuItem("Word Count",    "Ctrl+Shift+C", e -> showWordCount()));
        m.add(menuItem("Character Map", null,           e -> showCharMap()));
        m.add(menuItem("Hash Text (MD5)",null,          e -> hashText()));
        m.addSeparator();
        JCheckBoxMenuItem as = new JCheckBoxMenuItem("Auto-Save (30s)", autoSaveEnabled);
        styleCheckItem(as);
        as.addActionListener(e -> toggleAutoSave(as.isSelected()));
        m.add(as);
        m.addSeparator();
        m.add(menuItem("Settings",      "Ctrl+,",       e -> showSettings()));
        return m;
    }

    JMenu helpMenu() {
        JMenu m = styledMenu("Help");
        m.add(menuItem("Keyboard Shortcuts","F1",       e -> showShortcuts()));
        m.add(menuItem("About SOUL_PAD",    null,       e -> showAbout()));
        return m;
    }

    JMenu styledMenu(String text) {
        JMenu m = new JMenu(text);
        m.setForeground(FG_PRIMARY);
        m.setBackground(BG_MENU);
        m.setFont(new Font("SansSerif", Font.PLAIN, 13));
        m.getPopupMenu().setBackground(BG_MENU);
        m.getPopupMenu().setBorder(new MatteBorder(1, 1, 1, 1, BORDER_DIM));
        return m;
    }

    JMenuItem menuItem(String text, String shortcut, ActionListener al) {
        JMenuItem mi = new JMenuItem(text);
        mi.setForeground(FG_PRIMARY);
        mi.setBackground(BG_MENU);
        mi.setFont(new Font("SansSerif", Font.PLAIN, 13));
        mi.setBorder(new EmptyBorder(5, 18, 5, 40));
        if (shortcut != null) {
            mi.setAccelerator(KeyStroke.getKeyStroke(shortcut));
            mi.setForeground(FG_PRIMARY);
        }
        mi.addActionListener(al);
        mi.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { mi.setBackground(BG_HOVER); }
            public void mouseExited(MouseEvent e)  { mi.setBackground(BG_MENU); }
        });
        return mi;
    }

    void styleCheckItem(JCheckBoxMenuItem cb) {
        cb.setForeground(FG_PRIMARY);
        cb.setBackground(BG_MENU);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cb.setBorder(new EmptyBorder(5, 18, 5, 40));
    }

    // ══════════════════════ TOOLBAR ══════════════════════
    JToolBar buildToolBar() {
        JToolBar tb = new JToolBar();
        tb.setFloatable(false);
        tb.setBackground(BG_TOOLBAR);
        tb.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_DIM));
        tb.setLayout(new FlowLayout(FlowLayout.LEFT, 2, 4));

        tb.add(toolBtn("✦ New",       ACCENT_CYAN,  e -> newTab()));
        tb.add(toolBtn("⊞ Open",      ACCENT_BLUE,  e -> openFileDialog()));
        tb.add(toolBtn("⊟ Save",      ACCENT_TEAL,  e -> saveCurrentTab()));
        tb.addSeparator(new Dimension(10, 0));
        tb.add(toolBtn("↩ Undo",      FG_SECONDARY, e -> undoCurrent()));
        tb.add(toolBtn("↪ Redo",      FG_SECONDARY, e -> redoCurrent()));
        tb.addSeparator(new Dimension(10, 0));
        tb.add(toolBtn("✂ Cut",       FG_SECONDARY, e -> editOp("cut")));
        tb.add(toolBtn("⎘ Copy",      FG_SECONDARY, e -> editOp("copy")));
        tb.add(toolBtn("⎗ Paste",     FG_SECONDARY, e -> editOp("paste")));
        tb.addSeparator(new Dimension(10, 0));
        tb.add(toolBtn("⌕ Find",      ACCENT_GOLD,  e -> showFind()));
        tb.add(toolBtn("⟳ Replace",   ACCENT_GOLD,  e -> showFindReplace()));
        tb.addSeparator(new Dimension(10, 0));
        tb.add(toolBtn("A+ Zoom+",    FG_SECONDARY, e -> zoom(10)));
        tb.add(toolBtn("A- Zoom-",    FG_SECONDARY, e -> zoom(-10)));
        tb.addSeparator(new Dimension(10, 0));
        tb.add(toolBtn("⚙ Settings",  ACCENT_PURP,  e -> showSettings()));

        // Zoom label
        JLabel zoomLbl = new JLabel() {
            public void paintComponent(Graphics g) {
                g.setColor(FG_MUTED);
                g.setFont(new Font("Monospaced", Font.PLAIN, 11));
                g.drawString("  " + zoomLevel + "%", 0, 13);
            }
        };
        zoomLbl.setPreferredSize(new Dimension(50, 24));
        tb.add(zoomLbl);

        return tb;
    }

    JButton toolBtn(String text, Color fg, ActionListener al) {
        JButton b = new JButton(text) {
            boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            }); }
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = hovered ? BG_HOVER : BG_TOOLBAR;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                if (hovered) {
                    g2.setColor(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 60));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                    g2.setColor(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 100));
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 6, 6);
                }
                g2.setColor(hovered ? fg : FG_SECONDARY);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        b.setPreferredSize(new Dimension(text.length() * 7 + 16, 28));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(al);
        return b;
    }

    // ══════════════════════ TAB PANE ══════════════════════
    JTabbedPane buildTabPane() {
        JTabbedPane tp = new JTabbedPane() {
            protected void paintComponent(Graphics g) {
                g.setColor(BG_DEEP);
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        tp.setBackground(BG_TAB);
        tp.setForeground(FG_PRIMARY);
        tp.setBorder(null);
        tp.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tp.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tp.addChangeListener(e -> updateStatusBar());
        UIManager.put("TabbedPane.selected",          BG_TAB_SEL);
        UIManager.put("TabbedPane.background",        BG_TAB);
        UIManager.put("TabbedPane.foreground",        FG_PRIMARY);
        UIManager.put("TabbedPane.tabAreaBackground", BG_PANEL);
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(0,0,0,0));
        UIManager.put("TabbedPane.tabInsets",         new Insets(6, 12, 6, 12));
        // Ctrl+Tab navigation
        tp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
          .put(KeyStroke.getKeyStroke("ctrl TAB"), "nextTab");
        tp.getActionMap().put("nextTab", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                int n = tp.getTabCount();
                if (n > 1) tp.setSelectedIndex((tp.getSelectedIndex()+1) % n);
            }
        });
        return tp;
    }

    // ══════════════════════ EDITOR PANEL ══════════════════════
    EditorPanel newTab() {
        String title = "Untitled " + tabCounter++;
        EditorPanel ep = new EditorPanel(this, title);
        int idx = tabPane.getTabCount();
        tabPane.addTab(title, ep);
        tabPane.setTabComponentAt(idx, buildTabHeader(title, ep));
        tabPane.setSelectedIndex(idx);
        ep.getEditor().requestFocusInWindow();
        return ep;
    }

    JPanel buildTabHeader(String title, EditorPanel ep) {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        header.setOpaque(false);

        JLabel lbl = new JLabel(title);
        lbl.setForeground(FG_PRIMARY);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JLabel dot = new JLabel("●") {
            { setVisible(false); }
        };
        dot.setForeground(ACCENT_GOLD);
        dot.setFont(new Font("SansSerif", Font.PLAIN, 8));
        ep.setModifiedIndicator(dot);

        JButton close = new JButton("✕") {
            boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            }); }
            protected void paintComponent(Graphics g) {
                if (hovered) {
                    g.setColor(ACCENT_RED);
                    ((Graphics2D)g).fillOval(1, 1, getWidth()-2, getHeight()-2);
                    g.setColor(Color.WHITE);
                } else {
                    g.setColor(FG_MUTED);
                }
                g.setFont(new Font("SansSerif", Font.PLAIN, 10));
                FontMetrics fm = g.getFontMetrics();
                g.drawString("✕", (getWidth()-fm.stringWidth("✕"))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        close.setPreferredSize(new Dimension(18, 18));
        close.setFocusPainted(false);
        close.setBorderPainted(false);
        close.setContentAreaFilled(false);
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.addActionListener(e -> closeTab(ep));

        header.add(dot);
        header.add(lbl);
        header.add(close);

        // Store label ref in EditorPanel
        ep.setTabLabel(lbl);
        return header;
    }

    // ══════════════════════ STATUS BAR ══════════════════════
    JPanel buildStatusBar() {
        JPanel sb = new JPanel(new BorderLayout(0,0));
        sb.setBackground(BG_STATUS);
        sb.setBorder(new MatteBorder(1, 0, 0, 0, BORDER_DIM));
        sb.setPreferredSize(new Dimension(0, 26));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        statusFile = statusLabel("  ✦ Ready", ACCENT_CYAN, true);
        statusPos  = statusLabel("  Ln 1, Col 1", FG_SECONDARY, false);
        statusWords= statusLabel("  Words: 0", FG_SECONDARY, false);
        left.add(statusFile);
        left.add(sep());
        left.add(statusPos);
        left.add(sep());
        left.add(statusWords);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        statusEnc      = statusLabel("UTF-8  ", FG_SECONDARY, false);
        statusPlatform = statusLabel(PLATFORM + "  ", ACCENT_TEAL, false);
        statusTime     = statusLabel("", FG_MUTED, false);
        right.add(statusEnc);
        right.add(sep());
        right.add(statusPlatform);
        right.add(sep());
        right.add(statusTime);

        sb.add(left,  BorderLayout.WEST);
        sb.add(right, BorderLayout.EAST);
        return sb;
    }

    JLabel statusLabel(String text, Color fg, boolean bold) {
        JLabel l = new JLabel(text);
        l.setForeground(fg);
        l.setFont(new Font("Monospaced", bold ? Font.BOLD : Font.PLAIN, 11));
        l.setBorder(new EmptyBorder(0, 4, 0, 4));
        return l;
    }

    JLabel sep() {
        JLabel s = new JLabel("│");
        s.setForeground(BORDER_DIM);
        s.setFont(new Font("Monospaced", Font.PLAIN, 14));
        return s;
    }

    // ══════════════════════ STATUS UPDATE ══════════════════════
    void updateStatusBar() {
        EditorPanel ep = getCurrentEditor();
        if (ep == null) return;
        JTextArea ta = ep.getEditor();
        String text   = ta.getText();
        int    caret  = ta.getCaretPosition();
        int    line   = 1, col = 1;
        try {
            line = ta.getLineOfOffset(caret) + 1;
            col  = caret - ta.getLineStartOffset(line - 1) + 1;
        } catch (BadLocationException ignored) {}
        int words = text.trim().isEmpty() ? 0 : text.trim().split("\\s+").length;
        int chars = text.length();
        String fname = ep.getFilePath() != null
                ? new File(ep.getFilePath()).getName()
                : ep.getTitle();
        statusFile.setText("  ✦ " + fname);
        statusPos.setText("  Ln " + line + ", Col " + col + "  |  Chars: " + chars);
        statusWords.setText("  Words: " + words);
        statusEnc.setText(ep.getEncoding() + "  ");
    }

    // ══════════════════════ TAB OPERATIONS ══════════════════════
    EditorPanel getCurrentEditor() {
        int i = tabPane.getSelectedIndex();
        if (i < 0) return null;
        Component c = tabPane.getComponentAt(i);
        return c instanceof EditorPanel ? (EditorPanel) c : null;
    }

    void closeTab(EditorPanel ep) {
        int idx = tabPane.indexOfComponent(ep);
        if (idx < 0) return;
        if (ep.isModified()) {
            int r = JOptionPane.showConfirmDialog(this,
                    "<html><body style='background:#121420;color:#dce6ff;font-family:SansSerif;padding:10px'>" +
                    "Save changes to <b>" + ep.getTitle() + "</b>?</body></html>",
                    "Unsaved Changes",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (r == JOptionPane.CANCEL_OPTION || r == JOptionPane.CLOSED_OPTION) return;
            if (r == JOptionPane.YES_OPTION) { saveTab(ep); }
        }
        tabPane.remove(idx);
        if (tabPane.getTabCount() == 0) newTab();
    }

    void closeCurrentTab() {
        EditorPanel ep = getCurrentEditor();
        if (ep != null) closeTab(ep);
    }

    void closeAllTabs() {
        for (int i = tabPane.getTabCount()-1; i >= 0; i--) {
            Component c = tabPane.getComponentAt(i);
            if (c instanceof EditorPanel) closeTab((EditorPanel) c);
        }
    }

    void saveAllTabs() {
        for (int i = 0; i < tabPane.getTabCount(); i++) {
            Component c = tabPane.getComponentAt(i);
            if (c instanceof EditorPanel) saveTab((EditorPanel) c);
        }
    }

    // ══════════════════════ FILE OPERATIONS ══════════════════════
    void openFileDialog() {
        JFileChooser fc = styledFileChooser();
        fc.addChoosableFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        fc.addChoosableFileFilter(new FileNameExtensionFilter("Java Files (*.java)", "java"));
        fc.addChoosableFileFilter(new FileNameExtensionFilter("All Files", "*"));
        fc.setMultiSelectionEnabled(true);
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            for (File f : fc.getSelectedFiles()) openFile(f);
        }
    }

    void openFile(File f) {
        // Check if already open
        for (int i = 0; i < tabPane.getTabCount(); i++) {
            Component c = tabPane.getComponentAt(i);
            if (c instanceof EditorPanel) {
                EditorPanel ep = (EditorPanel) c;
                if (f.getAbsolutePath().equals(ep.getFilePath())) {
                    tabPane.setSelectedIndex(i);
                    return;
                }
            }
        }
        try {
            String content = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
            EditorPanel ep = newTab();
            ep.getEditor().setText(content);
            ep.getEditor().setCaretPosition(0);
            ep.setFilePath(f.getAbsolutePath());
            ep.setTitle(f.getName());
            ep.setModified(false);
            updateTabTitle(ep);
            addRecentFile(f.getAbsolutePath());
            updateStatusBar();
        } catch (IOException ex) {
            showError("Cannot open file:\n" + ex.getMessage());
        }
    }

    void saveCurrentTab() { saveTab(getCurrentEditor()); }

    void saveTab(EditorPanel ep) {
        if (ep == null) return;
        if (ep.getFilePath() == null) { saveAsTab(ep); return; }
        try {
            Files.write(Paths.get(ep.getFilePath()), ep.getEditor().getText()
                    .getBytes(Charset.forName(ep.getEncoding())));
            ep.setModified(false);
            updateTabTitle(ep);
            statusFile.setText("  ✦ Saved — " + new File(ep.getFilePath()).getName());
        } catch (IOException ex) {
            showError("Save failed:\n" + ex.getMessage());
        }
    }

    void saveAsCurrentTab() { saveAsTab(getCurrentEditor()); }

    void saveAsTab(EditorPanel ep) {
        if (ep == null) return;
        JFileChooser fc = styledFileChooser();
        fc.addChoosableFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        if (ep.getFilePath() != null) fc.setSelectedFile(new File(ep.getFilePath()));
        else fc.setSelectedFile(new File(ep.getTitle() + ".txt"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            if (!f.getName().contains(".")) f = new File(f.getAbsolutePath() + ".txt");
            ep.setFilePath(f.getAbsolutePath());
            ep.setTitle(f.getName());
            saveTab(ep);
            addRecentFile(f.getAbsolutePath());
        }
    }

    void updateTabTitle(EditorPanel ep) {
        int idx = tabPane.indexOfComponent(ep);
        if (idx < 0) return;
        String t = ep.getTitle() + (ep.isModified() ? " ●" : "");
        tabPane.setTitleAt(idx, t);
        Component tc = tabPane.getTabComponentAt(idx);
        if (tc instanceof JPanel) {
            for (Component c : ((JPanel)tc).getComponents()) {
                if (c instanceof JLabel && !(c instanceof JLabel && "●".equals(((JLabel)c).getText()))) {
                    JLabel lbl = (JLabel) c;
                    if (!lbl.getText().equals("✕")) lbl.setText(ep.getTitle());
                }
            }
        }
    }

    JFileChooser styledFileChooser() {
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        return fc;
    }

    // ══════════════════════ EDIT OPERATIONS ══════════════════════
    void undoCurrent() { EditorPanel ep = getCurrentEditor(); if (ep!=null) ep.undo(); }
    void redoCurrent() { EditorPanel ep = getCurrentEditor(); if (ep!=null) ep.redo(); }

    void editOp(String op) {
        EditorPanel ep = getCurrentEditor();
        if (ep == null) return;
        switch (op) {
            case "cut":       ep.getEditor().cut();       break;
            case "copy":      ep.getEditor().copy();      break;
            case "paste":     ep.getEditor().paste();     break;
            case "selectAll": ep.getEditor().selectAll(); break;
        }
    }

    void duplicateLine() {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        JTextArea ta = ep.getEditor();
        try {
            int line = ta.getLineOfOffset(ta.getCaretPosition());
            int start = ta.getLineStartOffset(line);
            int end   = ta.getLineEndOffset(line);
            String lineText = ta.getText(start, end - start);
            ta.insert("\n" + lineText.replaceAll("\n",""), end);
        } catch (BadLocationException ignored) {}
    }

    void deleteLine() {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        JTextArea ta = ep.getEditor();
        try {
            int line  = ta.getLineOfOffset(ta.getCaretPosition());
            int start = ta.getLineStartOffset(line);
            int end   = ta.getLineEndOffset(line);
            if (end < ta.getDocument().getLength()) end++;
            ta.getDocument().remove(start, end - start);
        } catch (BadLocationException ignored) {}
    }

    void commentLine() {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        JTextArea ta = ep.getEditor();
        try {
            int line  = ta.getLineOfOffset(ta.getCaretPosition());
            int start = ta.getLineStartOffset(line);
            int end   = ta.getLineEndOffset(line);
            String txt = ta.getText(start, end - start);
            if (txt.startsWith("// ")) ta.replaceRange(txt.substring(3), start, end);
            else                        ta.insert("// ", start);
        } catch (BadLocationException ignored) {}
    }

    void changeCase(boolean upper) {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        JTextArea ta = ep.getEditor();
        String sel = ta.getSelectedText();
        if (sel != null) ta.replaceSelection(upper ? sel.toUpperCase() : sel.toLowerCase());
    }

    void insertDateTime() {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        String dt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        ep.getEditor().insert(dt, ep.getEditor().getCaretPosition());
    }

    // ══════════════════════ FORMATTING ══════════════════════
    void indentLines(boolean indent) {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        JTextArea ta = ep.getEditor();
        try {
            int selStart = ta.getSelectionStart();
            int selEnd   = ta.getSelectionEnd();
            int lineS = ta.getLineOfOffset(selStart);
            int lineE = ta.getLineOfOffset(selEnd);
            StringBuilder sb = new StringBuilder();
            for (int i = lineS; i <= lineE; i++) {
                int ls = ta.getLineStartOffset(i);
                int le = ta.getLineEndOffset(i);
                String line = ta.getText(ls, le - ls);
                sb.append(indent ? "    " + line : (line.startsWith("    ") ? line.substring(4) : line));
            }
            ta.replaceRange(sb.toString(), ta.getLineStartOffset(lineS), ta.getLineEndOffset(lineE));
        } catch (BadLocationException ignored) {}
    }

    void sortLines(boolean asc) {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        JTextArea ta = ep.getEditor();
        String[] lines = ta.getText().split("\n");
        Arrays.sort(lines, asc ? Comparator.naturalOrder() : Comparator.reverseOrder());
        ta.setText(String.join("\n", lines));
    }

    void removeDuplicates() {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        JTextArea ta = ep.getEditor();
        String[] lines = ta.getText().split("\n");
        LinkedHashSet<String> unique = new LinkedHashSet<>(Arrays.asList(lines));
        ta.setText(String.join("\n", unique));
    }

    void trimWhitespace() {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        JTextArea ta = ep.getEditor();
        String[] lines = ta.getText().split("\n");
        StringBuilder sb = new StringBuilder();
        for (String l : lines) sb.append(l.stripTrailing()).append("\n");
        ta.setText(sb.toString().stripTrailing());
    }

    void setEncoding(String enc) {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        ep.setEncoding(enc);
        statusEnc.setText(enc + "  ");
    }

    // ══════════════════════ VIEW ══════════════════════
    void toggleWordWrap() {
        wordWrap = !wordWrap;
        PREFS.putBoolean("word.wrap", wordWrap);
        for (int i = 0; i < tabPane.getTabCount(); i++) {
            Component c = tabPane.getComponentAt(i);
            if (c instanceof EditorPanel) ((EditorPanel)c).setWordWrap(wordWrap);
        }
    }

    void toggleLineNumbers() {
        showLineNumbers = !showLineNumbers;
        PREFS.putBoolean("show.linenums", showLineNumbers);
        for (int i = 0; i < tabPane.getTabCount(); i++) {
            Component c = tabPane.getComponentAt(i);
            if (c instanceof EditorPanel) ((EditorPanel)c).setLineNumbersVisible(showLineNumbers);
        }
    }

    void zoom(int delta) {
        zoomLevel = Math.max(50, Math.min(300, zoomLevel + delta));
        PREFS.putInt("zoom", zoomLevel);
        applyZoom();
    }

    void applyZoom() {
        int sz = (int)(currentFontSize * zoomLevel / 100.0);
        for (int i = 0; i < tabPane.getTabCount(); i++) {
            Component c = tabPane.getComponentAt(i);
            if (c instanceof EditorPanel)
                ((EditorPanel)c).getEditor().setFont(new Font(currentFont, Font.PLAIN, sz));
        }
        toolBar.repaint();
    }

    void toggleFocusMode() {
        menuBar.setVisible(!menuBar.isVisible());
        toolBar.setVisible(!toolBar.isVisible());
        statusBar.setVisible(!statusBar.isVisible());
    }

    void gotoLine() {
        String input = JOptionPane.showInputDialog(this, "Go to line:", "Go to Line", JOptionPane.PLAIN_MESSAGE);
        if (input == null) return;
        try {
            int line = Integer.parseInt(input.trim()) - 1;
            EditorPanel ep = getCurrentEditor(); if (ep == null) return;
            JTextArea ta = ep.getEditor();
            if (line < 0 || line >= ta.getLineCount()) return;
            int offset = ta.getLineStartOffset(line);
            ta.setCaretPosition(offset);
            ta.requestFocusInWindow();
        } catch (Exception ignored) {}
    }

    // ══════════════════════ FIND & REPLACE ══════════════════════
    void showFind() {
        if (findReplaceDialog == null) findReplaceDialog = new FindReplaceDialog(this);
        findReplaceDialog.showFindOnly();
    }

    void showFindReplace() {
        if (findReplaceDialog == null) findReplaceDialog = new FindReplaceDialog(this);
        findReplaceDialog.showFull();
    }

    // ══════════════════════ TOOLS ══════════════════════
    void showWordCount() {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        String text = ep.getEditor().getText();
        int words = text.trim().isEmpty() ? 0 : text.trim().split("\\s+").length;
        int chars = text.length();
        int charsNoSpace = text.replaceAll("\\s","").length();
        int lines = text.split("\n",-1).length;
        int paras = text.trim().isEmpty() ? 0 : text.trim().split("\\n\\s*\\n").length;
        showInfo("Word Count",
                "<table style='font-family:Monospaced;color:#dce6ff;font-size:13px;border-spacing:6px'>" +
                "<tr><td style='color:#00d2ff'>Words</td><td>" + words + "</td></tr>" +
                "<tr><td style='color:#00d2ff'>Characters</td><td>" + chars + "</td></tr>" +
                "<tr><td style='color:#00d2ff'>Chars (no space)</td><td>" + charsNoSpace + "</td></tr>" +
                "<tr><td style='color:#00d2ff'>Lines</td><td>" + lines + "</td></tr>" +
                "<tr><td style='color:#00d2ff'>Paragraphs</td><td>" + paras + "</td></tr>" +
                "</table>");
    }

    void hashText() {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(ep.getEditor().getText().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            showInfo("MD5 Hash", "<span style='font-family:Monospaced;color:#00e6b4;font-size:13px'>" + hex + "</span>");
        } catch (Exception ex) { showError("Hash error: " + ex.getMessage()); }
    }

    void showCharMap() {
        JDialog dlg = styledDialog("Character Map", 700, 450);
        JPanel grid = new JPanel(new GridLayout(0, 16, 2, 2));
        grid.setBackground(BG_DIALOG);
        JScrollPane sp = new JScrollPane(grid);
        sp.getViewport().setBackground(BG_DIALOG);
        sp.setBorder(BorderFactory.createEmptyBorder());
        styleScrollPane(sp);
        for (int i = 32; i < 1200; i++) {
            char ch = (char) i;
            JButton btn = new JButton(String.valueOf(ch));
            btn.setBackground(BG_INPUT);
            btn.setForeground(FG_PRIMARY);
            btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
            btn.setBorder(new LineBorder(BORDER_DIM, 1));
            btn.setFocusPainted(false);
            btn.setToolTipText("U+" + String.format("%04X", i) + " (" + i + ")");
            btn.addActionListener(e -> {
                EditorPanel ep = getCurrentEditor();
                if (ep != null) ep.getEditor().insert(String.valueOf(ch), ep.getEditor().getCaretPosition());
            });
            grid.add(btn);
        }
        dlg.add(sp, BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    void showSettings() {
        if (settingsDialog == null) settingsDialog = new SettingsDialog(this);
        settingsDialog.show();
    }

    void showFontDialog() {
        FontDialog fd = new FontDialog(this);
        fd.show();
    }

    void showShortcuts() {
        showInfo("Keyboard Shortcuts",
                "<table style='font-family:Monospaced;color:#dce6ff;font-size:12px;border-spacing:4px'>" +
                "<tr><td style='color:#00d2ff'>Ctrl+N</td><td>New Tab</td><td>&nbsp;&nbsp;</td>" +
                    "<td style='color:#00d2ff'>Ctrl+O</td><td>Open File</td></tr>" +
                "<tr><td style='color:#00d2ff'>Ctrl+S</td><td>Save</td><td></td>" +
                    "<td style='color:#00d2ff'>Ctrl+Shift+S</td><td>Save As</td></tr>" +
                "<tr><td style='color:#00d2ff'>Ctrl+W</td><td>Close Tab</td><td></td>" +
                    "<td style='color:#00d2ff'>Ctrl+Tab</td><td>Next Tab</td></tr>" +
                "<tr><td style='color:#00d2ff'>Ctrl+Z</td><td>Undo</td><td></td>" +
                    "<td style='color:#00d2ff'>Ctrl+Y</td><td>Redo</td></tr>" +
                "<tr><td style='color:#00d2ff'>Ctrl+F</td><td>Find</td><td></td>" +
                    "<td style='color:#00d2ff'>Ctrl+H</td><td>Find & Replace</td></tr>" +
                "<tr><td style='color:#00d2ff'>Ctrl+G</td><td>Go to Line</td><td></td>" +
                    "<td style='color:#00d2ff'>Ctrl+D</td><td>Duplicate Line</td></tr>" +
                "<tr><td style='color:#00d2ff'>Ctrl+=</td><td>Zoom In</td><td></td>" +
                    "<td style='color:#00d2ff'>Ctrl+-</td><td>Zoom Out</td></tr>" +
                "<tr><td style='color:#00d2ff'>F5</td><td>Insert Date/Time</td><td></td>" +
                    "<td style='color:#00d2ff'>F11</td><td>Focus Mode</td></tr>" +
                "<tr><td style='color:#00d2ff'>Ctrl+U</td><td>UPPERCASE</td><td></td>" +
                    "<td style='color:#00d2ff'>Ctrl+L</td><td>lowercase</td></tr>" +
                "</table>");
    }

    void showAbout() {
        JDialog dlg = styledDialog("About SOUL_PAD", 520, 400);
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(BG_DIALOG);
        content.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Logo / ASCII
        JLabel logo = new JLabel("<html><center>" +
                "<span style='font-size:32px;color:#00d2ff;font-family:Monospaced'>⬡ SOUL_PAD ⬡</span><br>" +
                "<span style='font-size:12px;color:#8296be'>Version " + VERSION + " — " + PLATFORM + "</span>" +
                "</center></html>", SwingConstants.CENTER);
        content.add(logo, BorderLayout.NORTH);

        JLabel info = new JLabel("<html><center>" +
                "<table style='font-family:SansSerif;font-size:13px;color:#dce6ff;border-spacing:8px;'>" +
                "<tr><td style='color:#00d2ff;text-align:right'>Company</td><td>: " + COMPANY + "</td></tr>" +
                "<tr><td style='color:#00d2ff;text-align:right'>Developer</td><td>: " + DEVELOPER + "</td></tr>" +
                "<tr><td style='color:#00d2ff;text-align:right'>Instagram</td><td>: @" + INSTAGRAM + "</td></tr>" +
                "<tr><td style='color:#00d2ff;text-align:right'>Telegram</td><td>: @" + TELEGRAM + "</td></tr>" +
                "<tr><td style='color:#00d2ff;text-align:right'>WhatsApp</td><td>: +" + WHATSAPP + "</td></tr>" +
                "<tr><td style='color:#00d2ff;text-align:right'>Platform</td><td>: " + PLATFORM + " — " + System.getProperty("os.version","") + "</td></tr>" +
                "<tr><td style='color:#00d2ff;text-align:right'>Java</td><td>: " + System.getProperty("java.version") + "</td></tr>" +
                "</table>" +
                "<br><span style='color:#3c5080;font-size:11px'>Built with Core Java — No external dependencies</span>" +
                "</center></html>", SwingConstants.CENTER);
        content.add(info, BorderLayout.CENTER);

        JButton ok = glowButton("  Close  ", ACCENT_CYAN);
        ok.addActionListener(e -> dlg.dispose());
        JPanel btnP = new JPanel(); btnP.setBackground(BG_DIALOG);
        btnP.add(ok);
        content.add(btnP, BorderLayout.SOUTH);

        dlg.add(content);
        dlg.setVisible(true);
    }

    // ══════════════════════ RECENT FILES ══════════════════════
    void addRecentFile(String path) {
        recentFiles.remove(path);
        recentFiles.add(0, path);
        if (recentFiles.size() > 15) recentFiles = recentFiles.subList(0, 15);
        saveRecentFiles();
        refreshRecentMenu();
    }

    void refreshRecentMenu() {
        if (recentMenu == null) return;
        recentMenu.removeAll();
        if (recentFiles.isEmpty()) {
            JMenuItem none = menuItem("(No recent files)", null, e -> {});
            none.setEnabled(false);
            recentMenu.add(none);
            return;
        }
        for (String path : recentFiles) {
            File f = new File(path);
            JMenuItem mi = menuItem(f.getName() + "  — " + f.getParent(), null, e -> openFile(f));
            mi.setToolTipText(path);
            recentMenu.add(mi);
        }
        recentMenu.addSeparator();
        recentMenu.add(menuItem("Clear Recent", null, e -> { recentFiles.clear(); saveRecentFiles(); refreshRecentMenu(); }));
    }

    @SuppressWarnings("unchecked")
    void loadRecentFiles() {
        try {
            String s = PREFS.get("recent.files", "");
            if (!s.isEmpty()) {
                for (String p : s.split("\n")) if (!p.isBlank()) recentFiles.add(p);
            }
        } catch (Exception ignored) {}
    }

    void saveRecentFiles() {
        PREFS.put("recent.files", String.join("\n", recentFiles));
    }

    // ══════════════════════ DRAG & DROP ══════════════════════
    void setupDragDrop() {
        new DropTarget(this, DnDConstants.ACTION_COPY, new DropTargetAdapter() {
            public void drop(DropTargetDropEvent e) {
                try {
                    e.acceptDrop(DnDConstants.ACTION_COPY);
                    List<File> files = (List<File>) e.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);
                    for (File f : files) openFile(f);
                } catch (Exception ignored) {}
            }
        });
    }

    // ══════════════════════ AUTO-SAVE ══════════════════════
    void setupAutoSave() {
        autoSaveTimer = new Timer("AutoSave", true);
    }

    void toggleAutoSave(boolean enabled) {
        autoSaveEnabled = enabled;
        if (enabled) {
            autoSaveTimer.scheduleAtFixedRate(new TimerTask() {
                public void run() {
                    SwingUtilities.invokeLater(() -> saveAllTabs());
                }
            }, 30000, 30000);
        } else {
            autoSaveTimer.cancel();
            autoSaveTimer = new Timer("AutoSave", true);
        }
    }

    // ══════════════════════ CLOCK ══════════════════════
    void startClockTimer() {
        clockTimer = new Timer("Clock", true);
        clockTimer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    String t = new SimpleDateFormat("HH:mm:ss").format(new Date());
                    statusTime.setText("  ⏱ " + t + "  ");
                });
            }
        }, 0, 1000);
    }

    // ══════════════════════ MISC ══════════════════════
    void printCurrentTab() {
        EditorPanel ep = getCurrentEditor(); if (ep == null) return;
        try { ep.getEditor().print(); } catch (Exception ex) { showError("Print error: " + ex.getMessage()); }
    }

    void launchNewWindow() {
        SwingUtilities.invokeLater(() -> {
            SoulPad w = new SoulPad();
            w.setVisible(true);
        });
    }

    void exitApp() {
        for (int i = 0; i < tabPane.getTabCount(); i++) {
            Component c = tabPane.getComponentAt(i);
            if (c instanceof EditorPanel && ((EditorPanel)c).isModified()) {
                int r = JOptionPane.showConfirmDialog(this,
                        "You have unsaved changes. Exit anyway?",
                        "Unsaved Changes", JOptionPane.YES_NO_OPTION);
                if (r != JOptionPane.YES_OPTION) return;
                break;
            }
        }
        PREFS.putInt("zoom", zoomLevel);
        clockTimer.cancel();
        System.exit(0);
    }

    void showInfo(String title, String html) {
        JDialog dlg = styledDialog(title, 520, 360);
        JLabel lbl = new JLabel("<html><body style='background:#121420;padding:20px'>" + html + "</body></html>");
        lbl.setBorder(new EmptyBorder(20, 30, 20, 30));
        JScrollPane sp = new JScrollPane(lbl);
        sp.setBorder(null);
        sp.getViewport().setBackground(BG_DIALOG);
        styleScrollPane(sp);
        dlg.add(sp, BorderLayout.CENTER);
        JButton ok = glowButton("  Close  ", ACCENT_CYAN);
        ok.addActionListener(e -> dlg.dispose());
        JPanel p = new JPanel(); p.setBackground(BG_DIALOG); p.setBorder(new EmptyBorder(8, 0, 12, 0));
        p.add(ok);
        dlg.add(p, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    JDialog styledDialog(String title, int w, int h) {
        JDialog dlg = new JDialog(this, title, true);
        dlg.setSize(w, h);
        dlg.setLocationRelativeTo(this);
        dlg.setBackground(BG_DIALOG);
        dlg.getContentPane().setBackground(BG_DIALOG);
        dlg.getContentPane().setLayout(new BorderLayout());
        return dlg;
    }

    JButton glowButton(String text, Color accent) {
        JButton b = new JButton(text) {
            boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            }); }
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = hovered
                    ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40)
                    : new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 15);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), hovered ? 200 : 120));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 10, 10);
                g2.setColor(hovered ? accent : new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 200));
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        b.setPreferredSize(new Dimension(Math.max(100, text.length()*9+20), 36));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setContentAreaFilled(false); b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    JTextField styledField(String text) {
        JTextField f = new JTextField(text, 22);
        f.setBackground(BG_INPUT);
        f.setForeground(FG_PRIMARY);
        f.setCaretColor(FG_CURSOR);
        f.setFont(new Font("Monospaced", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_DIM, 1),
                new EmptyBorder(4, 8, 4, 8)));
        f.setSelectionColor(SEL_COLOR);
        return f;
    }

    void styleScrollPane(JScrollPane sp) {
        sp.getVerticalScrollBar().setBackground(BG_SCROLLBAR);
        sp.getHorizontalScrollBar().setBackground(BG_SCROLLBAR);
        sp.getVerticalScrollBar().setUI(new SoulScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new SoulScrollBarUI());
    }

    Image createAppIcon() {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(64, 64, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        // Use java.awt.image.BufferedImage
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(BG_DEEP);
        g2.fillRoundRect(0, 0, 64, 64, 14, 14);
        g2.setColor(ACCENT_CYAN);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRoundRect(2, 2, 60, 60, 12, 12);
        g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        g2.setColor(ACCENT_CYAN);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("SP", (64-fm.stringWidth("SP"))/2, 40);
        g2.dispose();
        return img;
    }

    // ══════════════════════ GLOBAL THEME ══════════════════════
    static void applyGlobalTheme() {
        UIManager.put("Panel.background",               BG_PANEL);
        UIManager.put("OptionPane.background",          BG_DIALOG);
        UIManager.put("OptionPane.messageForeground",   FG_PRIMARY);
        UIManager.put("Button.background",              BG_HOVER);
        UIManager.put("Button.foreground",              FG_PRIMARY);
        UIManager.put("TextField.background",           BG_INPUT);
        UIManager.put("TextField.foreground",           FG_PRIMARY);
        UIManager.put("TextField.caretForeground",      FG_CURSOR);
        UIManager.put("TextArea.background",            BG_EDITOR);
        UIManager.put("TextArea.foreground",            FG_PRIMARY);
        UIManager.put("TextArea.caretForeground",       FG_CURSOR);
        UIManager.put("ScrollPane.background",          BG_EDITOR);
        UIManager.put("ScrollBar.background",           BG_SCROLLBAR);
        UIManager.put("CheckBox.background",            BG_MENU);
        UIManager.put("CheckBox.foreground",            FG_PRIMARY);
        UIManager.put("Label.foreground",               FG_PRIMARY);
        UIManager.put("ComboBox.background",            BG_INPUT);
        UIManager.put("ComboBox.foreground",            FG_PRIMARY);
        UIManager.put("Spinner.background",             BG_INPUT);
        UIManager.put("Spinner.foreground",             FG_PRIMARY);
        UIManager.put("FileChooser.background",         BG_DIALOG);
        UIManager.put("ToolTip.background",             BG_HOVER);
        UIManager.put("ToolTip.foreground",             ACCENT_CYAN);
        UIManager.put("ToolTip.border",                 new LineBorder(ACCENT_CYAN, 1));
        UIManager.put("PopupMenu.background",           BG_MENU);
        UIManager.put("PopupMenu.border",               new LineBorder(BORDER_DIM, 1));
        UIManager.put("MenuItem.background",            BG_MENU);
        UIManager.put("MenuItem.foreground",            FG_PRIMARY);
        UIManager.put("MenuItem.selectionBackground",   BG_HOVER);
        UIManager.put("MenuItem.selectionForeground",   ACCENT_CYAN);
        UIManager.put("Menu.background",                BG_MENU);
        UIManager.put("Menu.foreground",                FG_PRIMARY);
        UIManager.put("Menu.selectionBackground",       BG_HOVER);
        UIManager.put("Menu.selectionForeground",       ACCENT_CYAN);
        UIManager.put("MenuBar.background",             BG_MENU);
        UIManager.put("MenuBar.foreground",             FG_PRIMARY);
        UIManager.put("Separator.background",           BORDER_DIM);
        UIManager.put("Separator.foreground",           BORDER_DIM);
        UIManager.put("Dialog.background",              BG_DIALOG);
        UIManager.put("OptionPane.background",          BG_DIALOG);
    }

    // ══════════════════════════════════════════════════════════
    //                   INNER CLASSES
    // ══════════════════════════════════════════════════════════

    // ══════════════════════ EDITOR PANEL ══════════════════════
    static class EditorPanel extends JPanel {
        private JTextArea    editor;
        private LineNumberPanel lineNumbers;
        private JScrollPane  scrollPane;
        private UndoManager  undoManager = new UndoManager();
        private String       filePath;
        private String       title;
        private boolean      modified = false;
        private String       encoding = "UTF-8";
        private JLabel       tabLabel;
        private JLabel       modDot;
        private SoulPad      parent;

        EditorPanel(SoulPad parent, String title) {
            this.parent = parent;
            this.title  = title;
            setLayout(new BorderLayout(0,0));
            setBackground(BG_EDITOR);
            buildEditor();
        }

        void buildEditor() {
            editor = new JTextArea() {
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(BG_EDITOR);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    // Highlight current line
                    try {
                        Rectangle r = modelToView(getCaretPosition());
                        if (r != null) {
                            g2.setColor(new Color(0, 120, 180, 18));
                            g2.fillRect(0, r.y, getWidth(), r.height);
                        }
                    } catch (Exception ignored) {}
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            editor.setBackground(new Color(0,0,0,0));
            editor.setForeground(FG_PRIMARY);
            editor.setCaretColor(FG_CURSOR);
            editor.setSelectionColor(SEL_COLOR);
            editor.setSelectedTextColor(FG_PRIMARY);
            editor.setFont(new Font(parent.currentFont, Font.PLAIN,
                    (int)(parent.currentFontSize * parent.zoomLevel / 100.0)));
            editor.setTabSize(4);
            editor.setLineWrap(parent.wordWrap);
            editor.setWrapStyleWord(parent.wordWrap);
            editor.setOpaque(false);
            editor.setBorder(new EmptyBorder(8, 12, 8, 12));
            editor.setMargin(new Insets(8, 4, 8, 4));
            // Undo
            editor.getDocument().addUndoableEditListener(e -> undoManager.addEdit(e.getEdit()));
            // Modified tracking
            editor.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e)  { setModified(true); parent.updateStatusBar(); }
                public void removeUpdate(DocumentEvent e)  { setModified(true); parent.updateStatusBar(); }
                public void changedUpdate(DocumentEvent e) { parent.updateStatusBar(); }
            });
            // Caret tracking
            editor.addCaretListener(e -> parent.updateStatusBar());
            // Smart tab
            editor.getInputMap().put(KeyStroke.getKeyStroke("TAB"), "smartTab");
            editor.getActionMap().put("smartTab", new AbstractAction() {
                public void actionPerformed(ActionEvent e) {
                    if (editor.getSelectedText() != null) {
                        parent.indentLines(true);
                    } else {
                        editor.insert("    ", editor.getCaretPosition());
                    }
                }
            });

            lineNumbers = new LineNumberPanel(editor);
            lineNumbers.setVisible(parent.showLineNumbers);

            scrollPane = new JScrollPane(editor);
            scrollPane.setBackground(BG_EDITOR);
            scrollPane.getViewport().setBackground(BG_EDITOR);
            scrollPane.setBorder(null);
            scrollPane.setRowHeaderView(lineNumbers);
            parent.styleScrollPane(scrollPane);

            add(scrollPane, BorderLayout.CENTER);
        }

        JTextArea getEditor()       { return editor; }
        String    getFilePath()     { return filePath; }
        String    getTitle()        { return title; }
        boolean   isModified()      { return modified; }
        String    getEncoding()     { return encoding; }

        void setFilePath(String p)  { this.filePath = p; }
        void setTitle(String t)     { this.title = t; if (tabLabel != null) tabLabel.setText(t); }
        void setEncoding(String e)  { this.encoding = e; }
        void setTabLabel(JLabel l)  { this.tabLabel = l; }
        void setModifiedIndicator(JLabel d) { this.modDot = d; }

        void setModified(boolean m) {
            this.modified = m;
            if (modDot != null) modDot.setVisible(m);
        }

        void setWordWrap(boolean wrap) {
            editor.setLineWrap(wrap);
            editor.setWrapStyleWord(wrap);
        }

        void setLineNumbersVisible(boolean v) {
            lineNumbers.setVisible(v);
            scrollPane.setRowHeaderView(v ? lineNumbers : null);
        }

        void undo() {
            if (undoManager.canUndo()) { undoManager.undo(); }
        }
        void redo() {
            if (undoManager.canRedo()) { undoManager.redo(); }
        }
    }

    // ══════════════════════ LINE NUMBER PANEL ══════════════════════
    static class LineNumberPanel extends JPanel implements DocumentListener, CaretListener {
        private JTextArea editor;
        private int       currentLine = 0;
        static final int  WIDTH = 52;

        LineNumberPanel(JTextArea editor) {
            this.editor = editor;
            setPreferredSize(new Dimension(WIDTH, 0));
            setBackground(BG_LNUM);
            editor.getDocument().addDocumentListener(this);
            editor.addCaretListener(this);
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG_LNUM);
            g2.fillRect(0, 0, getWidth(), getHeight());
            // Right border with glow
            g2.setColor(new Color(0, 150, 200, 40));
            g2.fillRect(getWidth()-2, 0, 2, getHeight());
            g2.setColor(BORDER_DIM);
            g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());

            FontMetrics fm = g2.getFontMetrics(editor.getFont());
            int lineHeight = fm.getHeight();
            Rectangle clip = g.getClipBounds();

            int startLine = Math.max(0, clip.y / lineHeight);
            int endLine   = Math.min(editor.getLineCount() - 1, (clip.y + clip.height) / lineHeight + 1);

            try {
                currentLine = editor.getLineOfOffset(editor.getCaretPosition());
            } catch (BadLocationException e) { currentLine = 0; }

            g2.setFont(new Font("Monospaced", Font.PLAIN, editor.getFont().getSize() - 1));
            fm = g2.getFontMetrics();

            for (int i = startLine; i <= endLine; i++) {
                int y = i * lineHeight + fm.getAscent() + editor.getInsets().top;
                boolean isCurrent = (i == currentLine);

                if (isCurrent) {
                    g2.setColor(new Color(0, 150, 220, 30));
                    g2.fillRect(0, i * lineHeight, getWidth() - 2, lineHeight);
                    g2.setColor(FG_LNUM_CUR);
                } else {
                    g2.setColor(FG_LNUM);
                }
                String num = String.valueOf(i + 1);
                g2.drawString(num, getWidth() - fm.stringWidth(num) - 8, y);
            }
            g2.dispose();
        }

        public void insertUpdate(DocumentEvent e)  { repaint(); }
        public void removeUpdate(DocumentEvent e)  { repaint(); }
        public void changedUpdate(DocumentEvent e) { repaint(); }
        public void caretUpdate(CaretEvent e)      { repaint(); }
    }

    // ══════════════════════ FIND & REPLACE DIALOG ══════════════════════
    class FindReplaceDialog extends JDialog {
        private JTextField  findField, replaceField;
        private JCheckBox   cbCase, cbWhole, cbRegex, cbWrap;
        private JPanel      replacePanel;
        private JLabel      resultLabel;

        FindReplaceDialog(Frame parent) {
            super(parent, "Find & Replace", false);
            setSize(560, 300);
            setLocationRelativeTo(parent);
            setBackground(BG_DIALOG);
            getContentPane().setBackground(BG_DIALOG);
            buildUI();
        }

        void buildUI() {
            JPanel main = new JPanel(new BorderLayout(0, 10));
            main.setBackground(BG_DIALOG);
            main.setBorder(new EmptyBorder(20, 24, 20, 24));

            // Fields
            JPanel fields = new JPanel(new GridLayout(2, 1, 0, 8));
            fields.setOpaque(false);

            JPanel fr = fieldRow("Find:", findField = styledField(""));
            replacePanel = fieldRow("Replace:", replaceField = styledField(""));
            fields.add(fr);
            fields.add(replacePanel);
            main.add(fields, BorderLayout.NORTH);

            // Options
            JPanel opts = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
            opts.setOpaque(false);
            cbCase  = checkBox("Match Case");
            cbWhole = checkBox("Whole Word");
            cbRegex = checkBox("Regex");
            cbWrap  = checkBox("Wrap");
            cbWrap.setSelected(true);
            opts.add(cbCase); opts.add(cbWhole); opts.add(cbRegex); opts.add(cbWrap);
            main.add(opts, BorderLayout.CENTER);

            // Buttons + Result
            JPanel bottom = new JPanel(new BorderLayout(10, 0));
            bottom.setOpaque(false);
            JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            btns.setOpaque(false);
            JButton bFind    = glowButton("Find Next", ACCENT_CYAN);
            JButton bFindAll = glowButton("Find All",  ACCENT_BLUE);
            JButton bReplace = glowButton("Replace",   ACCENT_TEAL);
            JButton bReplAll = glowButton("Replace All",ACCENT_PURP);
            JButton bClose   = glowButton("Close",     ACCENT_RED);
            bFind.addActionListener(e    -> findNext(false));
            bFindAll.addActionListener(e -> findAll());
            bReplace.addActionListener(e -> replaceCurrent());
            bReplAll.addActionListener(e -> replaceAll());
            bClose.addActionListener(e   -> setVisible(false));
            btns.add(bFind); btns.add(bFindAll); btns.add(bReplace); btns.add(bReplAll); btns.add(bClose);
            resultLabel = new JLabel("  ");
            resultLabel.setForeground(ACCENT_GREEN);
            resultLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
            bottom.add(btns, BorderLayout.CENTER);
            bottom.add(resultLabel, BorderLayout.EAST);
            main.add(bottom, BorderLayout.SOUTH);

            add(main);
            findField.addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) findNext(false);
                    if (e.getKeyCode() == KeyEvent.VK_ESCAPE) setVisible(false);
                }
            });
        }

        JPanel fieldRow(String label, JTextField field) {
            JPanel p = new JPanel(new BorderLayout(10, 0));
            p.setOpaque(false);
            JLabel lbl = new JLabel(label);
            lbl.setForeground(FG_SECONDARY);
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
            lbl.setPreferredSize(new Dimension(70, 30));
            p.add(lbl,   BorderLayout.WEST);
            p.add(field, BorderLayout.CENTER);
            return p;
        }

        JCheckBox checkBox(String text) {
            JCheckBox cb = new JCheckBox(text);
            cb.setBackground(BG_DIALOG);
            cb.setForeground(FG_SECONDARY);
            cb.setFont(new Font("SansSerif", Font.PLAIN, 12));
            return cb;
        }

        void showFindOnly()  { replacePanel.setVisible(false); setTitle("Find"); setVisible(true); findField.requestFocus(); }
        void showFull()      { replacePanel.setVisible(true);  setTitle("Find & Replace"); setVisible(true); findField.requestFocus(); }

        void findNext(boolean backward) {
            EditorPanel ep = getCurrentEditor(); if (ep == null) return;
            JTextArea ta = ep.getEditor();
            String query = findField.getText();
            if (query.isEmpty()) return;
            String text = ta.getText();
            String searchText = cbCase.isSelected() ? text : text.toLowerCase();
            String searchQuery = cbCase.isSelected() ? query : query.toLowerCase();
            int from = ta.getCaretPosition();
            int idx;
            if (!backward) {
                idx = searchText.indexOf(searchQuery, from);
                if (idx < 0 && cbWrap.isSelected()) idx = searchText.indexOf(searchQuery);
            } else {
                idx = searchText.lastIndexOf(searchQuery, from - 1);
                if (idx < 0 && cbWrap.isSelected()) idx = searchText.lastIndexOf(searchQuery);
            }
            if (idx >= 0) {
                ta.setSelectionStart(idx);
                ta.setSelectionEnd(idx + query.length());
                ta.requestFocusInWindow();
                resultLabel.setForeground(ACCENT_GREEN);
                resultLabel.setText("Found  ");
            } else {
                resultLabel.setForeground(ACCENT_RED);
                resultLabel.setText("Not found  ");
            }
        }

        void findAll() {
            EditorPanel ep = getCurrentEditor(); if (ep == null) return;
            JTextArea ta = ep.getEditor();
            String query = findField.getText(); if (query.isEmpty()) return;
            String text = cbCase.isSelected() ? ta.getText() : ta.getText().toLowerCase();
            String q    = cbCase.isSelected() ? query : query.toLowerCase();
            int count = 0, idx = 0;
            while ((idx = text.indexOf(q, idx)) >= 0) { count++; idx += q.length(); }
            resultLabel.setForeground(count > 0 ? ACCENT_GREEN : ACCENT_RED);
            resultLabel.setText(count + " found  ");
        }

        void replaceCurrent() {
            EditorPanel ep = getCurrentEditor(); if (ep == null) return;
            String sel = ep.getEditor().getSelectedText();
            String q = findField.getText();
            if (sel != null && (cbCase.isSelected() ? sel : sel.toLowerCase())
                    .equals(cbCase.isSelected() ? q : q.toLowerCase())) {
                ep.getEditor().replaceSelection(replaceField.getText());
            }
            findNext(false);
        }

        void replaceAll() {
            EditorPanel ep = getCurrentEditor(); if (ep == null) return;
            JTextArea ta = ep.getEditor();
            String text = ta.getText();
            String q = findField.getText(); if (q.isEmpty()) return;
            String r = replaceField.getText();
            int count = 0;
            if (cbCase.isSelected()) {
                count = (text.length() - text.replace(q,"").length()) / q.length();
                ta.setText(text.replace(q, r));
            } else {
                String lower = text.toLowerCase();
                String lq    = q.toLowerCase();
                StringBuilder sb = new StringBuilder();
                int idx = 0, last = 0;
                while ((idx = lower.indexOf(lq, last)) >= 0) {
                    sb.append(text, last, idx).append(r);
                    last = idx + q.length(); count++;
                }
                sb.append(text, last, text.length());
                ta.setText(sb.toString());
            }
            resultLabel.setForeground(ACCENT_GREEN);
            resultLabel.setText(count + " replaced  ");
        }
    }

    // ══════════════════════ SETTINGS DIALOG ══════════════════════
    class SettingsDialog {
        SoulPad parent;
        SettingsDialog(SoulPad p) { this.parent = p; }

        void show() {
            JDialog dlg = styledDialog("Settings — SOUL_PAD", 480, 400);
            JPanel main = new JPanel(new GridLayout(0, 1, 0, 12));
            main.setBackground(BG_DIALOG);
            main.setBorder(new EmptyBorder(24, 32, 24, 32));

            // Font
            JPanel fontRow = settingsRow("Font Family:");
            String[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames();
            JComboBox<String> fontBox = new JComboBox<>(fonts);
            fontBox.setSelectedItem(parent.currentFont);
            fontBox.setBackground(BG_INPUT); fontBox.setForeground(FG_PRIMARY);
            fontBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
            fontRow.add(fontBox);
            main.add(fontRow);

            // Font Size
            JPanel sizeRow = settingsRow("Font Size:");
            SpinnerNumberModel mdl = new SpinnerNumberModel(parent.currentFontSize, 8, 72, 1);
            JSpinner sizeSpinner = new JSpinner(mdl);
            sizeSpinner.setBackground(BG_INPUT); sizeSpinner.setForeground(FG_PRIMARY);
            sizeSpinner.setFont(new Font("SansSerif", Font.PLAIN, 13));
            ((JSpinner.DefaultEditor)sizeSpinner.getEditor()).getTextField()
                    .setBackground(BG_INPUT);
            ((JSpinner.DefaultEditor)sizeSpinner.getEditor()).getTextField()
                    .setForeground(FG_PRIMARY);
            sizeRow.add(sizeSpinner);
            main.add(sizeRow);

            // Tab Size
            JPanel tabRow = settingsRow("Tab Size:");
            JComboBox<Integer> tabBox = new JComboBox<>(new Integer[]{2, 4, 8});
            tabBox.setSelectedItem(4);
            tabBox.setBackground(BG_INPUT); tabBox.setForeground(FG_PRIMARY);
            tabRow.add(tabBox);
            main.add(tabRow);

            // Auto-save
            JPanel asRow = settingsRow("Auto-Save:");
            JCheckBox asCheck = new JCheckBox("Enable (every 30 seconds)", parent.autoSaveEnabled);
            asCheck.setBackground(BG_DIALOG); asCheck.setForeground(FG_SECONDARY);
            asCheck.setFont(new Font("SansSerif", Font.PLAIN, 13));
            asRow.add(asCheck);
            main.add(asRow);

            JScrollPane sp = new JScrollPane(main);
            sp.setBorder(null); sp.getViewport().setBackground(BG_DIALOG);
            styleScrollPane(sp);
            dlg.add(sp, BorderLayout.CENTER);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
            btns.setBackground(BG_DIALOG);
            btns.setBorder(new EmptyBorder(0, 0, 10, 0));
            JButton apply = glowButton("  Apply  ", ACCENT_CYAN);
            JButton cancel = glowButton("  Cancel  ", ACCENT_RED);
            apply.addActionListener(e -> {
                parent.currentFont     = (String) fontBox.getSelectedItem();
                parent.currentFontSize = (Integer) sizeSpinner.getValue();
                parent.autoSaveEnabled = asCheck.isSelected();
                PREFS.put("font.name", parent.currentFont);
                PREFS.putInt("font.size", parent.currentFontSize);
                parent.applyZoom();
                for (int i = 0; i < parent.tabPane.getTabCount(); i++) {
                    Component c = parent.tabPane.getComponentAt(i);
                    if (c instanceof EditorPanel)
                        ((EditorPanel)c).getEditor().setTabSize((Integer)tabBox.getSelectedItem());
                }
                dlg.dispose();
            });
            cancel.addActionListener(e -> dlg.dispose());
            btns.add(apply); btns.add(cancel);
            dlg.add(btns, BorderLayout.SOUTH);
            dlg.setVisible(true);
        }

        JPanel settingsRow(String label) {
            JPanel p = new JPanel(new BorderLayout(14, 0));
            p.setBackground(BG_DIALOG);
            JLabel lbl = new JLabel(label);
            lbl.setForeground(FG_SECONDARY);
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
            lbl.setPreferredSize(new Dimension(110, 32));
            p.add(lbl, BorderLayout.WEST);
            return p;
        }
    }

    // ══════════════════════ FONT DIALOG ══════════════════════
    class FontDialog {
        SoulPad parent;
        FontDialog(SoulPad p) { this.parent = p; }
        void show() {
            JDialog dlg = styledDialog("Font", 400, 280);
            JPanel main = new JPanel(new GridLayout(0, 1, 0, 12));
            main.setBackground(BG_DIALOG);
            main.setBorder(new EmptyBorder(20, 28, 20, 28));

            String[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
            JComboBox<String> fontBox = new JComboBox<>(fonts);
            fontBox.setSelectedItem(parent.currentFont);
            fontBox.setBackground(BG_INPUT); fontBox.setForeground(FG_PRIMARY);
            fontBox.setFont(new Font("SansSerif", Font.PLAIN, 13));

            SpinnerNumberModel mdl = new SpinnerNumberModel(parent.currentFontSize, 8, 72, 1);
            JSpinner sizer = new JSpinner(mdl);
            sizer.setBackground(BG_INPUT); sizer.setForeground(FG_PRIMARY);
            ((JSpinner.DefaultEditor)sizer.getEditor()).getTextField().setBackground(BG_INPUT);
            ((JSpinner.DefaultEditor)sizer.getEditor()).getTextField().setForeground(FG_PRIMARY);

            JLabel preview = new JLabel("The quick brown fox — SOUL_PAD");
            preview.setForeground(ACCENT_CYAN);
            preview.setFont(new Font(parent.currentFont, Font.PLAIN, parent.currentFontSize));

            fontBox.addActionListener(e -> preview.setFont(new Font((String)fontBox.getSelectedItem(), Font.PLAIN, (Integer)sizer.getValue())));
            sizer.addChangeListener(e  -> preview.setFont(new Font((String)fontBox.getSelectedItem(), Font.PLAIN, (Integer)sizer.getValue())));

            main.add(labeledRow("Family:", fontBox));
            main.add(labeledRow("Size:  ", sizer));
            main.add(preview);

            dlg.add(main, BorderLayout.CENTER);
            JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
            btns.setBackground(BG_DIALOG);
            JButton ok = glowButton("  Apply  ", ACCENT_CYAN);
            JButton cl = glowButton("  Cancel  ", ACCENT_RED);
            ok.addActionListener(e -> {
                parent.currentFont     = (String) fontBox.getSelectedItem();
                parent.currentFontSize = (Integer) sizer.getValue();
                PREFS.put("font.name", parent.currentFont);
                PREFS.putInt("font.size", parent.currentFontSize);
                parent.applyZoom();
                dlg.dispose();
            });
            cl.addActionListener(e -> dlg.dispose());
            btns.add(ok); btns.add(cl);
            dlg.add(btns, BorderLayout.SOUTH);
            dlg.setVisible(true);
        }

        JPanel labeledRow(String lbl, JComponent c) {
            JPanel p = new JPanel(new BorderLayout(10, 0));
            p.setBackground(BG_DIALOG);
            JLabel l = new JLabel(lbl);
            l.setForeground(FG_SECONDARY);
            l.setFont(new Font("SansSerif", Font.PLAIN, 13));
            l.setPreferredSize(new Dimension(70, 30));
            p.add(l, BorderLayout.WEST);
            p.add(c, BorderLayout.CENTER);
            return p;
        }
    }

    // ══════════════════════ CUSTOM SCROLLBAR ══════════════════════
    static class SoulScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        protected void configureScrollBarColors() {
            thumbColor         = new Color(0, 160, 210, 100);
            thumbDarkShadowColor = BG_SCROLLBAR;
            thumbHighlightColor  = new Color(0, 200, 255, 60);
            thumbLightShadowColor= BG_SCROLLBAR;
            trackColor           = BG_SCROLLBAR;
            trackHighlightColor  = BG_HOVER;
        }
        protected JButton createDecreaseButton(int o) { return zeroButton(); }
        protected JButton createIncreaseButton(int o) { return zeroButton(); }
        JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 160, 210, 120));
            g2.fillRoundRect(r.x+2, r.y+2, r.width-4, r.height-4, 8, 8);
            g2.setColor(new Color(0, 200, 255, 60));
            g2.drawRoundRect(r.x+2, r.y+2, r.width-5, r.height-5, 8, 8);
            g2.dispose();
        }
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(BG_SCROLLBAR);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }

}

