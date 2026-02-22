package es.tipolisto.space.entities;

import com.badlogic.gdx.math.Rectangle;

import es.tipolisto.space.MyGame;

public class MotherShip extends Rectangle {
    private MyGame game;
    private int direction;
    public MotherShip(MyGame game){
        this.game=game;
        width=128;
        height=64;
        x=game.worldHeight/2 - height/2;
        y=game.worldHeight-height;
        direction=3;
    }
    public int getDirection(){
        return direction;
    }
    public void setDirection(int direction){
        this.direction=direction;
    }
}
