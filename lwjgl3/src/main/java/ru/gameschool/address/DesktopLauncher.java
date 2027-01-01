package ru.gameschool.address;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import ru.gameschool.address.Game_Logic.AddressGame;
import ru.gameschool.address.Game_Logic.Story;

public class DesktopLauncher {
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && "--verify-story".equals(args[0])) {
            String source = new String(Files.readAllBytes(Paths.get("story.json")), StandardCharsets.UTF_8);
            Story story = Story.parse(source);
            System.out.println("Story OK: " + story.size() + " scenes");
            return;
        }
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("По адресу");
        config.setWindowedMode(1100, 700);
        config.setWindowSizeLimits(480, 300, -1, -1);
        config.useVsync(true);
        new Lwjgl3Application(new AddressGame(), config);
    }
}
