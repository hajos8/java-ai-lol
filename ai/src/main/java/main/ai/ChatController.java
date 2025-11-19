package main.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;


import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;

import com.google.gson.Gson;

public class ChatController {
    public static boolean isRunningTest = false;
    public static String testInput = "";
    public static ArrayList<String[]> messageHistory = new ArrayList<>();

    @FXML TextArea textinput;
    @FXML TextArea textoutput;

    @FXML
    public void handleSend(){
        HttpClient client = HttpClient.newHttpClient();

        //parse text input to json format
        Gson gson = new Gson();
        String input = isRunningTest ? testInput : textinput.getText();

        messageHistory.add(new String[]{"user", input});

        String historyTemplate = """
                {
                    "role": "who",
                    "content": "message"
                }
                """;

        StringBuilder historyBuilder = new StringBuilder();

        for(int i = 0; i < messageHistory.size(); i++){
            String role = messageHistory.get(i)[0];
            String content = messageHistory.get(i)[1];

             historyBuilder.append(historyTemplate.replace("who", role).replace("message", content));

            if(i + 1 != messageHistory.size())historyBuilder.append(",");
        }

        String inputTemplate = """
                {
                    "messages":[""" + historyBuilder.toString() + """
                    ],
                    "model": "llama-3.3-70b-versatile"
                }
              """;


        System.out.println(inputTemplate);

        var request = HttpRequest.newBuilder(
                URI.create("https://api.groq.com/openai/v1/chat/completions"))
                .setHeader("Content-Type", "application/json")
                .setHeader("Authorization", "Bearer " + "api_key_here")
                .POST(HttpRequest.BodyPublishers.ofString(inputTemplate))
                .build();

        HttpResponse<String> response;
        int statusCode = 0;
        String responseBody = "";

        try{
            response = client.send(request,HttpResponse.BodyHandlers.ofString());
            statusCode = response.statusCode();
            responseBody = response.body();

            //System.out.println(response);
            //System.out.println(responseBody);
            //System.out.println(statusCode);

            JsonObject root = JsonParser.parseString(responseBody).getAsJsonObject();

            //get choices
            JsonArray choices = root.getAsJsonArray("choices");

            String content = "";
            //get message
            for(int i = 0; i < choices.size(); i++){
                JsonObject choice = choices.get(i).getAsJsonObject();

                //get message object
                JsonObject message = choice.getAsJsonObject("message");

                //get content
                content += message.get("content").getAsString();
            }

            if(!isRunningTest) textoutput.setText(content.trim());

            messageHistory.add(new String[]{"system", content.trim()});

            for(String[] msg : messageHistory) {
                System.out.println(msg[0] + ": " + msg[1]);
            }

        }
        catch(Exception e){
            e.printStackTrace();
        }

    }

    @FXML
    public void handleReset(){
        if(!isRunningTest) textinput.setText("");
        if(!isRunningTest) textoutput.setText("");
    }
}
