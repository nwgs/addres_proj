package ru.gameschool.address;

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
        // Пути к аудиофайлам (необязательные поля)
        public final String music;
        public final String sound;
        // Список кадров кат-сцены, которые проигрываются перед основным текстом сцены
        public final List<CutsceneFrame> cutscene = new ArrayList<>();
        public final List<Choice> choices = new ArrayList<>();

        Scene(JsonValue row) {
            id = row.getString("id");
            location = row.getString("location");
            title = row.getString("title");
            text = row.getString("text");
            background = row.getString("background", "");
            music = row.getString("music", "");
            sound = row.getString("sound", "");

            JsonValue cutsceneArray = row.get("cutscene");
            if (cutsceneArray != null) {
                for (JsonValue frame : cutsceneArray) {
                    cutscene.add(new CutsceneFrame(
                        frame.getString("image", ""),
                        frame.getString("text", ""),
                        frame.getString("sound", ""),
                        frame.getFloat("duration", 1.0f)
                    ));
                }
            }

            JsonValue choicesArray = row.get("choices");
            if (choicesArray != null) {
                for (JsonValue choice : choicesArray) {
                    choices.add(new Choice(choice.getString("label"), choice.getString("next")));
                }
            }
        }
    }

    public static final class CutsceneFrame {
        public final String image;
        public final String text;
        public final String sound;
        public final float duration;

        CutsceneFrame(String image, String text, String sound, float duration) {
            this.image = image;
            this.text = text;
            this.sound = sound;
            this.duration = duration;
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