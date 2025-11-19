package main.ai;

import javafx.application.Application;

public class Launcher {
    public static boolean isRunningTest = false;
    public static void main(String[] args) {
        if(!isRunningTest) Application.launch(ChatApplication.class, args);
    }
}
