package ru.gameschool.address;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class AddressGame extends ApplicationAdapter {
    private static final int WIDTH = 960;
    private static final int HEIGHT = 600;
    private static final String SAVE_KEY = "scene";
    private Stage stage;
    private Story story;
    private Preferences save;
    private Texture pixel;
    private Texture backdrop;
    private BitmapFont body;
    private BitmapFont heading;
    private BitmapFont small;
    private TextButton.TextButtonStyle buttonStyle;

    @Override
    public void create() {
        stage = new Stage(new FitViewport(WIDTH, HEIGHT));
        Gdx.input.setInputProcessor(stage);
        save = Gdx.app.getPreferences("po-adresu");
        Pixmap swatch = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        swatch.setColor(Color.WHITE);
        swatch.fill();
        pixel = new Texture(swatch);
        swatch.dispose();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(findFont());
        try {
            body = font(generator, 24);
            heading = font(generator, 44);
            small = font(generator, 19);
        } finally {
            generator.dispose();
        }
        buttonStyle = new TextButton.TextButtonStyle(
            tint("29343d"), tint("3c5153"), null, body);
        buttonStyle.over = tint("344449");
        buttonStyle.fontColor = Color.valueOf("f2f1eb");

        try {
            story = Story.parse(Gdx.files.internal("story.json").readString("UTF-8"));
            menu();
        } catch (RuntimeException error) {
            Gdx.app.error("Story", "Check assets/story.json", error);
            Table column = page("ПРОВЕРКА СЦЕНАРИЯ", "Ошибка в story.json", "");
            paragraph(column, "Проверь идентификаторы и переходы между сценами. Подробности есть в журнале запуска.", body, Color.WHITE);
        }
    }

    private FileHandle findFont() {
        String windows = System.getenv("WINDIR");
        String[] paths = {
            "/system/fonts/Roboto-Regular.ttf",
            "/system/fonts/RobotoStatic-Regular.ttf",
            "/system/fonts/Roboto-VF.ttf",
            "/system/fonts/NotoSans-Regular.ttf",
            (windows == null ? "C:/Windows" : windows) + "/Fonts/arial.ttf",
            "/System/Library/Fonts/Supplemental/Arial.ttf",
            "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
            "/usr/share/fonts/TTF/DejaVuSans.ttf"
        };
        FileHandle custom = Gdx.files.internal("font.ttf");
        if (custom.exists()) return custom;
        for (String path : paths) {
            FileHandle file = Gdx.files.absolute(path);
            if (file.exists()) return file;
        }
        throw new IllegalStateException("Add a Cyrillic TTF as assets/font.ttf");
    }

    private BitmapFont font(FreeTypeFontGenerator generator, int size) {
        FreeTypeFontGenerator.FreeTypeFontParameter settings =
            new FreeTypeFontGenerator.FreeTypeFontParameter();
        settings.size = size;
        settings.minFilter = Texture.TextureFilter.Linear;
        settings.magFilter = Texture.TextureFilter.Linear;
        StringBuilder characters = new StringBuilder("№«»—–…·");
        for (char c = 32; c <= 126; c++) characters.append(c);
        for (char c = 0x0400; c <= 0x045f; c++) characters.append(c);
        settings.characters = characters.toString();
        return generator.generateFont(settings);
    }

    private Drawable tint(String hex) {
        return new TextureRegionDrawable(new TextureRegion(pixel))
            .tint(Color.valueOf(hex));
    }

    private Table page(String location, String title, String background) {
        stage.clear();
        if (backdrop != null) {
            backdrop.dispose();
            backdrop = null;
        }
        if (!background.isEmpty() && Gdx.files.internal(background).exists()) {
            try {
                backdrop = new Texture(Gdx.files.internal(background));
                backdrop.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                Image image = new Image(new TextureRegionDrawable(new TextureRegion(backdrop)), Scaling.fill);
                image.setSize(WIDTH, HEIGHT);
                image.setColor(1, 1, 1, 0.45f);
                stage.addActor(image);
            } catch (Exception e) {
                Gdx.app.error("AddressGame", "Failed to load background image: " + background, e);
            }
        }

        Table column = new Table();
        column.top().left().pad(32, 44, 32, 44);
        column.background(tint("151e24ed"));
        paragraph(column, location, small, Color.valueOf("a7cfc2"));
        paragraph(column, title, heading, Color.valueOf("f2f1eb"));
        ScrollPane scroll = new ScrollPane(column);
        scroll.setScrollingDisabled(true, false);
        scroll.setFadeScrollBars(false);
        scroll.setBounds(70, 45, 820, 510);
        stage.addActor(scroll);
        stage.setScrollFocus(scroll);
        return column;
    }

    private void paragraph(Table column, String text, BitmapFont font, Color color) {
        Label label = new Label(text, new Label.LabelStyle(font, color));
        label.setWrap(true);
        column.add(label).width(732).left().padBottom(16).row();
    }

    private void button(Table column, String text, Runnable action) {
        TextButton button = new TextButton(text, buttonStyle);
        button.getLabel().setWrap(true);
        button.pad(8, 15, 8, 15);
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
        column.add(button).width(732).minHeight(50).left().padTop(8).row();
    }

    private void menu() {
        Table column = page("ИНТЕРАКТИВНЫЙ ТРИЛЛЕР", "По адресу", "");
        paragraph(column, "По дороге со смены ты находишь в парке чужой паспорт. До адреса из документа всего два квартала.", body, Color.WHITE);
        String last = save.getString(SAVE_KEY, "");
        if (!last.isEmpty()) {
            try {
                story.get(last);
                button(column, "Продолжить", () -> showScene(last));
            } catch (IllegalArgumentException outdatedSave) {
                save.remove(SAVE_KEY);
                save.flush();
            }
        }
        button(column, "Новая история", () -> showScene(Story.START));
        button(column, "выход", this::exit);
    }

    private void showScene(String id) {
        Story.Scene scene = story.get(id);
        save.putString(SAVE_KEY, id);
        save.flush();
        Table column = page(scene.location, scene.title, scene.background);
        paragraph(column, scene.text, body, Color.valueOf("e3e7e8"));
        for (Story.Choice choice : scene.choices) {
            button(column, choice.label, () -> showScene(choice.next));
        }
        if (scene.choices.isEmpty()) {
            button(column, "Пройти заново", () -> showScene(Story.START));
        }
        button(column, "В меню", this::menu);
    }

    @Override
    public void render() {
        Gdx.gl.glClearColor(0.047f, 0.071f, 0.09f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Gdx.graphics.getDeltaTime());
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        if (backdrop != null) backdrop.dispose();
        pixel.dispose();
        body.dispose();
        heading.dispose();
        small.dispose();
    }

    private void exit(){Gdx.app.exit();}

}


