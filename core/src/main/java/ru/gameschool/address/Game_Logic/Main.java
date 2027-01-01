package ru.gameschool.address.Game_Logic;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

import ru.gameschool.address.GUI.FontBuilder;
import ru.gameschool.address.Resourses.Resources;
import ru.gameschool.address.Resourses.Settings;
import ru.gameschool.address.Screens.MainMenu;

public class Main extends Game {

    public Story story;
    public Preferences save;
    public Texture texture;

    public BitmapFont title;// шрифт заголовка
    public BitmapFont mainFont;// шрифт сцен
    public BitmapFont smallFont;// второстепенные подписи и шрифт для кнопок

    private Music music;
    private String musicPath = "";
    private Sound sound;

    @Override
    public void create() {
        save = Gdx.app.getPreferences("po-adresu");

        //вспомогательный пиксель для отрисовки элементов GUI
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        texture = new Texture(pixmap);
        pixmap.dispose();

        title = FontBuilder.create(Resources.TITLE_TEXT, 48, Color.valueOf("f2f1eb"));
        mainFont = FontBuilder.create(Resources.MAIN_FONT, 22, Color.valueOf("f0f2f2"));
        smallFont = FontBuilder.create(Resources.SMALL_FONT, 18, Color.valueOf("a7cfc2"));

        story = Story.parse(Gdx.files.internal("story.json").readString("UTF-8"));

        setScreen(new MainMenu(this));
    }

    public void musicPlayer(String path){
        if(path == null || path.isEmpty() || path.equals(musicPath)) return;
        pauseMusic();

        FileHandle file = Gdx.files.internal(path);
        if(!file.exists()) return;

        musicPath = path;
        music = Gdx.audio.newMusic(file);
        music.setLooping(true);
        music.setVolume(save.getFloat(Settings.MUSIC_VOLUME_KEY, 0.6f));
        music.play();
    }

    public void pauseMusic(){
        if(music != null){
            music.stop();
            music.dispose();
            music = null;
        }
        musicPath = "";
    }

    public void playSound(String path){
        if(path != null || path.isEmpty()) return;
        pauseSound();

        FileHandle file = Gdx.files.internal(path);
        if(!file.exists()) return;

        sound = Gdx.audio.newSound(file);
        sound.play(save.getFloat(Settings.SOUND_VOLUME_KEY, 0.6f));

    }

    public void pauseSound(){
        if(sound != null){
            sound.stop();
            sound.dispose();
            sound = null;
        }
    }

    @Override
    public void dispose(){
        if(getScreen() != null) getScreen().dispose();
        pauseMusic();
        pauseSound();
        texture.dispose();
        smallFont.dispose();
        title.dispose();
        mainFont.dispose();
    }

}
