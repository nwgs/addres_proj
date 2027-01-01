package ru.gameschool.address.GUI;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;

public class TextButton implements Disposable {
    BitmapFont font;
    float x;
    float y;
    float width;
    float height;
    String text;

    public TextButton(BitmapFont font, float x, float y, float width, float height, String text){
        this.font = font;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.text = text;

    }

    public TextButton(BitmapFont font, float x, float y){
        this.font = font;
        this.x = x;
        this.y = y;
    }

    public boolean isHit(float tX, float tY){return false;}

    public void draw(SpriteBatch batch){}

    @Override
    public void dispose(){}
}
