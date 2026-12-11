package aiinterviewpreparation;
import java.time.Duration;
import com.google.gson.*;
import java.net.URI;
import java.net.http.*;
import java.util.ArrayList;
import java.util.List;

public class AIService {

    private static final String URL ="https://generativelanguage.googleapis.com/v1beta/openai/chat/completions";;
    private final HttpClient http = HttpClient.newHttpClient();

    private String apiKey() {
        String key = System.getenv("GEMINI_API_KEY");
            if (key == null || key.isBlank()) {
                throw new RuntimeException("GEMINI_API_KEY is not set (restart NetBeans after setting it).");
            }
        return key;
    }

    private String model() {
        return System.getenv().getOrDefault("GEMINI_MODEL", "gemini-flash-lite-latest");
    }

    private JsonObject msg(String role, String content) {
        JsonObject m = new JsonObject();
        m.addProperty("role", role);
        m.addProperty("content", content);
        return m;
    }

    // Sends the messages to Groq and returns the reply text
    private String send(JsonArray messages, boolean jsonMode) throws Exception {
        JsonObject body = new JsonObject();
        body.addProperty("model", model());
        body.addProperty("reasoning_effort", "low");
        body.add("messages", messages);
        if (jsonMode) {
            JsonObject format = new JsonObject();
            format.addProperty("type", "json_object");
            body.add("response_format", format);
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey())
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Groq error " + response.statusCode() + ": " + response.body());
        }

        return JsonParser.parseString(response.body())
                .getAsJsonObject().getAsJsonArray("choices").get(0)
                .getAsJsonObject().getAsJsonObject("message")
                .get("content").getAsString();
    }

    // 1) Generate the 6 questions
    public List<Question> generateQuestions() throws Exception {
        String prompt = "Generate exactly 6 beginner-level DSA interview questions for a university student: "
        + "3 Easy and 3 Medium (no Hard), ordered from easiest to hardest. "
        + "Every question must be answerable in ONE or TWO sentences, "
        + "like 'What is a stack?' or 'What is the time complexity of binary search?'. "
        + "No coding questions, no long explanations, no multi-part questions. "
        + "Respond ONLY with JSON in this format: "
        + "{\"questions\":[{\"question\":\"...\",\"difficulty\":\"Easy|Medium\"}]}";

        JsonArray messages = new JsonArray();
        messages.add(msg("user", prompt));

        String content = send(messages, true);

        JsonArray arr = JsonParser.parseString(content)
                .getAsJsonObject().getAsJsonArray("questions");

        List<Question> list = new ArrayList<>();
        int key = 10;
        for (JsonElement e : arr) {
            JsonObject q = e.getAsJsonObject();
            list.add(new Question(key, q.get("question").getAsString(),
                                       q.get("difficulty").getAsString()));
            key += 10;
        }
        return list;
    }

    // 2) Start a conversation for one question
    public JsonArray startInterview(Question q, String answer) {
        JsonArray history = new JsonArray();
        history.add(msg("system",
                "You are a friendly but honest technical interviewer for DSA topics. "
              + "When the candidate answers, give concise feedback: what is correct, "
              + "what is missing or wrong, and a score out of 10. Keep it under 150 words. "
              + "If they say they don't know, briefly explain the right answer."));
        history.add(msg("user",
                "Question (" + q.difficulty + "): " + q.question + "\nMy answer: " + answer));
        return history;
    }

    // 3) Send the history, get a reply, and remember it in the history
    public String chat(JsonArray history) throws Exception {
        String reply = send(history, false);
        history.add(msg("assistant", reply));
        return reply;
    }

    // 4) Add a user message to the conversation
    public void addUser(JsonArray history, String text) {
        history.add(msg("user", text));
    }
}