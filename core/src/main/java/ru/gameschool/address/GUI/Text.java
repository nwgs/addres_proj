package ru.gameschool.address.GUI;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Text extends TextButton{

    BitmapFont font;
    String text;

    public Text(BitmapFont font, float x, float y) {
        super(font, x, y);
        this.font = font;
        this.text = "";
    }

    public Text(BitmapFont font, float x, float y, String text){
        this(font, x, y);

        GlyphLayout layout = new GlyphLayout(font, text);
        width = layout.width;
        height = layout.height;
    }

    public void setText(String text){
        this.text = text;
        GlyphLayout layout = new GlyphLayout(font, text);
        width = layout.width;
        height = layout.height;
    }

    @Override
    public void draw(SpriteBatch batch){font.draw(batch, text, x, y);}

    @Override
    public void dispose(){font.dispose();}

}
