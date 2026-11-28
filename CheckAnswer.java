import java.net.URL;
import java.net.URLEncoder;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
public class CheckAnswer {
    public static String validate(String userAnswer, String realAnswer) {
        String jsonResponse = checkAnswer(realAnswer, userAnswer);
        if (jsonResponse != null) {
            if (jsonResponse.contains("\"directive\":\"accept\"")) {
                return "Correct";
            }
            else if (jsonResponse.contains("\"directive\":\"prompt\"")) {
                return "Prompt";
            }
            else {
                return "Wrong";
            }
        }
        else {
            return "Error";
        }
    }
    private static String checkAnswer(String answerline, String givenAnswer) {
        try {
            String encodedAnswerLine = URLEncoder.encode(answerline, "UTF-8");
            String encodedGivenAnswer = URLEncoder.encode(givenAnswer, "UTF-8");
            URL url = new URL("https://www.qbreader.org/api/check-answer?answerline=" + encodedAnswerLine + "&givenAnswer=" + encodedGivenAnswer);
            HttpURLConnection connect = (HttpURLConnection) url.openConnection();
            connect.setRequestMethod("GET");

            int code = connect.getResponseCode();

            if (code == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(connect.getInputStream()));
                String line;
                StringBuilder response = new StringBuilder();

                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();
                return response.toString();
            }
            else {
                return "Server reeturned the code: " + code;
            }
        }   
        catch(Exception e) {
            e.printStackTrace();
            return "Error during encoding";
        }
    }
}