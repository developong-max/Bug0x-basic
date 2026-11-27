import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.text.*;
import javax.tools.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.URI;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.regex.*;

/*
 * Bug0x Basic - offline code checker and rule-based fixer (Java now; more languages coming soon).
 *
 * Copyright 2026 Developong Services (Enoch Opong), Accra, Ghana.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * Checking uses the compiler built into the JDK (offline). This Basic edition
 * contains no AI features and never uses the network.
 * Run from source with:  java src/Bug0xBasic.java   (JDK 17 or newer)
 */
public class Bug0xBasic extends JFrame {
    static final Color BG = new Color(0x0B1215), PANEL = new Color(0x111C20), FG = new Color(0xD7E3E0),
            DIM = new Color(0x7F9692), ACC = new Color(0x3DDC97), BAD = new Color(0xFF6B6B);
    static final String SAMPLE = """
            public class Main {
                public static void main(String[] args) {
                    int marks = 72
                    String grade;
                    if (marks >= 70) {
                        grade = "A";
                    }
                    System.out.println("Grade: " + grade);
                }
            }
            """;

    record Problem(int line, String friendly, String raw, String code, long pos) {
        public String toString() { return line > 0 ? "Line " + line + "   " + friendly : friendly; }
    }

    final JTextArea editor = area(true), nums = area(false), explain = area(false), proposal = area(false);
    final DefaultListModel<Problem> model = new DefaultListModel<>();
    final JList<Problem> list = new JList<>(model);
    final JLabel status = new JLabel(" "), propStatus = new JLabel(" ");
    final JButton langBtn = btn("Languages"), checkBtn = btn("Check (F5)"), quickBtn = btn("Quick fix"),
            openBtn = btn("Open"), saveBtn = btn("Save"), applyBtn = btn("Apply this fix");
    final JTabbedPane tabs = new JTabbedPane();
    File current;

    Bug0xBasic() {
        super("Bug0x Basic - Java");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1300, 740);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        JLabel logo = new JLabel("<html><span style='font-size:18px'>Bug<font color='#3DDC97'>0x</font></span></html>");
        logo.setForeground(FG);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.setBackground(PANEL);
        top.add(logo); JLabel ln = label("Java"); ln.setForeground(ACC); top.add(ln); top.add(langBtn); top.add(openBtn); top.add(saveBtn); top.add(checkBtn); top.add(quickBtn);
        JLabel ed = label("Basic edition"); top.add(ed);
        add(top, BorderLayout.NORTH);

        editor.setText(SAMPLE);
        editor.setCaretColor(ACC);
        editor.setTabSize(4);
        nums.setForeground(DIM);
        nums.setBackground(PANEL);
        JScrollPane es = new JScrollPane(editor);
        es.setRowHeaderView(nums);
        es.setBorder(null);
        editor.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshNums(); }
            public void removeUpdate(DocumentEvent e) { refreshNums(); }
            public void changedUpdate(DocumentEvent e) { }
        });
        refreshNums();

        list.setBackground(PANEL); list.setForeground(FG);
        list.setSelectionBackground(new Color(0x1E3A33)); list.setSelectionForeground(Color.WHITE);
        list.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        list.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) showProblem(list.getSelectedValue()); });
        JScrollPane ls = new JScrollPane(list);
        ls.setBorder(titled("Problems"));
        ls.setBackground(PANEL);

        explain.setLineWrap(true); explain.setWrapStyleWord(true);
        explain.setText("Press Check to compile your code. Select a problem to see a plain-language explanation.\n\nQuick fix repairs common beginner mistakes with built-in rules.\nBug0x Basic works fully offline and has no AI features.");
        proposal.setLineWrap(false);
        JPanel prop = new JPanel(new BorderLayout());
        prop.setBackground(PANEL);
        JPanel propTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        propTop.setBackground(PANEL);
        propStatus.setForeground(DIM); applyBtn.setEnabled(false);
        propTop.add(applyBtn); propTop.add(propStatus);
        prop.add(propTop, BorderLayout.NORTH);
        prop.add(new JScrollPane(proposal), BorderLayout.CENTER);
        tabs.addTab("Explanation", new JScrollPane(explain));
        tabs.addTab("Proposed fix", prop);
        tabs.setBackground(PANEL); tabs.setForeground(FG);

        JSplitPane right = new JSplitPane(JSplitPane.VERTICAL_SPLIT, ls, tabs);
        right.setResizeWeight(0.35); right.setBorder(null);
        JSplitPane main = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, es, right);
        main.setResizeWeight(0.58); main.setBorder(null);
        add(main, BorderLayout.CENTER);

        status.setForeground(DIM);
        status.setBorder(new EmptyBorder(6, 10, 6, 10));
        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(BG);
        south.add(status, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        checkBtn.addActionListener(e -> check());
        langBtn.addActionListener(e -> { dispose(); new Launcher().setVisible(true); });
        quickBtn.addActionListener(e -> quickFixAction());
        openBtn.addActionListener(e -> open());
        saveBtn.addActionListener(e -> save());
        applyBtn.addActionListener(e -> {
            editor.setText(proposal.getText());
            applyBtn.setEnabled(false);
            check();
        });
        getRootPane().registerKeyboardAction(e -> check(), KeyStroke.getKeyStroke("F5"), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    // ---------- UI helpers ----------
    static JTextArea area(boolean editable) {
        JTextArea a = new JTextArea();
        a.setEditable(editable);
        a.setBackground(editable ? BG : PANEL);
        a.setForeground(FG);
        a.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        a.setBorder(new EmptyBorder(6, 8, 6, 8));
        return a;
    }
    static JButton btn(String t) {
        JButton b = new JButton(t);
        b.setBackground(new Color(0x1A2B30)); b.setForeground(FG); b.setFocusPainted(false);
        return b;
    }
    static JLabel label(String t) { JLabel l = new JLabel(t); l.setForeground(DIM); return l; }
    static Border titled(String t) {
        TitledBorder b = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(0x24393D)), t);
        b.setTitleColor(DIM);
        return b;
    }
    void refreshNums() {
        int n = editor.getLineCount();
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= n; i++) sb.append(i).append(i < n ? "\n" : "");
        nums.setText(sb.toString());
    }
    void busy(boolean b) {
        for (JButton x : new JButton[]{checkBtn, quickBtn}) x.setEnabled(!b);
        setCursor(b ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }

    // ---------- Checking (offline, JDK compiler) ----------
    static String className(String src) {
        Matcher m = Pattern.compile("public\\s+(?:final\\s+|abstract\\s+)*(?:class|interface|enum|record)\\s+(\\w+)").matcher(src);
        return m.find() ? m.group(1) : "Main";
    }

    static List<Problem> compile(String src) {
        List<Problem> out = new ArrayList<>();
        JavaCompiler jc = ToolProvider.getSystemJavaCompiler();
        if (jc == null) {
            out.add(new Problem(0, "This Java has no compiler. Install a JDK (not only a JRE).", "", "", -1));
            return out;
        }
        DiagnosticCollector<JavaFileObject> dc = new DiagnosticCollector<>();
        JavaFileObject f = new SimpleJavaFileObject(URI.create("string:///" + className(src) + ".java"), JavaFileObject.Kind.SOURCE) {
            public CharSequence getCharContent(boolean b) { return src; }
        };
        Path tmp = null;
        try {
            tmp = Files.createTempDirectory("bug0x");
            jc.getTask(null, null, dc, List.of("-d", tmp.toString(), "-proc:none", "-Xlint:none"), null, List.of(f)).call();
        } catch (IOException e) {
            out.add(new Problem(0, "Could not create a temporary folder: " + e.getMessage(), "", "", -1));
        } finally {
            if (tmp != null) try (var w = Files.walk(tmp)) { w.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete()); } catch (IOException ignored) { }
        }
        for (Diagnostic<? extends JavaFileObject> d : dc.getDiagnostics())
            if (d.getKind() == Diagnostic.Kind.ERROR)
                out.add(new Problem((int) Math.max(d.getLineNumber(), 0), friendly(d), d.getMessage(Locale.ENGLISH), d.getCode() == null ? "" : d.getCode(), d.getPosition()));
        return out;
    }

    static String friendly(Diagnostic<?> d) {
        String c = d.getCode() == null ? "" : d.getCode(), m = d.getMessage(Locale.ENGLISH), first = m.split("\n")[0];
        if (c.contains("expected") && first.contains("';'")) return "A semicolon ( ; ) is missing at the end of this line or the line before it.";
        if (c.contains("expected") && first.contains("')'")) return "A closing bracket ( ) ) is missing.";
        if (c.contains("expected")) return "Something is missing here: " + first;
        if (c.contains("premature.eof")) return "A closing brace ( } ) is missing. Every { needs a matching }.";
        if (c.contains("cant.resolve")) {
            Matcher s = Pattern.compile("symbol:\\s+(.*)").matcher(m);
            return "Java does not recognise a name here" + (s.find() ? " (" + s.group(1).trim() + ")" : "")
                    + ". Check spelling and capital letters, or add the missing import.";
        }
        if (c.contains("incompatible.types")) return "The types do not match: " + first;
        if (c.contains("missing.ret.stmt")) return "This method must return a value on every path.";
        if (c.contains("might.not.have.been.initialized")) return "A variable is used before it has been given a value.";
        if (c.contains("already.defined")) return "This name is already used in the same place. Choose a different name.";
        if (c.contains("not.stmt")) return "This is not a complete statement.";
        if (c.contains("unreported.exception")) return "This code can throw a checked exception. Handle it with try-catch or add throws.";
        if (c.contains("cant.apply")) return "A method is being called with the wrong arguments.";
        return first;
    }

    void check() {
        String src = editor.getText();
        List<Problem> ps = compile(src);
        model.clear();
        ps.forEach(model::addElement);
        editor.getHighlighter().removeAllHighlights();
        if (ps.isEmpty()) { status.setForeground(ACC); status.setText("No errors. Your code compiles."); explain.setText("No compile errors found."); }
        else { status.setForeground(BAD); status.setText(ps.size() + " problem(s) found."); list.setSelectedIndex(0); }
        tabs.setSelectedIndex(0);
    }

    void showProblem(Problem p) {
        if (p == null) return;
        editor.getHighlighter().removeAllHighlights();
        if (p.line() > 0) try {
            int s = editor.getLineStartOffset(p.line() - 1), e = editor.getLineEndOffset(p.line() - 1);
            editor.getHighlighter().addHighlight(s, e, new DefaultHighlighter.DefaultHighlightPainter(new Color(0x5A2A2A)));
            editor.setCaretPosition(s);
        } catch (BadLocationException ignored) { }
        explain.setText(p.friendly() + "\n\nCompiler message:\n" + p.raw());
        explain.setCaretPosition(0);
    }


    // ---------- Quick fix (offline rules, no AI) ----------
    static final Map<String, String> IMPORTS = new HashMap<>();
    static {
        for (String c : "Scanner List ArrayList LinkedList Map HashMap TreeMap LinkedHashMap Set HashSet TreeSet Arrays Collections Random Iterator Objects Optional Queue Deque ArrayDeque Stack".split(" "))
            IMPORTS.put(c, "java.util." + c);
        for (String c : "LocalDate LocalDateTime LocalTime Duration Period".split(" ")) IMPORTS.put(c, "java.time." + c);
        for (String c : "File IOException FileReader FileWriter BufferedReader BufferedWriter InputStreamReader PrintWriter FileNotFoundException".split(" "))
            IMPORTS.put(c, "java.io." + c);
        for (String c : "Files Path Paths".split(" ")) IMPORTS.put(c, "java.nio.file." + c);
        IMPORTS.put("Collectors", "java.util.stream.Collectors");
    }
    static final String[] KNOWN = {"String", "System", "Integer", "Double", "Boolean", "Character", "Long", "Math", "Object", "Scanner", "ArrayList", "List"};

    record Fix(String code, List<String> log) { }

    static Fix quickFix(String src) {
        List<String> log = new ArrayList<>();
        String cur = src;
        for (int i = 0; i < 30; i++) {
            List<Problem> ps = compile(cur);
            if (ps.isEmpty()) break;
            String next = null;
            for (Problem p : ps) { next = applyRule(cur, p, log); if (next != null) break; }
            if (next == null || next.equals(cur)) break;
            cur = next;
        }
        return new Fix(cur, log);
    }

    static String replaceOnLine(String s, int line, String regex, String repl) {
        String[] ls = s.split("\n", -1);
        if (line < 1 || line > ls.length) return null;
        String changed = ls[line - 1].replaceFirst(regex, repl);
        if (changed.equals(ls[line - 1])) return null;
        ls[line - 1] = changed;
        return String.join("\n", ls);
    }

    static String properCase(String name) {
        for (String k : KNOWN) if (k.equalsIgnoreCase(name) && !k.equals(name)) return k;
        return null;
    }

    static String applyRule(String s, Problem p, List<String> log) {
        String c = p.code(), m = p.raw(), first = m.split("\n")[0];
        int pos = (int) p.pos(), line = p.line();
        if (c.contains("expected") && pos >= 0 && pos <= s.length()) {
            if (first.startsWith("';' expected")) { log.add("Line " + line + ": added a missing semicolon"); return s.substring(0, pos) + ";" + s.substring(pos); }
            if (first.startsWith("')'")) { log.add("Line " + line + ": added a missing closing bracket )"); return s.substring(0, pos) + ")" + s.substring(pos); }
        }
        if (c.contains("premature.eof")) { log.add("End of file: added a missing closing brace }"); return s.stripTrailing() + "\n}\n"; }
        if (c.contains("cant.resolve")) {
            Matcher sym = Pattern.compile("symbol:\\s+(class|variable|method)\\s+(\\w+)").matcher(m);
            if (sym.find()) {
                String kind = sym.group(1), name = sym.group(2);
                if (!kind.equals("method")) {
                    String proper = properCase(name);
                    if (proper != null) {
                        String r = replaceOnLine(s, line, "\\b" + name + "\\b", proper);
                        if (r != null) { log.add("Line " + line + ": changed " + name + " to " + proper + " (capital letters matter in Java)"); return r; }
                    }
                    if (kind.equals("class") && IMPORTS.containsKey(name) && !s.contains("import " + IMPORTS.get(name) + ";")) {
                        log.add("Added import " + IMPORTS.get(name));
                        return addImport(s, IMPORTS.get(name));
                    }
                } else if (Character.isUpperCase(name.charAt(0))) {
                    String lower = Character.toLowerCase(name.charAt(0)) + name.substring(1);
                    String r = replaceOnLine(s, line, "\\." + name + "\\(", "." + lower + "(");
                    if (r != null) { log.add("Line " + line + ": changed " + name + " to " + lower + " (method names start with a lowercase letter)"); return r; }
                }
            }
        }
        if (c.contains("doesnt.exist")) {
            Matcher pk = Pattern.compile("package (\\w+) does not exist").matcher(m);
            if (pk.find() && properCase(pk.group(1)) != null) {
                String proper = properCase(pk.group(1));
                String r = replaceOnLine(s, line, "\\b" + pk.group(1) + "\\.", proper + ".");
                if (r != null) { log.add("Line " + line + ": changed " + pk.group(1) + " to " + proper + " (capital letters matter in Java)"); return r; }
            }
        }
        if (c.contains("might.not.have.been.initialized")) {
            Matcher v = Pattern.compile("variable (\\w+)").matcher(m);
            if (v.find()) {
                String name = v.group(1);
                Matcher d = Pattern.compile("\\b(int|long|short|byte|double|float|boolean|char|String)(\\s+)" + name + "\\s*;").matcher(s);
                if (d.find()) {
                    String t = d.group(1);
                    String def = switch (t) { case "int", "long", "short", "byte" -> "0"; case "double" -> "0.0"; case "float" -> "0f"; case "boolean" -> "false"; case "char" -> "'\\0'"; default -> "null"; };
                    log.add("Line " + line + ": gave " + name + " a starting value of " + def + " (check this is the value you want)");
                    return s.substring(0, d.start()) + t + d.group(2) + name + " = " + def + ";" + s.substring(d.end());
                }
            }
        }
        return null;
    }

    static String addImport(String s, String fqcn) {
        String imp = "import " + fqcn + ";\n";
        Matcher i = Pattern.compile("(?m)^import .*;").matcher(s);
        if (i.find()) return s.substring(0, i.start()) + imp + s.substring(i.start());
        Matcher pk = Pattern.compile("(?m)^package .*;[ \\t]*\\r?\\n?").matcher(s);
        if (pk.find()) return s.substring(0, pk.end()) + "\n" + imp + s.substring(pk.end());
        return imp + "\n" + s;
    }

    void quickFixAction() {
        String src = editor.getText();
        if (compile(src).isEmpty()) { status.setForeground(ACC); status.setText("Nothing to fix. The code already compiles."); return; }
        Fix f = quickFix(src);
        if (f.log().isEmpty()) {
            status.setForeground(BAD);
            status.setText("Quick fix has no rule for these errors. Read the explanation and fix it by hand.");
            return;
        }
        List<Problem> after = compile(f.code());
        proposal.setText(f.code()); proposal.setCaretPosition(0);
        applyBtn.setEnabled(true);
        propStatus.setForeground(after.isEmpty() ? ACC : BAD);
        propStatus.setText((after.isEmpty() ? "Compiles cleanly." : "Still has " + after.size() + " error(s); fix the rest by hand.") + "  Changed lines: " + changedLines(src, f.code()));
        explain.setText("Quick fix made " + f.log().size() + " change(s):\n\n- " + String.join("\n- ", f.log()) + "\n\nReview the Proposed fix tab, then choose Apply this fix.");
        explain.setCaretPosition(0);
        tabs.setSelectedIndex(1);
        status.setForeground(DIM);
        status.setText("Review the proposed fix, then choose Apply this fix.");
    }


    // ---------- Language picker ----------
    static class Launcher extends JFrame {
        Launcher() {
            super("Bug0x");
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setSize(780, 540);
            setLocationRelativeTo(null);
            getContentPane().setBackground(BG);
            setLayout(new BorderLayout());
            JLabel logo = new JLabel("<html><span style='font-size:36px'>Bug<font color='#3DDC97'>0x</font></span><br>"
                    + "<span style='font-size:13px;color:#7F9692'>Basic edition. Offline code checker and fixer. Choose a language to begin.</span></html>");
            logo.setBorder(new EmptyBorder(24, 28, 12, 28));
            logo.setForeground(FG);
            add(logo, BorderLayout.NORTH);
            JPanel grid = new JPanel(new GridLayout(0, 2, 14, 14));
            grid.setBackground(BG);
            grid.setBorder(new EmptyBorder(8, 28, 16, 28));
            String javaWarn = ToolProvider.getSystemJavaCompiler() == null ? "No JDK found. Install a JDK 17 or newer." : null;
            grid.add(card("Java", "Checks with the JDK. Quick fix.", javaWarn == null ? "Ready" : javaWarn, javaWarn == null, true));
            grid.add(card("Python", "Syntax checking and fixes.", "Coming soon", false, false));
            grid.add(card("VB.NET", "Compiler checking and fixes.", "Coming soon", false, false));
            grid.add(card("C#", "Compiler checking and fixes.", "Coming soon", false, false));
            add(grid, BorderLayout.CENTER);
            JLabel foot = new JLabel("<html>Bug0x Basic 1.0.0. Copyright 2026 Developong Services (Enoch Opong), Accra, Ghana.<br>"
                    + "Licensed under the Apache License 2.0. Provided as is, without warranty.</html>");
            foot.setForeground(DIM);
            foot.setBorder(new EmptyBorder(8, 28, 12, 28));
            add(foot, BorderLayout.SOUTH);
        }

        JButton card(String name, String blurb, String state, boolean good, boolean enabled) {
            String stateColor = enabled ? (good ? "#3DDC97" : "#FF8A8A") : "#E0A526";
            String nameColor = enabled ? "#D7E3E0" : "#7F9692";
            JButton b = new JButton("<html><b style='font-size:16px;color:" + nameColor + "'>" + name.replace("#", "&#35;") + "</b><br><span style='color:#7F9692'>"
                    + blurb + "</span><br><span style='color:" + stateColor + "'>" + state + "</span></html>");
            b.setBackground(PANEL);
            b.setFocusPainted(false);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setBorder(new CompoundBorder(new LineBorder(new Color(0x24393D)), new EmptyBorder(16, 18, 16, 18)));
            if (enabled) b.addActionListener(e -> { dispose(); new Bug0xBasic().setVisible(true); });
            else b.addActionListener(e -> JOptionPane.showMessageDialog(this, name + " support is coming soon.", "Bug0x", JOptionPane.INFORMATION_MESSAGE));
            return b;
        }
    }

    // ---------- Files ----------
    void open() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try { current = fc.getSelectedFile(); editor.setText(Files.readString(current.toPath())); setTitle("Bug0x Basic - " + current.getName()); check(); }
        catch (IOException e) { status.setText("Could not open file: " + e.getMessage()); }
    }
    void save() {
        try {
            if (current == null) {
                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new File(className(editor.getText()) + ".java"));
                if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
                current = fc.getSelectedFile();
            }
            Files.writeString(current.toPath(), editor.getText());
            setTitle("Bug0x Basic - " + current.getName()); status.setForeground(ACC); status.setText("Saved " + current.getName());
        } catch (IOException e) { status.setText("Could not save: " + e.getMessage()); }
    }

    // ---------- Text utilities ----------
    static String changedLines(String a, String b) {
        String[] x = a.split("\n", -1), y = b.split("\n", -1);
        List<String> n = new ArrayList<>();
        for (int i = 0; i < Math.max(x.length, y.length) && n.size() < 12; i++)
            if (i >= x.length || i >= y.length || !x[i].equals(y[i])) n.add(String.valueOf(i + 1));
        return n.isEmpty() ? "none" : String.join(", ", n);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) { }
        UIManager.put("TabbedPane.selected", new Color(0x1E3A33));
        UIManager.put("TabbedPane.foreground", FG);
        UIManager.put("TabbedPane.background", PANEL);
        UIManager.put("TabbedPane.contentAreaColor", PANEL);
        UIManager.put("TabbedPane.light", PANEL);
        UIManager.put("TabbedPane.highlight", PANEL);
        SwingUtilities.invokeLater(() -> new Launcher().setVisible(true));
    }
}
