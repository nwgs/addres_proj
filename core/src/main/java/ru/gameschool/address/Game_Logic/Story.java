package ru.gameschool.address.Game_Logic;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Story {
    public static final String START = "park";
    private final Map<String, Scene> scenes = new LinkedHashMap<>();

    public static Story parse(String source) {
        Story story = new Story();
        for (JsonValue row : new JsonReader().parse(source)) {
            Scene scene = new Scene(row);
            if (story.scenes.put(scene.id, scene) != null) {
                throw new IllegalArgumentException("Duplicate scene: " + scene.id);
            }
        }

        story.validate();
        return story;
    }

    public int size() {
        return scenes.size();
    }

    public Scene get(String id) {
        Scene scene = scenes.get(id);
        if (scene == null) throw new IllegalArgumentException("Unknown scene: " + id);
        return scene;
    }

    private void validate() {
        Set<String> visited = new HashSet<>();
        ArrayDeque<String> pending = new ArrayDeque<>();
        pending.add(START);
        while (!pending.isEmpty()) {
            String id = pending.remove();
            if (!visited.add(id)) continue;
            for (Choice choice : get(id).choices) pending.add(choice.next);
        }
        Set<String> unreachable = new HashSet<>(scenes.keySet());
        unreachable.removeAll(visited);
        if (!unreachable.isEmpty()) {
            throw new IllegalArgumentException("Unreachable scenes: " + unreachable);
        }

        // Проверяем, что из каждой сцены есть путь к какой-либо концовке.
        Set<String> canFinish = new HashSet<>();
        for (Scene scene : scenes.values()) {
            if (scene.choices.isEmpty()) canFinish.add(scene.id);
        }
        int previousSize;
        do {
            previousSize = canFinish.size();
            for (Scene scene : scenes.values()) {
                for (Choice choice : scene.choices) {
                    if (canFinish.contains(choice.next)) canFinish.add(scene.id);
                }
            }
        } while (previousSize != canFinish.size());
        if (canFinish.size() != scenes.size()) {
            throw new IllegalArgumentException("Some scenes have no path to an ending");
        }
    }

    public static final class Scene {
        public final String id;
        public final String location;
        public final String title;
        public final String text;
        public final String background;
        // Путь относительно assets. Без видео сразу открываем текст сцены.
        public final String video;
        public final String music;
        public final String sound;
        public final List<Choice> choices = new ArrayList<>();

        Scene(JsonValue row) {
            id = row.getString("id");
            location = row.getString("location");
            title = row.getString("title");
            text = row.getString("text");
            background = row.getString("background", "");
            video = row.getString("video", "");
            music = row.getString("music", "");
            sound = row.getString("sound", "");

            JsonValue choicesArray = row.get("choices");
            if (choicesArray != null) {
                for (JsonValue choice : choicesArray) {
                    choices.add(new Choice(choice.getString("label"), choice.getString("next")));
                }
            }
        }
    }

    public static final class Choice {
        public final String label;
        public final String next;

        Choice(String label, String next) {
            this.label = label;
            this.next = next;
        }
    }
}
