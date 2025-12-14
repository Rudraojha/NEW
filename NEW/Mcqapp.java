import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class Mcqapp {
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new LoginFrame());
    }
}


class Question {
    String q;
    String[] opts = new String[4];
    int correct;

    Question(String q, String a, String b, String c, String d, int correct) {
        this.q = q;
        opts[0] = a;
        opts[1] = b;
        opts[2] = c;
        opts[3] = d;
        this.correct = correct;
    }
}


class LoginFrame extends Frame implements ActionListener {
    TextField tfUser, tfPass;

    LoginFrame() {
        setTitle("MCQ Login");
        setSize(350, 200);
        setLayout(null);

        Label l1 = new Label("Username:");
        l1.setBounds(40, 50, 80, 20);
        add(l1);

        tfUser = new TextField();
        tfUser.setBounds(130, 50, 160, 20);
        add(tfUser);

        Label l2 = new Label("Password:");
        l2.setBounds(40, 80, 80, 20);
        add(l2);

        tfPass = new TextField();
        tfPass.setEchoChar('*');
        tfPass.setBounds(130, 80, 160, 20);
        add(tfPass);

        Button btn = new Button("Login");
        btn.setBounds(130, 120, 80, 30);
        btn.addActionListener(this);
        add(btn);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        dispose();
        new QuizFrame(tfUser.getText());
    }
}


class QuizFrame extends Frame implements ActionListener {

    String username;
    java.util.List<Question> questions = new ArrayList<>();
    int currentIndex = 0;
    int[] userAnswers;

    Label lblQ, lblTimer;
    TextArea ta;
    CheckboxGroup cbg;
    Checkbox[] cb = new Checkbox[4];
    Button btnNext, btnSubmit;

    Timer timer;
    int timeLeft = 30;

    QuizFrame(String user) {
        username = user;
        setTitle("MCQ Exam");
        setSize(700, 450);
        setLayout(null);

        lblQ = new Label();
        lblQ.setBounds(20, 30, 400, 20);
        add(lblQ);

        lblTimer = new Label("Time: 30");
        lblTimer.setBounds(550, 30, 120, 20);
        add(lblTimer);

        ta = new TextArea();
        ta.setBounds(20, 60, 650, 100);
        ta.setEditable(false);
        add(ta);

        cbg = new CheckboxGroup();
        for (int i = 0; i < 4; i++) {
            cb[i] = new Checkbox("", cbg, false);
            cb[i].setBounds(40, 180 + i * 30, 600, 25);
            final int idx = i + 1;
            cb[i].addItemListener(e -> userAnswers[currentIndex] = idx);
            add(cb[i]);
        }

        btnNext = new Button("Next");
        btnNext.setBounds(250, 340, 80, 30);
        btnNext.addActionListener(this);
        add(btnNext);

        btnSubmit = new Button("Submit");
        btnSubmit.setBounds(350, 340, 80, 30);
        btnSubmit.addActionListener(this);
        add(btnSubmit);

        loadQuestions();
        Collections.shuffle(questions);
        userAnswers = new int[questions.size()];

        showQuestion();
        startTimer();

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    void loadQuestions() {
        try (BufferedReader br = new BufferedReader(new FileReader("question.txt"))) {
            String line;
            ArrayList<String> l = new ArrayList<>();
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) l.add(line);
            }
            for (int i = 0; i + 5 < l.size(); i += 6) {
                questions.add(new Question(
                        l.get(i), l.get(i + 1), l.get(i + 2),
                        l.get(i + 3), l.get(i + 4),
                        Integer.parseInt(l.get(i + 5))
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void showQuestion() {
        Question q = questions.get(currentIndex);
        lblQ.setText("Question " + (currentIndex + 1));
        ta.setText(q.q);
        for (int i = 0; i < 4; i++)
            cb[i].setLabel((i + 1) + ". " + q.opts[i]);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnNext && currentIndex < questions.size() - 1) {
            currentIndex++;
            showQuestion();
            resetTimer();
        }
        if (e.getSource() == btnSubmit) {
            submit();
        }
    }

    void submit() {
        int correct = 0, unanswered = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (userAnswers[i] == 0) unanswered++;
            else if (userAnswers[i] == questions.get(i).correct) correct++;
        }
        int wrong = questions.size() - correct - unanswered;
        double percent = (correct * 100.0) / questions.size();

        new ResultFrame(username, questions.size(), correct, wrong, unanswered,
                percent, questions, userAnswers);
        dispose();
    }

    void startTimer() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                EventQueue.invokeLater(() -> {
                    timeLeft--;
                    lblTimer.setText("Time: " + timeLeft);
                    if (timeLeft <= 0) {
                        resetTimer();
                        if (currentIndex < questions.size() - 1) {
                            currentIndex++;
                            showQuestion();
                        } else submit();
                    }
                });
            }
        }, 1000, 1000);
    }

    void resetTimer() {
        timer.cancel();
        timeLeft = 30;
        startTimer();
    }
}

class ResultFrame extends Frame {

    ResultFrame(String user, int total, int correct, int wrong,
                int unanswered, double percent,
                java.util.List<Question> q, int[] ua) {

        setTitle("Result");
        setSize(600, 400);
        setLayout(null);

        add(new Label("User: " + user)).setBounds(40, 50, 300, 20);
        add(new Label("Score: " + correct + "/" + total)).setBounds(40, 80, 300, 20);
        add(new Label("Wrong: " + wrong)).setBounds(40, 110, 300, 20);
        add(new Label("Unanswered: " + unanswered)).setBounds(40, 140, 300, 20);
        add(new Label("Percentage: " + percent + "%")).setBounds(40, 170, 300, 20);

        Button btn = new Button("Finish");
        btn.setBounds(240, 260, 100, 30);
        btn.addActionListener(e -> {
            CertificateGenerator.generateCertificatePNG(
                    user, correct, total, percent, null, null
            );
            new ThankYouFrame(percent);
            dispose();
        });
        add(btn);

        setLocationRelativeTo(null);
        setVisible(true);
    }
}

class CertificateGenerator {
    public static File generateCertificatePNG(String name, int correct,
                                              int total, double percent,
                                              String medal, String logo) {
        try {
            BufferedImage img = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
            Graphics g = img.getGraphics();
            g.setColor(Color.white);
            g.fillRect(0, 0, 800, 600);
            g.setColor(Color.black);
            g.setFont(new Font("Arial", Font.BOLD, 28));
            g.drawString("Certificate of Achievement", 200, 100);
            g.setFont(new Font("Arial", Font.PLAIN, 22));
            g.drawString(name, 350, 200);
            g.drawString("Score: " + correct + "/" + total, 300, 260);
            File f = new File("certificate_" + name + ".png");
            ImageIO.write(img, "png", f);
            return f;
        } catch (Exception e) {
            return null;
        }
    }
}

class ThankYouFrame extends Frame {
    ThankYouFrame(double p) {
        setTitle("Thank You");
        setSize(300, 200);
        setLayout(new FlowLayout());
        add(new Label("Thank you for taking the exam!"));
        Button b = new Button("Exit");
        b.addActionListener(e -> System.exit(0));
        add(b);
        setLocationRelativeTo(null);
        setVisible(true);
    }
}