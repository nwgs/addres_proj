package ru.gameschool.address;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.video.VideoPlayer;
import com.badlogic.gdx.video.VideoPlayerCreator;

// Реализацию декодера выбирает gdx-video в зависимости от платформы.
final class Movie {
    private VideoPlayer player;
    volatile boolean finished;

    void start(String path) throws Exception {
        player = VideoPlayerCreator.createVideoPlayer();
        // Обработчик только выставляет флаг. Освобождаем плеер в потоке игры.
        player.setOnCompletionListener(file -> finished = true);
        if (!player.load(Gdx.files.internal(path))) throw new java.io.IOException(path);
        player.play();
    }

    Texture frame() {
        // Декодер обновляется в потоке отрисовки LibGDX.
        player.update();
        return player.isBuffered() ? player.getTexture() : null;
    }

    void pause() { player.pause(); }
    void resume() { player.resume(); }
    void dispose() { if (player != null) player.dispose(); }
}
