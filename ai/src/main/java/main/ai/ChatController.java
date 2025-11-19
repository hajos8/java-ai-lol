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

import com.google.gson.Gson;

public class ChatController {
    public static boolean isRunningTest = false;
    public static String testInput = "";

    @FXML TextArea textinput;
    @FXML TextArea textoutput;

    @FXML
    public void handleSend(){
        HttpClient client = HttpClient.newHttpClient();

        //parse text input to json format
        Gson gson = new Gson();
        String input = isRunningTest ? testInput : textinput.getText();

        String jsonInput = gson.toJson(input);

        String inputTemplate = """
                {
                    "messages":[
                        {
                            "role": "user",
                            "content":""" + jsonInput + """
                        }
                    ],
                    "model": "llama-3.3-70b-versatile"
                }
              """;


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
                content += message.get("content").getAsString() + "\n";
            }

            if(!isRunningTest) textoutput.setText(content.trim());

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
