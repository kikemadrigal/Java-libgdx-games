package es.tipolisto.space.entities;

import static com.sun.org.apache.xalan.internal.xsltc.compiler.util.Type.Int;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

import es.tipolisto.space.MyGame;

public class Enemy extends Rectangle {
    MyGame game;
    private int direction;
    private int array[]=new int[2];
    private long lastTimeCreateBomb;
    //private float x_start;
    //private float y_start;
    public Enemy(MyGame game){
        this.game=game;
        x = MathUtils.random(0, game.worldWidth-width);
        y = MathUtils.random(200, 440);
        y+=300;
        width = 32;
        height = 32;
        array[0]=3;
        array[1]=7;
        //Obtenemos un número aleatorio entre 0 y 1 y nos devolverá o el 3 o el 7
        int random=MathUtils.random(0, 1);
        this.direction=array[random];
        //this.x_start=0;
        //this.y_start=y-300;
    }
    public int getDirection(){
        return direction;
    }
    public void setDirection(int direction){
        this.direction=direction;
    }
    public long getLastTimeCreateBomb(){
        return lastTimeCreateBomb;
    }
    public void setLastTimeCreateBomb(long time){
        this.lastTimeCreateBomb=time;
    }
}
