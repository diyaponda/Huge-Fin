import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║   LoginPage.java                                            ║
 * ║   Animated login/signup screen for Virtual Stock Simulator  ║
 * ╚══════════════════════════════════════════════════════════════╝
 */
public class LoginPage extends JFrame {

    // ── Colour Palette (matches MainDashboard) ────────────────────────────────
    static final Color BG_DARK    = new Color(0x0A2342);
    static final Color BG_PANEL   = new Color(0x0D2D4E);
    static final Color BG_CARD    = new Color(0x122B4E);
    static final Color TEAL       = new Color(0x0D7377);
    static final Color TEAL_LIGHT = new Color(0x14A085);
    static final Color GOLD       = new Color(0xF0A500);
    static final Color GAIN_GREEN = new Color(0x00C853);
    static final Color LOSS_RED   = new Color(0xFF3B30);
    static final Color TEXT_WHITE = new Color(0xF0F4F8);
    static final Color TEXT_GRAY  = new Color(0x8FA8C8);
    static final Color SEPARATOR  = new Color(0x1E4068);
    static final Color INPUT_BG   = new Color(0x0E2645);
    static final Color BTN_PRIMARY = new Color(0x0D7377);
    static final Color BTN_HOVER   = new Color(0x14A085);

    // ── Simple in-memory user store ───────────────────────────────────────────
    // For a real app this would be a database; for demo purposes we store one user
    private static String registeredUsername = null;
    private static String registeredPassword = null;

    // ── Mode ──────────────────────────────────────────────────────────────────
    private boolean isLoginMode = true;

    // ── UI Fields ─────────────────────────────────────────────────────────────
    private JPanel   cardPanel;
    private CardLayout cardLayout;
    private JTextField   loginUsernameField;
    private JPasswordField loginPasswordField;
    private JTextField   regUsernameField;
    private JPasswordField regPasswordField;
    private JPasswordField regConfirmField;
    private JLabel   loginErrorLabel;
    private JLabel   regErrorLabel;

    // ── Animation ─────────────────────────────────────────────────────────────
    private javax.swing.Timer particleTimer;
    private float[] particleX, particleY, particleSpeed;
    private int PARTICLE_COUNT = 30;
    private JPanel backgroundPanel;

    // ══════════════════════════════════════════════════════════════
    public LoginPage() {
        initParticles();
        buildUI();
    }

    // ── Particle system init ──────────────────────────────────────────────────
    private void initParticles() {
        particleX     = new float[PARTICLE_COUNT];
        particleY     = new float[PARTICLE_COUNT];
        particleSpeed = new float[PARTICLE_COUNT];
        java.util.Random rnd = new java.util.Random();
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            particleX[i]     = rnd.nextInt(1200);
            particleY[i]     = rnd.nextInt(750);
            particleSpeed[i] = 0.3f + rnd.nextFloat() * 0.8f;
        }
    }

    // ── Build UI ──────────────────────────────────────────────────────────────
    private void buildUI() {
        setTitle("Virtual Stock Market Simulator — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 580));
        setLocationRelativeTo(null);
        setResizable(false);

        // Animated background panel
        backgroundPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient background
                GradientPaint gp = new GradientPaint(
                    0, 0, BG_DARK,
                    getWidth(), getHeight(), new Color(0x061828)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Grid lines for financial look
                g2.setColor(new Color(0x1E4068, true));
                g2.setStroke(new BasicStroke(0.5f));
                for (int x = 0; x < getWidth(); x += 60) {
                    g2.drawLine(x, 0, x, getHeight());
                }
                for (int y = 0; y < getHeight(); y += 60) {
                    g2.drawLine(0, y, getWidth(), y);
                }

                // Floating particles (subtle dots)
                for (int i = 0; i < PARTICLE_COUNT; i++) {
                    float alpha = 0.3f + (i % 5) * 0.1f;
                    g2.setColor(new Color(
                        TEAL_LIGHT.getRed(), TEAL_LIGHT.getGreen(), TEAL_LIGHT.getBlue(),
                        (int)(alpha * 255)
                    ));
                    int size = 2 + (i % 4);
                    g2.fillOval((int)particleX[i], (int)particleY[i], size, size);
                }

                // Decorative chart line (fake stock chart in background)
                g2.setColor(new Color(TEAL.getRed(), TEAL.getGreen(), TEAL.getBlue(), 40));
                g2.setStroke(new BasicStroke(2f));
                int[] chartY = {420, 400, 430, 380, 350, 390, 340, 300, 330, 280, 310, 260, 290, 250, 270};
                int chartStep = getWidth() / (chartY.length - 1);
                for (int i = 0; i < chartY.length - 1; i++) {
                    g2.drawLine(i * chartStep, chartY[i], (i+1) * chartStep, chartY[i+1]);
                }

                g2.dispose();
            }
        };
        backgroundPanel.setBackground(BG_DARK);

        // Start particle animation
        particleTimer = new javax.swing.Timer(30, e -> {
            for (int i = 0; i < PARTICLE_COUNT; i++) {
                particleY[i] -= particleSpeed[i];
                if (particleY[i] < 0) {
                    particleY[i] = backgroundPanel.getHeight();
                    particleX[i] = new java.util.Random().nextInt(Math.max(1, backgroundPanel.getWidth()));
                }
            }
            backgroundPanel.repaint();
        });
        particleTimer.start();

        // Build split layout: left branding + right form
        JPanel splitPanel = new JPanel(new GridLayout(1, 2, 0, 0));
        splitPanel.setOpaque(false);
        splitPanel.setPreferredSize(new Dimension(860, 520));

        splitPanel.add(buildLeftBrandPanel());
        splitPanel.add(buildRightFormPanel());

        backgroundPanel.add(splitPanel);
        setContentPane(backgroundPanel);
    }

    // ── Left: Branding Panel ──────────────────────────────────────────────────
    private JPanel buildLeftBrandPanel() {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0,0, new Color(0x0D2D4E), getWidth(), getHeight(), new Color(0x0A2342));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Right border accent
                g2.setColor(TEAL);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());
                g2.dispose();
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(50, 40, 50, 40));

        // Icon
        JLabel icon = new JLabel("📈");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        panel.add(icon);
        panel.add(Box.createVerticalStrut(20));

        // Title
        JLabel title = makeLabel("VIRTUAL STOCK", TEXT_WHITE, 26, Font.BOLD);
        title.setAlignmentX(CENTER_ALIGNMENT);
        JLabel title2 = makeLabel("SIMULATOR", GOLD, 26, Font.BOLD);
        title2.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(title2);
        panel.add(Box.createVerticalStrut(16));

        // Tagline
        JLabel tag = makeLabel("Experience Financial Markets", TEXT_GRAY, 12, Font.ITALIC);
        tag.setAlignmentX(CENTER_ALIGNMENT);
        JLabel tag2 = makeLabel("Through Intelligent Simulation", TEXT_GRAY, 12, Font.ITALIC);
        tag2.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(tag);
        panel.add(tag2);
        panel.add(Box.createVerticalStrut(40));

        // Feature bullets
        String[][] features = {
            {"📊", "Real-time Market Simulation"},
            {"💼", "Portfolio Management"},
            {"📰", "Live Market Events"},
            {"📋", "Trade History & Analytics"},
        };
        for (String[] f : features) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(340, 32));
            row.add(makeLabel(f[0], TEXT_WHITE, 14, Font.PLAIN));
            row.add(makeLabel(f[1], TEXT_GRAY, 12, Font.PLAIN));
            panel.add(row);
        }

        panel.add(Box.createVerticalGlue());

        // Version
        JLabel ver = makeLabel("v1.0  •  Core Java + Swing", new Color(0x3A5F80), 10, Font.PLAIN);
        ver.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(ver);

        return panel;
    }

    // ── Right: Form Panel ─────────────────────────────────────────────────────
    private JPanel buildRightFormPanel() {
        JPanel outer = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0x0A, 0x1E, 0x35, 200));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(20, 30, 20, 30));

        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        cardPanel.setOpaque(false);
        cardPanel.add(buildLoginForm(),  "LOGIN");
        cardPanel.add(buildSignupForm(), "SIGNUP");

        outer.add(cardPanel, BorderLayout.CENTER);
        return outer;
    }

    // ── Login Form ────────────────────────────────────────────────────────────
    private JPanel buildLoginForm() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(30, 10, 10, 10));

        // Header
        JLabel h1 = makeLabel("Welcome Back", TEXT_WHITE, 24, Font.BOLD);
        h1.setAlignmentX(CENTER_ALIGNMENT);
        JLabel h2 = makeLabel("Sign in to your trading account", TEXT_GRAY, 12, Font.PLAIN);
        h2.setAlignmentX(CENTER_ALIGNMENT);

        p.add(h1);
        p.add(Box.createVerticalStrut(6));
        p.add(h2);
        p.add(Box.createVerticalStrut(30));

        // Username
        p.add(buildFieldLabel("Username"));
        loginUsernameField = buildTextField("Enter your username");
        loginUsernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(loginUsernameField);
        p.add(Box.createVerticalStrut(14));

        // Password
        p.add(buildFieldLabel("Password"));
        loginPasswordField = buildPasswordField("Enter your password");
        loginPasswordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(loginPasswordField);
        p.add(Box.createVerticalStrut(6));

        // Error label
        loginErrorLabel = makeLabel(" ", LOSS_RED, 11, Font.PLAIN);
        loginErrorLabel.setAlignmentX(CENTER_ALIGNMENT);
        p.add(loginErrorLabel);
        p.add(Box.createVerticalStrut(12));

        // Login button
        JButton btnLogin = buildPrimaryButton("  Sign In  →");
        btnLogin.setAlignmentX(CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> handleLogin());
        p.add(btnLogin);
        p.add(Box.createVerticalStrut(20));

        // Divider
        p.add(buildDivider());
        p.add(Box.createVerticalStrut(16));

        // Demo / quick login hint
        JPanel demoPanel = buildDemoPanel();
        demoPanel.setAlignmentX(CENTER_ALIGNMENT);
        p.add(demoPanel);
        p.add(Box.createVerticalStrut(20));

        // Switch to signup
        JPanel switchRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        switchRow.setOpaque(false);
        switchRow.setAlignmentX(CENTER_ALIGNMENT);
        switchRow.add(makeLabel("Don't have an account?", TEXT_GRAY, 12, Font.PLAIN));
        JButton lnk = buildLinkButton("Create one");
        lnk.addActionListener(e -> { cardLayout.show(cardPanel, "SIGNUP"); clearErrors(); });
        switchRow.add(lnk);
        p.add(switchRow);

        // Enter key on password → login
        loginPasswordField.addActionListener(e -> handleLogin());
        loginUsernameField.addActionListener(e -> loginPasswordField.requestFocus());

        return p;
    }

    // ── Signup Form ───────────────────────────────────────────────────────────
    private JPanel buildSignupForm() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(30, 10, 10, 10));

        JLabel h1 = makeLabel("Create Account", TEXT_WHITE, 24, Font.BOLD);
        h1.setAlignmentX(CENTER_ALIGNMENT);
        JLabel h2 = makeLabel("Start your trading journey today", TEXT_GRAY, 12, Font.PLAIN);
        h2.setAlignmentX(CENTER_ALIGNMENT);

        p.add(h1);
        p.add(Box.createVerticalStrut(6));
        p.add(h2);
        p.add(Box.createVerticalStrut(24));

        // Username
        p.add(buildFieldLabel("Username"));
        regUsernameField = buildTextField("Choose a username");
        regUsernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(regUsernameField);
        p.add(Box.createVerticalStrut(12));

        // Password
        p.add(buildFieldLabel("Password"));
        regPasswordField = buildPasswordField("Choose a password");
        regPasswordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(regPasswordField);
        p.add(Box.createVerticalStrut(12));

        // Confirm
        p.add(buildFieldLabel("Confirm Password"));
        regConfirmField = buildPasswordField("Repeat your password");
        regConfirmField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(regConfirmField);
        p.add(Box.createVerticalStrut(6));

        // Error label
        regErrorLabel = makeLabel(" ", LOSS_RED, 11, Font.PLAIN);
        regErrorLabel.setAlignmentX(CENTER_ALIGNMENT);
        p.add(regErrorLabel);
        p.add(Box.createVerticalStrut(10));

        // Register button
        JButton btnReg = buildPrimaryButton("  Create Account  →");
        btnReg.setAlignmentX(CENTER_ALIGNMENT);
        btnReg.addActionListener(e -> handleSignup());
        p.add(btnReg);
        p.add(Box.createVerticalStrut(20));

        // Switch to login
        JPanel switchRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        switchRow.setOpaque(false);
        switchRow.setAlignmentX(CENTER_ALIGNMENT);
        switchRow.add(makeLabel("Already have an account?", TEXT_GRAY, 12, Font.PLAIN));
        JButton lnk = buildLinkButton("Sign in");
        lnk.addActionListener(e -> { cardLayout.show(cardPanel, "LOGIN"); clearErrors(); });
        switchRow.add(lnk);
        p.add(switchRow);

        regConfirmField.addActionListener(e -> handleSignup());

        return p;
    }

    // ── Action Handlers ───────────────────────────────────────────────────────
    private void handleLogin() {
        String user = loginUsernameField.getText().trim();
        String pass = new String(loginPasswordField.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            loginErrorLabel.setText("⚠  Please fill in all fields.");
            return;
        }

        // Guest / demo login
        if (user.equalsIgnoreCase("demo") && pass.equals("demo")) {
            launchSimulator("Demo Trader");
            return;
        }

        // Registered user login
        if (registeredUsername != null
                && registeredUsername.equalsIgnoreCase(user)
                && registeredPassword.equals(pass)) {
            launchSimulator(registeredUsername);
            return;
        }

        loginErrorLabel.setText("⚠  Invalid username or password.");
        loginPasswordField.setText("");
        loginPasswordField.requestFocus();
    }

    private void handleSignup() {
        String user    = regUsernameField.getText().trim();
        String pass    = new String(regPasswordField.getPassword()).trim();
        String confirm = new String(regConfirmField.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            regErrorLabel.setText("⚠  Please fill in all fields.");
            return;
        }
        if (user.length() < 3) {
            regErrorLabel.setText("⚠  Username must be at least 3 characters.");
            return;
        }
        if (pass.length() < 4) {
            regErrorLabel.setText("⚠  Password must be at least 4 characters.");
            return;
        }
        if (!pass.equals(confirm)) {
            regErrorLabel.setText("⚠  Passwords do not match.");
            regConfirmField.setText("");
            return;
        }
        if (registeredUsername != null && registeredUsername.equalsIgnoreCase(user)) {
            regErrorLabel.setText("⚠  Username already taken.");
            return;
        }

        // Save registration
        registeredUsername = user;
        registeredPassword = pass;

        // Show success and switch to login
        regErrorLabel.setForeground(GAIN_GREEN);
        regErrorLabel.setText("✅  Account created! Please sign in.");

        // Prefill login and switch
        loginUsernameField.setText(user);
        loginPasswordField.setText("");
        javax.swing.Timer t = new javax.swing.Timer(1200, e -> {
            cardLayout.show(cardPanel, "LOGIN");
            regErrorLabel.setForeground(LOSS_RED);
            regErrorLabel.setText(" ");
        });
        t.setRepeats(false);
        t.start();
    }

    private void launchSimulator(String traderName) {
        particleTimer.stop();
        dispose();
        SwingUtilities.invokeLater(() -> new MainDashboard(traderName).setVisible(true));
    }

    private void clearErrors() {
        loginErrorLabel.setText(" ");
        regErrorLabel.setText(" ");
        regErrorLabel.setForeground(LOSS_RED);
    }

    // ── UI Builders ───────────────────────────────────────────────────────────
    private JLabel buildFieldLabel(String text) {
        JLabel lbl = makeLabel(text, TEXT_GRAY, 10, Font.BOLD);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 2, 4, 0));
        return lbl;
    }

    private JTextField buildTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !hasFocus()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(new Color(0x3A5F80));
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 12, getHeight()/2 + 5);
                    g2.dispose();
                }
            }
        };
        styleInputField(field);
        return field;
    }

    private JPasswordField buildPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0 && !hasFocus()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(new Color(0x3A5F80));
                    g2.setFont(getFont().deriveFont(Font.ITALIC, 13f));
                    g2.drawString(placeholder, 12, getHeight()/2 + 5);
                    g2.dispose();
                }
            }
        };
        styleInputField(field);
        return field;
    }

    private void styleInputField(JComponent field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(INPUT_BG);
        field.setForeground(TEXT_WHITE);
        
        field.setBorder(new CompoundBorder(
            new LineBorder(SEPARATOR, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        field.setAlignmentX(LEFT_ALIGNMENT);
        // Focus border
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                field.setBorder(new CompoundBorder(
                    new LineBorder(TEAL_LIGHT, 1, true),
                    new EmptyBorder(8, 12, 8, 12)
                ));
            }
            public void focusLost(FocusEvent e) {
                field.setBorder(new CompoundBorder(
                    new LineBorder(SEPARATOR, 1, true),
                    new EmptyBorder(8, 12, 8, 12)
                ));
            }
        });
    }

    private JButton buildPrimaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0,0, BTN_PRIMARY, 0, getHeight(), BTN_HOVER);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(220, 44));
        btn.setMaximumSize(new Dimension(320, 44));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.repaint(); }
            public void mouseExited(MouseEvent e)  { btn.repaint(); }
        });
        return btn;
    }

    private JButton buildLinkButton(String text) {
        JButton btn = new JButton("<html><u>" + text + "</u></html>");
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setForeground(TEAL_LIGHT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(0,2,0,2));
        return btn;
    }

    private JPanel buildDivider() {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        row.setAlignmentX(LEFT_ALIGNMENT);
        JSeparator l = new JSeparator(); l.setForeground(SEPARATOR);
        JSeparator r = new JSeparator(); r.setForeground(SEPARATOR);
        JLabel or = makeLabel("OR", TEXT_GRAY, 10, Font.BOLD);
        or.setHorizontalAlignment(JLabel.CENTER);
        row.add(l, BorderLayout.WEST);
        row.add(or, BorderLayout.CENTER);
        row.add(r, BorderLayout.EAST);
        return row;
    }

    private JPanel buildDemoPanel() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x0D2D4E));
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.setColor(SEPARATOR);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
            }
        };
        p.setLayout(new FlowLayout(FlowLayout.CENTER, 6, 8));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        p.add(makeLabel("🎮", TEXT_WHITE, 14, Font.PLAIN));
        p.add(makeLabel("Quick Demo:", TEXT_GRAY, 11, Font.PLAIN));

        JButton demoBtn = buildLinkButton("username: demo  /  password: demo");
        demoBtn.setFont(new Font("Monospaced", Font.PLAIN, 11));
        demoBtn.setForeground(GOLD);
        demoBtn.addActionListener(e -> {
            loginUsernameField.setText("demo");
            loginPasswordField.setText("demo");
            handleLogin();
        });
        p.add(demoBtn);
        return p;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    static JLabel makeLabel(String text, Color fg, int size, int style) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", style, size));
        lbl.setForeground(fg);
        lbl.setOpaque(false);
        return lbl;
    }
}
