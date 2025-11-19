package main.ai;

import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

public class ChatControllerTest {
    @Before
    public void beforeTest(){
        ChatController.isRunningTest = true;
        ChatApplication.isRunningTest = true;
        Launcher.isRunningTest = true;
    }

    @Test
    public void testController() {
        ChatController.testInput = "Szia, hogy vagy?";

        ChatController chatController = new ChatController();
        chatController.handleSend();
        chatController.handleReset();
    }

    @Test
    public void testApplication() {
        ChatApplication chatApplication = new ChatApplication();
        try {
            chatApplication.start(null);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testLauncher() {
        Launcher.main(null);
    }

    @After
    public void afterTest(){
        ChatController.isRunningTest = false;
    }
}
