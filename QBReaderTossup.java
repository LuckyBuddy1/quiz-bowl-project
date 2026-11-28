import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class QBReaderTossup{
    private String question;
    private String answer;
    public QBReaderTossup(String category, String subcat, int diff){
        String urlText;
        if (subcat.equals("None")) {
            urlText = "https://www.qbreader.org/api/random-tossup?categories=" + category + "&difficulties=" + diff + "&powermarkOnly=true";
        }
        else {
            urlText = "https://www.qbreader.org/api/random-tossup?categories=" + category + "&subcategories=" + subcat + "&difficulties=" + diff + "&powermarkOnly=true";
        }
        try{
            URL url = new URL (urlText);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String input;
            while((input = in.readLine()) != null){
                response.append(input);
            }
            in.close();
            question = extractField(response.toString(), "\"question\":\"");
            question = question.replace("\\\"", "\"");
            question = question.replace("”", "\"");
            question = question.replace("\\", "");

            answer = extractField(response.toString(), "\"answer\":\"");
        }
        catch (Exception e){
            question = "Error loading this question";
        }
    }
    private static String extractField(String json, String key){
        int start = json.indexOf(key);
        if (start == -1){
            return "not found";
        }
        start += key.length();
        int end = json.indexOf("\",\"", start);

        if (end == -1){
            return "not found";
        }
        return json.substring(start, end).replace("\\n", " ").replace("\\\"", "\"");
    }
    public String getQuestion() {
        return question;
    }
    public String getAnswer() {
        return answer;
    }
}