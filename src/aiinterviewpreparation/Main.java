package aiinterviewpreparation;

import com.google.gson.JsonArray;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner input = new Scanner(System.in);
    private static String userName = "";

    // Reads a line. If the user types "quit" at ANY prompt, the whole program ends.
    private static String ask(String prompt) {
        System.out.print(prompt);
        String line = input.nextLine().trim();
        if (line.equalsIgnoreCase("quit")) {
            System.out.println("\nInterview ended. Good luck" + (userName.isEmpty() ? "" : ", " + userName) + "!");
            System.exit(0);
        }
        return line;
    }

    public static void main(String[] args) {
        BST tree = new BST();
        AIService ai = new AIService();

        System.out.println("================================");
        System.out.println(" AI INTERVIEW PREPARATION SYSTEM");
        System.out.println("================================");

        userName = ask("Enter your name: ");
        System.out.println("\nHello " + userName + "! Welcome to your AI Interview.");
        System.out.println("(Type 'quit' at any prompt to exit.)");

        System.out.println("\nGenerating DSA questions with AI...");

        List<Question> ordered = new ArrayList<>();
        try {
            for (Question q : ai.generateQuestions()) {
                tree.add(q);
            }
            tree.collectInOrder(tree.root, ordered);
        } catch (Exception e) {
            System.out.println("Could not get questions from AI: " + e.getMessage());
            return;
        }

        System.out.println("Interview ready! " + ordered.size() + " questions.\n");

        int number = 1;
        for (Question q : ordered) {
            System.out.println("--------------------------------");
            System.out.println("Question " + number + "/" + ordered.size());
            q.displayQuestion();

            String answer = ask("\nYour answer: ");
            if (answer.isEmpty()) answer = "I don't know.";
            

            try {
                JsonArray history = ai.startInterview(q, answer);
                System.out.println("\nFeedback:\n" + ai.chat(history));

                while (true) {
                    String choice = ask("\nWant a follow-up question? (y = yes, n = next question): ");
                    if (!choice.equalsIgnoreCase("y")) break;

                    ai.addUser(history,
                            "Ask me ONE follow-up question on this topic, a bit deeper than before. "
                          + "Reply with only the question.");
                    System.out.println("\nFollow-up: " + ai.chat(history));

                    String fAnswer = ask("\nYour answer: ");
                    if (fAnswer.isEmpty()) fAnswer = "I don't know.";

                    ai.addUser(history, "My answer to the follow-up: " + fAnswer);
                    System.out.println("\nFeedback:\n" + ai.chat(history));
                }
            } catch (Exception e) {
                System.out.println("AI error: " + e.getMessage());
            }
  
            number++;
        }

        System.out.println("\nInterview finished. Good luck, " + userName + "!");
    }
}