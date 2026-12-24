package ru.gameschool.address;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.utils.StreamUtils;
import java.io.*;
import java.util.zip.*;

// Только для play.bat без Maven. Gradle использует Movie из core.
final class Movie {
    private ZipFile frames;
    private Music audio;
    private Texture texture;
    private int last = -1;

    void start(String path) throws IOException {
        String base = "../preview/movies/" + Gdx.files.internal(path).nameWithoutExtension();
        frames = new ZipFile(base + ".zip");
        audio = Gdx.audio.newMusic(Gdx.files.local(base + ".ogg"));
        audio.play();
    }

    Texture frame(float seconds) throws IOException {
        // Выбираем кадр по времени, чтобы скорость ролика не зависела от FPS игры.
        int index = Math.min(frames.size()-1, (int)(seconds*24));
        if (last == index) return texture;
        ZipEntry entry = frames.getEntry(String.format(java.util.Locale.ROOT,"%03d.jpg", index));
        try (InputStream in = frames.getInputStream(entry)) {
            byte[] bytes = StreamUtils.copyStreamToByteArray(in);
            Pixmap pixmap = new Pixmap(bytes,0,bytes.length);
            try {
                if (texture == null) texture = new Texture(pixmap);
                else texture.draw(pixmap,0,0);
            } finally { pixmap.dispose(); }
        }
        last = index;
        return texture;
    }

    void pause() { audio.pause(); }
    void resume() { audio.play(); }
    void dispose() {
        if (texture != null) texture.dispose();
        if (audio != null) audio.dispose();
        if (frames != null) try { frames.close(); } catch (IOException e) { Gdx.app.error("Video","ZIP",e); }
    }
}
