package ru.gameschool.address.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import ru.gameschool.address.GUI.MenuButton;
import ru.gameschool.address.GUI.Text;
import ru.gameschool.address.Game_Logic.Main;
import ru.gameschool.address.Game_Logic.Story;
import ru.gameschool.address.Resourses.Resources;
import ru.gameschool.address.Resourses.Settings;


public class MainMenu extends ScreenAdapter {

    Main main;
    SpriteBatch batch;
    FitViewport viewport;
    Texture backGround;
    Vector3 touch;
    Text title;
    OrthographicCamera camera;


    MenuButton newGameButton;
    MenuButton continueButton;
    MenuButton settingsButton;
    MenuButton exitButton;


    public MainMenu(Main main){
        this.main = main;
    }

    @Override
    public void show(){
    batch = new SpriteBatch();
    camera = new OrthographicCamera();
    viewport = new FitViewport(Settings.SCR_WIDTH, Settings.SCR_HEIGHT);
    touch = new Vector3();
    backGround = new Texture(Resources.MENU_BG);
    title = new Text(main.title, 120, 850, "ADDRESATUS INCOGNITUS");
    newGameButton = new MenuButton(Resources.BUTTON_TEXTURE, main.smallFont, 120, 650, "Новая игра", 400, 70);
    continueButton = new MenuButton(Resources.BUTTON_TEXTURE, main.smallFont, 120, 560, "Продолжить", 400, 70);
    settingsButton = new MenuButton(Resources.BUTTON_TEXTURE, main.smallFont, 120, 460, "Настройки", 400, 70);
    exitButton = new MenuButton(Resources.BUTTON_TEXTURE, main.smallFont, 120, 360, "Выйти", 400, 70);
    }

    @Override
    public void render(float delta){

        handleInput();

        Gdx.gl.glClearColor(0.05f, 0.07f, 0.09f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        draw();
    }

    private void handleInput(){
     if (Gdx.input.justTouched()){
         touch.set(Gdx.input.getX(), Gdx.input.getY(), 0);
         viewport.unproject(touch);

         if(newGameButton.isHit(touch.x, touch.y)){
             main.setScreen(new GameSCR(main, Story.START));
         }

         if(continueButton.isHit(touch.x, touch.y)){
             String savedScene = main.save.getString(Settings.SAVE_KEY, Story.START);
             main.setScreen(new GameSCR(main, savedScene));
         }

         if(settingsButton.isHit(touch.x, touch.y)){
             main.setScreen(new SettingsSCR(main));
         }

         if(exitButton.isHit(touch.x, touch.y)){
             Gdx.app.exit();
         }
     }
    }

    private void draw(){
        batch.begin();
        batch.draw(backGround, Settings.SCR_WIDTH, Settings.SCR_HEIGHT);
        title.draw(batch);
        newGameButton.draw(batch);
        continueButton.draw(batch);
        settingsButton.draw(batch);
        exitButton.draw(batch);
        batch.end();
    }

    @Override
    public void resize(int width, int height){
        viewport.update(width, height, true);
    }

    @Override
    public void hide(){dispose();}

    @Override
    public void dispose(){
        if(batch != null) batch.dispose();
        backGround.dispose();
        title.dispose();
        newGameButton.dispose();
        continueButton.dispose();
        settingsButton.dispose();
        exitButton.dispose();
    }
}
