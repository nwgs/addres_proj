package ru.gameschool.address;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class AddressGame extends ApplicationAdapter {
    private static final int WIDTH = 960;
    private static final int HEIGHT = 600;
    private static final String SAVE_KEY = "scene";
    private Stage stage;
    private Movie movie;
    private Story.Scene movieScene;
    private Image movieImage;
    private float buffering;
    private Story story;
    private Preferences save;
    private Texture pixel;
    private Texture backdrop;
    private Music currentMusic;
    private String currentMusicPath = "";
    private Sound currentSound;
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
            body = font(generator, 19);
            heading = font(generator, 32);
            small = font(generator, 16);
        } finally {
            generator.dispose();
        }

        buttonStyle = new TextButton.TextButtonStyle(
            tint("29343de6"), tint("3c5153"), null, small);
        buttonStyle.over = tint("344449");
        buttonStyle.fontColor = Color.valueOf("f2f1eb");

        try {
            story = Story.parse(Gdx.files.internal("story.json").readString("UTF-8"));
            menu();
        } catch (RuntimeException error) {
            Gdx.app.error("Story", "Check assets/story.json", error);
            buildNovelLayout(
                "ПРОВЕРКА СЦЕНАРИЯ",
                "Ошибка в story.json",
                "",
                "Проверь идентификаторы и переходы между сценами. Подробности есть в журнале запуска.",
                null
            );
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
        settings.shadowOffsetX = 1;
        settings.shadowOffsetY = 2;
        settings.shadowColor = new Color(0, 0, 0, 0.75f);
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

    private void playMusic(String path) {
        if (path == null || path.isEmpty()) return;
        if (path.equals(currentMusicPath)) return;

        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic.dispose();
            currentMusic = null;
        }
        currentMusicPath = path;

        FileHandle file = Gdx.files.internal(path);
        if (!file.exists()) {
            Gdx.app.error("Audio", "Music file not found: " + path);
            return;
        }
        try {
            currentMusic = Gdx.audio.newMusic(file);
            currentMusic.setLooping(true);
            currentMusic.setVolume(0.6f);
            currentMusic.play();
        } catch (Exception e) {
            Gdx.app.error("Audio", "Failed to play music: " + path, e);
        }
    }

    private void playSound(String path) {
        if (path == null || path.isEmpty()) return;
        if (currentSound != null) {
            currentSound.stop();
            currentSound.dispose();
            currentSound = null;
        }
        FileHandle file = Gdx.files.internal(path);
        if (!file.exists()) {
            Gdx.app.error("Audio", "Sound file not found: " + path);
            return;
        }
        try {
            currentSound = Gdx.audio.newSound(file);
            currentSound.play(0.9f);
        } catch (Exception e) {
            Gdx.app.error("Audio", "Failed to play sound: " + path, e);
        }
    }

    private void setBackground(String backgroundPath) {
        if (backdrop != null) {
            backdrop.dispose();
            backdrop = null;
        }
        if (backgroundPath != null && !backgroundPath.isEmpty() && Gdx.files.internal(backgroundPath).exists()) {
            try {
                backdrop = new Texture(Gdx.files.internal(backgroundPath));
                backdrop.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                Image image = new Image(new TextureRegionDrawable(new TextureRegion(backdrop)), Scaling.fill);
                image.setSize(WIDTH, HEIGHT);
                stage.addActor(image);
            } catch (Exception e) {
                Gdx.app.error("AddressGame", "Failed to load background: " + backgroundPath, e);
            }
        }
    }

    private void buildNovelLayout(String title, String location, String background, String text, Runnable populateButtons) {
        stage.clear();
        setBackground(background);

        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        Table header = new Table();
        header.top().pad(18, 28, 0, 28);

        Label titleLabel = new Label(title, new Label.LabelStyle(heading, Color.valueOf("f2f1eb")));
        titleLabel.setAlignment(Align.center);
        titleLabel.setWrap(true);
        header.add(titleLabel).growX().row();

        Label locationLabel = new Label(location, new Label.LabelStyle(small, Color.valueOf("a7cfc2")));
        locationLabel.setAlignment(Align.center);
        locationLabel.setWrap(true);
        header.add(locationLabel).growX().padTop(4).row();

        root.add(header).growX().top().row();

        root.add().grow().row();

        Table bottomBar = new Table();
        bottomBar.background(tint("10171cd9"));
        bottomBar.pad(14, 24, 14, 24);

        // текст сцены с прокруткой, если он очень длинный
        Label textLabel = new Label(text, new Label.LabelStyle(body, Color.valueOf("e8ecee")));
        textLabel.setWrap(true);
        textLabel.setAlignment(Align.topLeft);

        Table textWrap = new Table();
        textWrap.top().left();
        textWrap.add(textLabel).width(540).left();

        ScrollPane textScroll = new ScrollPane(textWrap);
        textScroll.setScrollingDisabled(true, false);
        textScroll.setFadeScrollBars(false);

        bottomBar.add(textScroll).width(560).height(155).top().left().padRight(20);

        // колонка для кнопок выбора
        Table choicesTable = new Table();
        choicesTable.top().right();
        if (populateButtons != null) {
            choicesTable.defaults().width(310).minHeight(38).padBottom(6).right();
            populateButtons.run();

        }
    }


    private Table createNovelLayout(String title, String location, String background, String text) {
        stage.clear();
        setBackground(background);

        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        // сверху Название и локация без рамки
        Table header = new Table();
        header.top().pad(16, 28, 0, 28);

        Label titleLabel = new Label(title, new Label.LabelStyle(heading, Color.valueOf("f2f1eb")));
        titleLabel.setAlignment(Align.center);
        titleLabel.setWrap(true);
        header.add(titleLabel).growX().row();

        Label locationLabel = new Label(location, new Label.LabelStyle(small, Color.valueOf("a7cfc2")));
        locationLabel.setAlignment(Align.center);
        locationLabel.setWrap(true);
        header.add(locationLabel).growX().padTop(4).row();

        root.add(header).growX().top().row();

        // в центре открытый фон
        root.add().grow().row();

        // снизу полупрозрачная полоска с текстом и выборами
        Table bottomBar = new Table();
        bottomBar.background(tint("0e151ae0"));
        bottomBar.pad(14, 24, 14, 24);

        Label textLabel = new Label(text, new Label.LabelStyle(body, Color.valueOf("f0f2f2")));
        textLabel.setWrap(true);
        textLabel.setAlignment(Align.topLeft);

        Table textContainer = new Table();
        textContainer.top().left();
        textContainer.add(textLabel).width(545).left();

        ScrollPane textScroll = new ScrollPane(textContainer);
        textScroll.setScrollingDisabled(true, false);
        textScroll.setFadeScrollBars(false);

        Table choicesTable = new Table();
        choicesTable.top().right();
        choicesTable.defaults().width(310).minHeight(38).padBottom(6).right();

        ScrollPane choicesScroll = new ScrollPane(choicesTable);
        choicesScroll.setScrollingDisabled(true, false);
        choicesScroll.setFadeScrollBars(false);

        bottomBar.add(textScroll).width(565).height(160).top().left().padRight(20);
        bottomBar.add(choicesScroll).width(325).height(160).top().right();

        root.add(bottomBar).growX().height(188).bottom();

        stage.setScrollFocus(textScroll);
        return choicesTable;
    }

    private void addChoiceButton(Table choicesTable, String text, Runnable action) {
        TextButton button = new TextButton(text, buttonStyle);
        button.getLabel().setWrap(true);
        button.pad(6, 12, 6, 12);
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                action.run();
            }
        });
        choicesTable.add(button).row();
    }

    private void menu() {
        Table choices = createNovelLayout(
            "Addresatus Incognitus",
            "ИНТЕРАКТИВНЫЙ ТРИЛЛЕР",
            "backGrounds/park1.png",
            "По дороге со смены ты находишь в парке чужой паспорт. До адреса из документа всего два квартала."
        );

        String last = save.getString(SAVE_KEY, "");
        if (!last.isEmpty()) {
            try {
                story.get(last);
                addChoiceButton(choices, "Продолжить", () -> showScene(last));
            } catch (IllegalArgumentException outdatedSave) {
                save.remove(SAVE_KEY);
                save.flush();
            }
        }
        addChoiceButton(choices, "Новая история", () -> showScene(Story.START));
        addChoiceButton(choices, "Выход", this::exit);
    }

    private void showScene(String id) {
        Story.Scene scene = story.get(id);
        save.putString(SAVE_KEY, id);
        save.flush();

        // Видео имеет свою звуковую дорожку. Не запускаем одновременно MP3 и кадры.
        if (!scene.video.isEmpty()) {
            if (currentSound != null) currentSound.stop();
            if (currentMusic != null) currentMusic.stop();
            currentMusicPath = "";
            movieScene = scene;
            movie = new Movie();
            buffering = 0;
            try {
                movie.start(scene.video);
                stage.clear();
                movieImage = new Image();
                movieImage.setScaling(Scaling.fit);
                movieImage.setBounds(0, 0, WIDTH, HEIGHT);
                stage.addActor(movieImage);
                Table controls = new Table();
                controls.setBounds(WIDTH - 190, 12, 180, 44);
                controls.defaults().size(170, 40);
                addChoiceButton(controls, "Пропустить", () -> finishMovie());
                stage.addActor(controls);
                return;
            } catch (Exception | LinkageError error) {
                Gdx.app.error("Video", scene.video, error);
                finishMovie();
                return;
            }
        }
        openDialogue(scene);
    }

    private void openDialogue(Story.Scene scene) {
        playMusic(scene.music);
        playSound(scene.sound);
        renderMainScene(scene);
    }

    private void updateMovie(float delta) {
        try {
            Texture texture = movie.frame();
            if (movie.finished) {
                finishMovie();
                return;
            }
            // При ошибке декодирования не запускаем альтернативный проигрыватель.
            if (texture == null) {
                buffering += delta;
                if (buffering > 5) finishMovie();
                return;
            }
            buffering = 0;
            if (movieImage.getDrawable() == null ||
                ((TextureRegionDrawable) movieImage.getDrawable()).getRegion().getTexture() != texture) {
                movieImage.setDrawable(new TextureRegionDrawable(texture));
            }
        } catch (Exception | LinkageError error) {
            Gdx.app.error("Video", movieScene.video, error);
            finishMovie();
            return;
        }
    }

    private void finishMovie() {
        if (movie == null) return;
        Story.Scene scene = movieScene;
        Movie old = movie;
        movie = null;
        movieScene = null;
        movieImage = null;
        old.dispose();
        openDialogue(scene);
    }

    @Override public void pause() { if (movie != null) movie.pause(); }
    @Override public void resume() { if (movie != null) movie.resume(); }

    private void renderMainScene(Story.Scene scene) {
        Table choices = createNovelLayout(scene.title, scene.location, scene.background, scene.text);
        for (Story.Choice choice : scene.choices) {
            addChoiceButton(choices, choice.label, () -> showScene(choice.next));
        }
        if (scene.choices.isEmpty()) {
            addChoiceButton(choices, "Пройти заново", () -> showScene(Story.START));
        }
        addChoiceButton(choices, "В меню", this::menu);
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        if (movie != null) updateMovie(delta);

        Gdx.gl.glClearColor(0.047f, 0.071f, 0.09f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        if (movie != null) movie.dispose();
        stage.dispose();
        if (backdrop != null) backdrop.dispose();
        if (currentMusic != null) currentMusic.dispose();
        if (currentSound != null) currentSound.dispose();
        pixel.dispose();
        body.dispose();
        heading.dispose();
        small.dispose();
    }

    private void exit() {
        Gdx.app.exit();
    }
}
