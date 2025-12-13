import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

/**
 * QuizSystem - single-file Java console quiz program
 *
 * MAPPED COURSE OUTCOMES (CO) OVERVIEW:
 * CO1: Fundamental Constructs (loops, conditionals, data types)
 * CO2: Arrays (1D arrays used for options)
 * CO3: Advanced Logic (Strings, Recursion, Collections)
 * CO4: OOP Principles (Encapsulation, Classes, Objects)
 * CO5: Extensibility (Inheritance, Polymorphism, Abstract Classes, Interfaces)
 * CO6: Robust Applications (Exception Handling, File I/O)
 */
public class QuizSystem {

    /* ----------------------- Entry point ----------------------- */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // [CO3] String Handling: Using strings for UI interaction
        System.out.println("=== Welcome to the Java Console Quiz System ===");
        System.out.print("Enter your full name: ");
        String name = sc.nextLine().trim();

        System.out.print("Enter user id: ");
        String userId = sc.nextLine().trim();

        System.out.print("Enter password: ");
        String password = sc.nextLine().trim();

        // [CO4] Object-Oriented Programming: Creating an object of the 'User' class
        User user = new User(name, userId, password);
        System.out.println("\nHello " + user.getName() + "! Login successful.\n");

        // [CO3] Collections: Using LinkedHashMap to store topics
        // [CO5] Polymorphism: Storing subclasses (SportsQuiz, etc.) in a Map of the abstract type QuizTopic
        Map<Integer, QuizTopic> topics = new LinkedHashMap<>();
        topics.put(1, new SportsQuiz());
        topics.put(2, new HistoryQuiz());
        topics.put(3, new CurrentAffairsQuiz());
        topics.put(4, new GeneralKnowledgeQuiz());

        boolean continueMenu = true;
        // [CO6] Generics: Using List<QuizResult> to create a type-safe collection
        List<QuizResult> allResults = new ArrayList<>();

        // [CO1] Iterative Statements: 'while' loop for the menu system
        while (continueMenu) {
            System.out.println("Select a topic to attempt (type number):");
            for (Map.Entry<Integer, QuizTopic> e : topics.entrySet()) {
                System.out.printf("  %d. %s\n", e.getKey(), e.getValue().getTopicName());
            }
            System.out.println("  5. Finish and view summary");
            System.out.print("Choice: ");

            String choiceStr = sc.nextLine().trim();
            int choice;
            
            // [CO6] Exception Handling: Handling NumberFormatException for robust input parsing
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid choice. Try again.\n");
                continue;
            }

            // [CO1] Conditional Statements: 'if-else' logic for menu selection
            if (choice >= 1 && choice <= 4) {
                QuizTopic quiz = topics.get(choice);
                System.out.println("\nStarting quiz: " + quiz.getTopicName());
                QuizResult result = quiz.takeQuiz(sc);
                allResults.add(result);
                System.out.println("\nFinished " + quiz.getTopicName() + ". Score: " +
                        result.getCorrectCount() + "/" + result.getTotalQuestions() + "\n");
            } else if (choice == 5) {
                continueMenu = false;
            } else {
                System.out.println("Invalid choice number. Try again.\n");
            }
        }

        // Show summary for all attempted topics
        int grandTotal = 0, grandCorrect = 0;
        System.out.println("\n=== Quiz Summary ===");
        for (QuizResult r : allResults) {
            System.out.printf("%s: %d/%d\n", r.getTopicName(), r.getCorrectCount(), r.getTotalQuestions());
            grandTotal += r.getTotalQuestions();
            grandCorrect += r.getCorrectCount();
        }
        System.out.printf("\nGrand Total: %d/%d  (%.2f%%)\n", grandCorrect, grandTotal,
                grandTotal == 0 ? 0.0 : (100.0 * grandCorrect / grandTotal));

        // Print wrong attempted questions details
        System.out.println("\nWrong / attempted questions details:");
        for (QuizResult r : allResults) {
            if (!r.getWrongAttempts().isEmpty()) {
                System.out.println("\nTopic: " + r.getTopicName());
                for (WrongAttempt wa : r.getWrongAttempts()) {
                    System.out.println(wa);
                }
            }
        }

        // [CO6] File I/O & Robustness: Saving results to a file wrapped in try-catch
        try {
            saveResultsToFile(user, allResults);
            System.out.println("\nResults saved to quiz_results.txt");
        } catch (IOException e) {
            System.out.println("Failed to save results: " + e.getMessage());
        }

        System.out.println("\nThank you for using the Quiz System. Goodbye!");
        sc.close();
    }

    /* ----------------------- Utility methods & classes ----------------------- */

    // [CO6] File I/O: Using FileWriter to write data to a text file
    private static void saveResultsToFile(User user, List<QuizResult> results) throws IOException {
        try (FileWriter fw = new FileWriter("quiz_results.txt", true)) {
            fw.write("=== Quiz Result Entry ===\n");
            fw.write("User: " + user.getName() + "  ID: " + user.getUserId() + "\n");
            fw.write("Timestamp: " + LocalDateTime.now() + "\n");
            int grandTotal = 0, grandCorrect = 0;
            for (QuizResult r : results) {
                fw.write(String.format("%s: %d/%d\n", r.getTopicName(), r.getCorrectCount(), r.getTotalQuestions()));
                grandTotal += r.getTotalQuestions();
                grandCorrect += r.getCorrectCount();
                if (!r.getWrongAttempts().isEmpty()) {
                    fw.write("Wrong attempts:\n");
                    for (WrongAttempt wa : r.getWrongAttempts()) {
                        fw.write(wa.toString() + "\n");
                    }
                }
            }
            fw.write(String.format("Grand Total: %d/%d (%.2f%%)\n", grandCorrect, grandTotal,
                    grandTotal == 0 ? 0.0 : (100.0 * grandCorrect / grandTotal)));
            fw.write("--------------------------\n\n");
        }
    }

    /* ----------------------- User class ----------------------- */
    // [CO4] Encapsulation: Private fields with public getters
    static class User {
        private final String name;
        private final String userId;
        private final String password;

        // [CO4] Constructors: Initializing object state
        public User(String name, String userId, String password) {
            this.name = name;
            this.userId = userId;
            this.password = password;
        }
        public String getName() { return name; }
        public String getUserId() { return userId; }
    }

    /* ----------------------- Interface and Exceptions ----------------------- */
    // [CO5] Interfaces: Defining a contract for quiz modules
    interface IQuizModule {
        QuizResult takeQuiz(Scanner sc);
    }

    // [CO6] Exception Handling: Custom Exception class
    static class InvalidTopicException extends Exception {
        public InvalidTopicException(String msg) { super(msg); }
    }

    /* ----------------------- Question, WrongAttempt, QuizResult ----------------------- */
    static class Question {
        private final String prompt;
        // [CO2] Arrays: Using one-dimensional array for options
        private final String[] options; 
        private final char correctOption; 

        public Question(String prompt, String[] options, char correctOption) {
            this.prompt = prompt;
            this.options = options;
            this.correctOption = Character.toUpperCase(correctOption);
        }
        public String getPrompt() { return prompt; }
        public String[] getOptions() { return options; }
        public char getCorrectOption() { return correctOption; }
    }

    static class WrongAttempt {
        private final String prompt;
        private final char given;
        private final char correct;

        public WrongAttempt(String prompt, char given, char correct) {
            this.prompt = prompt;
            this.given = Character.toUpperCase(given);
            this.correct = Character.toUpperCase(correct);
        }
        @Override
        public String toString() {
            return String.format("Q: %s | Your: %s | Correct: %s", prompt, given, correct);
        }
    }

    static class QuizResult {
        private final String topicName;
        private final int totalQuestions;
        private final int correctCount;
        private final List<WrongAttempt> wrongAttempts;

        public QuizResult(String topicName, int totalQuestions, int correctCount, List<WrongAttempt> wrongAttempts) {
            this.topicName = topicName;
            this.totalQuestions = totalQuestions;
            this.correctCount = correctCount;
            this.wrongAttempts = wrongAttempts;
        }
        public String getTopicName() { return topicName; }
        public int getTotalQuestions() { return totalQuestions; }
        public int getCorrectCount() { return correctCount; }
        public List<WrongAttempt> getWrongAttempts() { return wrongAttempts; }
    }

    /* ----------------------- Abstract Topic and Implementations ----------------------- */

    /**
     * [CO5] Abstract Classes: Using abstraction to define a template for quizzes
     */
    static abstract class QuizTopic implements IQuizModule {
        // [CO6] Collections Framework: Using ArrayList
        protected final List<Question> questions = new ArrayList<>();
        protected final String topicName;

        public QuizTopic(String name) {
            this.topicName = name;
            loadQuestions(); // concrete classes fill up questions
        }

        public String getTopicName() { return topicName; }

        // [CO5] Abstract Methods: Enforcing implementation in subclasses
        protected abstract void loadQuestions();

        // Common takeQuiz method implementing control flow and using collections
        public QuizResult takeQuiz(Scanner sc) {
            int correct = 0;
            List<WrongAttempt> wrongs = new ArrayList<>();

            List<Question> quizList = new ArrayList<>(questions);
            // Collections.shuffle(quizList);

            for (int i = 0; i < quizList.size(); i++) {
                Question q = quizList.get(i);
                System.out.println("\nQ" + (i+1) + ": " + q.getPrompt());
                char optLetter = 'A';
                
                // [CO2] Algorithms/Array Traversal: Iterating through the options array
                String[] opts = q.getOptions();
                for (String o : opts) {
                    System.out.println("  " + optLetter + ". " + o);
                    optLetter++;
                }
                char response = ' ';
                boolean valid = false;
                while (!valid) {
                    System.out.print("Your answer (A/B/C/D): ");
                    String ans = sc.nextLine().trim();
                    if (ans.length() == 0) {
                        System.out.println("Please enter A, B, C, or D.");
                        continue;
                    }
                    char ch = Character.toUpperCase(ans.charAt(0));
                    if (ch >= 'A' && ch <= 'D') {
                        response = ch;
                        valid = true;
                    } else {
                        System.out.println("Invalid option. Use A, B, C or D.");
                    }
                }
                if (response == q.getCorrectOption()) {
                    correct++;
                } else {
                    wrongs.add(new WrongAttempt(q.getPrompt(), response, q.getCorrectOption()));
                }
            }
            return new QuizResult(topicName, quizList.size(), correct, wrongs);
        }
    }

    /* ---------- Concrete topic classes (inheritance / polymorphism) ---------- */

    // [CO5] Inheritance: SportsQuiz extends QuizTopic
    static class SportsQuiz extends QuizTopic {
        public SportsQuiz() { super("Sports"); }
        @Override
        protected void loadQuestions() {
            // [CO2] Arrays: Passing 1D String array for options
            questions.add(new Question("Which country won the FIFA World Cup in 2018?",
                    new String[]{"Brazil", "France", "Germany", "Argentina"}, 'B'));
            questions.add(new Question("How many players are there in a cricket team on the field?",
                    new String[]{"9", "10", "11", "12"}, 'C'));
            questions.add(new Question("In tennis, the term 'love' means:",
                    new String[]{"15 points", "0", "Game point", "Deuce"}, 'B'));
            questions.add(new Question("Which sport uses a pommel horse?",
                    new String[]{"Gymnastics", "Equestrian", "Diving", "Weightlifting"}, 'A'));
            questions.add(new Question("Who has won the most men's Grand Slam singles titles (as of 2023)?",
                    new String[]{"Roger Federer", "Rafael Nadal", "Novak Djokovic", "Pete Sampras"}, 'C'));
            questions.add(new Question("How many minutes is a standard professional football (soccer) match?",
                    new String[]{"80", "90", "100", "120"}, 'B'));
            questions.add(new Question("Which country hosts the Tour de France cycling race?",
                    new String[]{"Italy", "Spain", "France", "Belgium"}, 'C'));
            questions.add(new Question("A 'strike' is a term in which sport?",
                    new String[]{"Basketball", "Baseball", "Cricket", "Hockey"}, 'B'));
            questions.add(new Question("The term 'hat-trick' originally refers to taking 3 wickets in which sport?",
                    new String[]{"Football", "Cricket", "Rugby", "Tennis"}, 'B'));
            questions.add(new Question("Which sport is associated with the Ryder Cup?",
                    new String[]{"Golf", "Tennis", "Cricket", "Rugby"}, 'A'));
        }
    }

    static class HistoryQuiz extends QuizTopic {
        public HistoryQuiz() { super("History"); }
        @Override
        protected void loadQuestions() {
            questions.add(new Question("Who was the first President of the United States?",
                    new String[]{"Thomas Jefferson", "Abraham Lincoln", "George Washington", "John Adams"}, 'C'));
            questions.add(new Question("In which year did World War II end?",
                    new String[]{"1945", "1939", "1918", "1965"}, 'A'));
            questions.add(new Question("Which ancient civilization built the pyramids?",
                    new String[]{"Romans", "Greeks", "Egyptians", "Mayans"}, 'C'));
            questions.add(new Question("The Renaissance began in which country?",
                    new String[]{"France", "Italy", "Germany", "England"}, 'B'));
            questions.add(new Question("Who wrote the play 'Hamlet'?",
                    new String[]{"Christopher Marlowe", "William Shakespeare", "John Donne", "Ben Jonson"}, 'B'));
            questions.add(new Question("Which empire was ruled by Genghis Khan?",
                    new String[]{"Ottoman Empire", "Mongol Empire", "Roman Empire", "Persian Empire"}, 'B'));
            questions.add(new Question("The French Revolution began in which year?",
                    new String[]{"1789", "1804", "1776", "1812"}, 'A'));
            questions.add(new Question("Who was queen during the Elizabethan era in England?",
                    new String[]{"Queen Victoria", "Queen Mary I", "Queen Elizabeth I", "Queen Anne"}, 'C'));
            questions.add(new Question("Which wall divided a European city from 1961 to 1989?",
                    new String[]{"Hadrian's Wall", "Berlin Wall", "Great Wall", "Iron Curtain"}, 'B'));
            questions.add(new Question("Which event started on 14 July 1789 in Paris?",
                    new String[]{"Storming of the Bastille", "Napoleonic coup", "French-Indian War", "Reign of Terror"}, 'A'));
        }
    }

    static class CurrentAffairsQuiz extends QuizTopic {
        public CurrentAffairsQuiz() { super("Current Affairs"); }
        @Override
        protected void loadQuestions() {
            questions.add(new Question("Which global organization is headquartered in Geneva and focuses on public health?",
                    new String[]{"UNICEF", "WHO", "WTO", "IMF"}, 'B'));
            questions.add(new Question("COP conference is primarily about which topic?",
                    new String[]{"Economics", "Climate Change", "Sports", "Education"}, 'B'));
            questions.add(new Question("Which country launched the Artemis program for lunar exploration (lead agency)?",
                    new String[]{"Russia", "China", "USA (NASA)", "India (ISRO)"}, 'C'));
            questions.add(new Question("Which sector experienced major global supply issues during 2020-2022?",
                    new String[]{"Semiconductor chips", "Textiles only", "Mining only", "None"}, 'A'));
            questions.add(new Question("Which technology is commonly associated with cryptocurrencies?",
                    new String[]{"Blockchain", "IoT", "VR", "Quantum computing"}, 'A'));
            questions.add(new Question("The G20 is a group of major economies. What does 'G' stand for?",
                    new String[]{"Group", "Government", "Global", "Growth"}, 'A'));
            questions.add(new Question("As of 2024, which nation has Mars sample-return missions planned (agency)?",
                    new String[]{"NASA", "ISRO", "JAXA", "Multiple agencies"}, 'D'));
            questions.add(new Question("Which energy transition target is commonly used by countries?",
                    new String[]{"Net-zero emissions by year X", "Increase coal use", "Remove renewables", "Ban electricity"}, 'A'));
            questions.add(new Question("Which organization is known for rating creditworthiness of countries?",
                    new String[]{"WHO", "IMF", "Moody's / S&P", "UNESCO"}, 'C'));
            questions.add(new Question("Which global issue has been a major headline due to migration, wars, and climate?",
                    new String[]{"Food security", "Human displacement and refugees", "Only sports", "Fashion trends"}, 'B'));
        }
    }

    static class GeneralKnowledgeQuiz extends QuizTopic {
        public GeneralKnowledgeQuiz() { super("General Knowledge"); }
        @Override
        protected void loadQuestions() {
            questions.add(new Question("What is the chemical symbol for water?",
                    new String[]{"H2O", "O2", "CO2", "HO"}, 'A'));
            questions.add(new Question("Which planet is known as the Red Planet?",
                    new String[]{"Venus", "Mars", "Jupiter", "Saturn"}, 'B'));
            questions.add(new Question("Which instrument measures atmospheric pressure?",
                    new String[]{"Thermometer", "Hygrometer", "Barometer", "Altimeter"}, 'C'));
            questions.add(new Question("What language is primarily spoken in Brazil?",
                    new String[]{"Spanish", "Portuguese", "French", "English"}, 'B'));
            questions.add(new Question("Which number is the smallest prime?",
                    new String[]{"0", "1", "2", "3"}, 'C'));
            questions.add(new Question("What is the square root of 81?",
                    new String[]{"7", "8", "9", "10"}, 'C'));
            questions.add(new Question("Which gas do plants use for photosynthesis?",
                    new String[]{"Oxygen", "Nitrogen", "Carbon Dioxide", "Helium"}, 'C'));
            questions.add(new Question("Which device converts alternating current (AC) to direct current (DC)?",
                    new String[]{"Inverter", "Rectifier", "Transformer", "Generator"}, 'B'));
            questions.add(new Question("What is the process of water turning into vapor called?",
                    new String[]{"Condensation", "Evaporation", "Sublimation", "Deposition"}, 'B'));
            questions.add(new Question("Who proposed the theory of relativity?",
                    new String[]{"Isaac Newton", "Albert Einstein", "Galileo Galilei", "Niels Bohr"}, 'B'));
        }
    }

    /* ----------------------- Extra: small recursion demonstration ----------------------- */
    
    // [CO3] Recursion: Solving a mathematical problem (factorial) using recursion
    static long factorialRecursive(int n) {
        if (n <= 1) return 1;
        return n * factorialRecursive(n - 1);
    }
        }

