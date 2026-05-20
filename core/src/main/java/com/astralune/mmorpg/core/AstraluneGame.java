package com.astralune.mmorpg.core;

import com.badlogic.gdx.Game;

public class AstraluneGame extends Game {
    @Override
    public void create() {
        setScreen(new WorldScreen());
    }
}
