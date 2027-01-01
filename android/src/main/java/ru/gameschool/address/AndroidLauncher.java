package ru.gameschool.address;

import android.os.Bundle;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;

import ru.gameschool.address.Game_Logic.AddressGame;

public class AndroidLauncher extends AndroidApplication {
    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useImmersiveMode = true;
        initialize(new AddressGame(), config);
    }
}
