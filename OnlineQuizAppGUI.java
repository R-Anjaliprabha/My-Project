// File: OnlineQuizAppGUI.java
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// ------------------------
// Question class (your existing model)
// ------------------------
class Question {
    private String questionText;
    private String[] options;
    private char correctAnswer;

    public Question(String questionText, String[] options, char correctAnswer) {
        this.questionText = questionText;
        this.options = options;
        this.correctAnswer = Character.toUpperCase(correctAnswer);
    }

    public String getQuestionText() {
        return questionText;
    }

    public String[] getOptions() {
        return options;
    }

    public boolean checkAnswer(char answer) {
        return Character.toUpperCase(answer) == correctAnswer;
    }

    public char getCorrectAnswer() {
        return correctAnswer;
    }
}

// ------------------------
// GUI application
// ------------------------
public class OnlineQuizAppGUI extends JFrame {
    private CardLayout cardLayout;
    private JPanel cards;

    // Menu card components
    private JPanel menuPanel;

    // Quiz card components
    private JPanel quizPanel;
    private JLabel lblQuestionNumber;
    private JTextArea taQuestion;
    private JRadioButton[] optionButtons;
    private ButtonGroup optionsGroup;
    private JButton btnNext;

    // Result card
    private JPanel resultPanel;
    private JLabel lblResult;

    // Quiz state
    private Question[] currentQuestions;
    private int currentIndex;
    private int score;
    private String currentQuizName; // "C", "Java", "Python"

    public OnlineQuizAppGUI() {
        super("Online Quiz App (GUI)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 400);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);

        buildMenuPanel();
        buildQuizPanel();
        buildResultPanel();

        cards.add(menuPanel, "MENU");
        cards.add(quizPanel, "QUIZ");
        cards.add(resultPanel, "RESULT");

        getContentPane().add(cards);
        showMenu();
    }

    private void buildMenuPanel() {
        menuPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);

        JLabel title = new JLabel("Select Quiz");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        menuPanel.add(title, gbc);

        JButton btnC = new JButton("C Quiz");
        JButton btnJava = new JButton("Java Quiz");
        JButton btnPython = new JButton("Python Quiz");
        JButton btnExit = new JButton("Exit");

        btnC.addActionListener(e -> startQuiz("C"));
        btnJava.addActionListener(e -> startQuiz("Java"));
        btnPython.addActionListener(e -> startQuiz("Python"));
        btnExit.addActionListener(e -> {
            dispose();
            System.exit(0);
        });

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        menuPanel.add(btnC, gbc);

        gbc.gridx = 1;
        menuPanel.add(btnJava, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        menuPanel.add(btnPython, gbc);

        gbc.gridx = 1;
        menuPanel.add(btnExit, gbc);

        JLabel instr = new JLabel("<html><center>Instructions:<br>1) Choose a quiz.<br>2) Select an option (A/B/C/D) using radio buttons.<br>3) Click NEXT to continue.</center></html>", SwingConstants.CENTER);
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        menuPanel.add(instr, gbc);
    }

    private void buildQuizPanel() {
        quizPanel = new JPanel(new BorderLayout(4, 4)); // Reduced gaps

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(6, 8, 4, 8));
        lblQuestionNumber = new JLabel("Question 1");
        lblQuestionNumber.setFont(new Font("SansSerif", Font.BOLD, 16));
        top.add(lblQuestionNumber, BorderLayout.WEST);

        quizPanel.add(top, BorderLayout.NORTH);

        // Panel to contain question and options together (vertical)
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10)); // small outer padding
        centerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        taQuestion = new JTextArea();
        taQuestion.setWrapStyleWord(true);
        taQuestion.setLineWrap(true);
        taQuestion.setEditable(false);
        taQuestion.setFocusable(false);
        taQuestion.setFont(new Font("SansSerif", Font.PLAIN, 16));
        taQuestion.setOpaque(false);
        taQuestion.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));
        taQuestion.setMargin(new Insets(0, 0, 0, 0));
        taQuestion.setRows(3); // suggest 3 lines height so it won't expand too much
        Dimension qPref = taQuestion.getPreferredSize();
        // Constrain maximum height so BoxLayout won't stretch it vertically
        taQuestion.setMaximumSize(new Dimension(Integer.MAX_VALUE, qPref.height + 8));
        taQuestion.setAlignmentX(Component.LEFT_ALIGNMENT);

        centerPanel.add(taQuestion);

        // small controlled gap between question and options
        centerPanel.add(Box.createVerticalStrut(6));

        JPanel optionsPanel = new JPanel();
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
        optionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        optionsPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0)); // Indent options a bit

        optionButtons = new JRadioButton[4];
        optionsGroup = new ButtonGroup();
        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton();
            optionButtons[i].setActionCommand(String.valueOf((char)('A' + i)));
            optionButtons[i].setFont(new Font("SansSerif", Font.PLAIN, 14));
            optionButtons[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            optionButtons[i].setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0)); // small vertical padding
            optionsGroup.add(optionButtons[i]);
            optionsPanel.add(optionButtons[i]);
        }

        centerPanel.add(optionsPanel);
        quizPanel.add(centerPanel, BorderLayout.CENTER);

        // Buttons at the bottom right
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        btnNext = new JButton("NEXT");
        btnNext.addActionListener(e -> onNextClicked());
        bottom.add(btnNext);

        JButton btnBackToMenu = new JButton("Menu");
        btnBackToMenu.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Return to menu? Current progress will be lost.", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) showMenu();
        });
        bottom.add(btnBackToMenu);

        quizPanel.add(bottom, BorderLayout.SOUTH);
    }

    private void buildResultPanel() {
        resultPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);

        lblResult = new JLabel("", SwingConstants.CENTER);
        lblResult.setFont(new Font("SansSerif", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        resultPanel.add(lblResult, gbc);

        JButton btnRetry = new JButton("Retry Same Quiz");
        JButton btnMenu = new JButton("Main Menu");
        JButton btnExit = new JButton("Exit");

        btnRetry.addActionListener(e -> {
            if (currentQuizName != null) startQuiz(currentQuizName);
        });

        btnMenu.addActionListener(e -> showMenu());

        btnExit.addActionListener(e -> {
            dispose();
            System.exit(0);
        });

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        resultPanel.add(btnRetry, gbc);

        gbc.gridx = 1;
        resultPanel.add(btnMenu, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        resultPanel.add(btnExit, gbc);
    }

    private void showMenu() {
        cardLayout.show(cards, "MENU");
    }

    private void startQuiz(String quizName) {
        currentQuizName = quizName;
        switch (quizName) {
            case "C":
                currentQuestions = getCQuestions();
                break;
            case "Java":
                currentQuestions = getJavaQuestions();
                break;
            case "Python":
                currentQuestions = getPythonQuestions();
                break;
            default:
                currentQuestions = getJavaQuestions();
                break;
        }
        currentIndex = 0;
        score = 0;
        displayQuestion();
        cardLayout.show(cards, "QUIZ");
    }

    private void displayQuestion() {
        if (currentQuestions == null || currentQuestions.length == 0) return;
        Question q = currentQuestions[currentIndex];
        lblQuestionNumber.setText(String.format("%d. (%s) Question %d of %d", currentIndex + 1, currentQuizName, currentIndex + 1, currentQuestions.length));
        taQuestion.setText(q.getQuestionText());
        String[] opts = q.getOptions();
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(String.format("%c. %s", (char)('A' + i), opts[i]));
        }
        optionsGroup.clearSelection();
        btnNext.setText(currentIndex == currentQuestions.length - 1 ? "FINISH" : "NEXT");
    }

    private void onNextClicked() {
        // ensure an option is selected
        ButtonModel selected = optionsGroup.getSelection();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an answer (A/B/C/D).", "No selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        char chosen = selected.getActionCommand().charAt(0);
        Question q = currentQuestions[currentIndex];
        boolean correct = q.checkAnswer(chosen);
        if (correct) {
            score++;
            // brief feedback
            JOptionPane.showMessageDialog(this, "Correct!", "Answer", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Wrong! Correct answer: " + q.getCorrectAnswer(), "Answer", JOptionPane.INFORMATION_MESSAGE);
        }

        currentIndex++;
        if (currentIndex < currentQuestions.length) {
            displayQuestion();
        } else {
            showResult();
        }
    }

    private void showResult() {
        lblResult.setText(String.format("<html><center>Quiz: %s<br/>Score: %d / %d</center></html>", currentQuizName, score, currentQuestions.length));
        cardLayout.show(cards, "RESULT");
    }

    // ------------------------
    // Question data (copied from your console code)
    // ------------------------
    private static Question[] getCQuestions() {
        return new Question[] {
            new Question("Which header file is used for printf() in C?",
                         new String[]{"<stdio.h>", "<stdlib.h>", "<conio.h>", "<string.h>"}, 'A'),
            new Question("Which data type is typically used to store decimal numbers in C?",
                         new String[]{"int", "float", "char", "bool"}, 'B'),
            new Question("Which loop is guaranteed to execute its body at least once?",
                         new String[]{"for", "while", "do-while", "if"}, 'C'),
            new Question("Which operator is used to get the address of a variable in C?",
                         new String[]{"&", "*", "%", "$"}, 'A'),
            new Question("How do you declare a pointer to an integer in C?",
                         new String[]{"int p;", "int *p;", "pointer p;", "int &p;"}, 'B'),
            new Question("Which function is safer to read a line of text in C (avoids buffer overflow)?",
                         new String[]{"gets()", "scanf(\"%s\")", "fgets()", "gets_s()"}, 'C'),
            new Question("Which symbol is used to terminate a statement in C?",
                         new String[]{";", ":", ".", ","}, 'A'),
            new Question("Which function is used to allocate dynamic memory in C?",
                         new String[]{"malloc()", "alloc()", "new()", "create()"}, 'A'),
            new Question("Which keyword is used to return a value from a function in C?",
                         new String[]{"exit", "break", "return", "stop"}, 'C'),
            new Question("In C arrays, the first element index is:",
                         new String[]{"0", "1", "-1", "None of these"}, 'A')
        };
    }

    private static Question[] getJavaQuestions() {
        return new Question[] {
            new Question("Which method is the entry point of a Java program?",
                         new String[]{"start()", "run()", "main()", "execute()"}, 'C'),
            new Question("Which keyword is used to inherit a class in Java?",
                         new String[]{"implements", "extends", "inherits", "import"}, 'B'),
            new Question("Which of these is NOT a Java primitive type?",
                         new String[]{"int", "boolean", "String", "double"}, 'C'),
            new Question("Which construct is used in Java to handle exceptions?",
                         new String[]{"try-catch", "if-else", "switch", "for-each"}, 'A'),
            new Question("Which access modifier makes a member accessible only within its own class?",
                         new String[]{"public", "protected", "private", "default"}, 'C'),
            new Question("Which keyword is used to create a new object instance in Java?",
                         new String[]{"create", "new", "instantiate", "construct"}, 'B'),
            new Question("Which loop is commonly used when the number of iterations is known?",
                         new String[]{"for", "while", "do-while", "foreach"}, 'A'),
            new Question("Which statement prints text to the console in Java?",
                         new String[]{"Console.print()", "System.out.println()", "print()", "echo()"}, 'B'),
            new Question("Which collection class maintains insertion order and allows duplicates?",
                         new String[]{"HashSet", "TreeSet", "ArrayList", "HashMap"}, 'C'),
            new Question("Which interface is commonly implemented to allow objects to be sorted?",
                         new String[]{"Runnable", "Comparable", "Serializable", "Cloneable"}, 'B')
        };
    }

    private static Question[] getPythonQuestions() {
        return new Question[] {
            new Question("Which keyword is used to define a function in Python?",
                         new String[]{"func", "def", "function", "lambda"}, 'B'),
            new Question("Which collection type stores key-value pairs in Python?",
                         new String[]{"list", "tuple", "dictionary", "set"}, 'C'),
            new Question("Which loop is used to iterate over a sequence in Python?",
                         new String[]{"repeat", "foreach", "for", "loop"}, 'C'),
            new Question("Which symbol is used for a single-line comment in Python?",
                         new String[]{"//", "#", "/*", "*"}, 'B'),
            new Question("Which keyword is used to handle exceptions in Python?",
                         new String[]{"catch", "except", "error", "rescue"}, 'B'),
            new Question("Which operator performs floor division in Python?",
                         new String[]{"/", "//", "%", "**"}, 'B'),
            new Question("What is the standard file extension for Python files?",
                         new String[]{".py", ".pyt", ".python", ".pt"}, 'A'),
            new Question("Which function is used to display output in Python?",
                         new String[]{"show()", "display()", "print()", "echo()"}, 'C'),
            new Question("Which data type in Python is immutable?",
                         new String[]{"list", "set", "tuple", "dictionary"}, 'C'),
            new Question("Which keyword is used to declare a class in Python?",
                         new String[]{"class", "struct", "object", "define"}, 'A')
        };
    }

    // ------------------------
    // main
    // ------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            OnlineQuizAppGUI app = new OnlineQuizAppGUI();
            app.setVisible(true);
        });
    }
}