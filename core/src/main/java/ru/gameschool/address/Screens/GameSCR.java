package ru.gameschool.address.Screens;

import com.badlogic.gdx.ScreenAdapter;

import ru.gameschool.address.Game_Logic.Main;

public class GameSCR extends ScreenAdapter{

    Main main;
    private final String startSceneId;


    public GameSCR(Main main, String startSceneId){
        this.main = main;
        this.startSceneId = startSceneId;
    }
}
