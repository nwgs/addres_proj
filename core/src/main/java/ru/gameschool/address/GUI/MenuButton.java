package ru.gameschool.address.GUI;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class MenuButton extends TextButton{

    Texture texture;
    BitmapFont font;
    float tX;
    float tY;
    String text;

    public MenuButton(String pathToTexture, BitmapFont font, float x, float y, String text, float width, float height) {
        super(font, x, y, width, height, text);

        texture = new Texture(pathToTexture);
        this.font = font;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.text = text;

        GlyphLayout layout = new GlyphLayout(font, text);
        float tWidth = layout.width;
        float tHeight = layout.height;

        tX = x + (width - tWidth) / 2;
        tY = y + (height + tHeight) / 2;
    }

    @Override
    public void draw(SpriteBatch batch){
        batch.draw(texture, x, y, width, height);
        if (font != null) font.draw(batch, text, tX, tY);
    }

    @Override
    public boolean isHit(float tX, float tY){
        return tX >= x && tX <= x + width && tY >= y && tY <= y + height;
    }

    @Override
    public void dispose(){
        texture.dispose();
    }
}
