package es.tipolisto.space.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

import es.tipolisto.space.MyGame;

public class SplashScreen extends Screens{
    private MyGame game;
    private OrthographicCamera camera;
    private Texture textureFondoMenu;
    private Rectangle fondoMenu;
    public SplashScreen(MyGame myGame){
        this.game =myGame;
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 480);
        textureFondoMenu=new Texture(Gdx.files.internal("fondo-menu3.png"));
        fondoMenu=new Rectangle();
        fondoMenu.x=100;
        fondoMenu.y=-200;
        fondoMenu.width=textureFondoMenu.getWidth();
        fondoMenu.height=textureFondoMenu.getHeight();
    }

    @Override
    public void render(float delta) {
        if (fondoMenu.y<=200) fondoMenu.y+=5;
        else{
            try{
                Thread.sleep(3000);
                game.setScreen(new MenuScreen(game));
            }catch(Exception ex){}
        }

        ScreenUtils.clear(0, 0, 1f, 1);

        camera.update();
        game.batch.setProjectionMatrix(camera.combined);

        game.batch.begin();
        game.batch.draw(textureFondoMenu,fondoMenu.x,fondoMenu.y,fondoMenu.width,fondoMenu.height);
        game.font.draw(game.batch,"VIDEO RAM : 1 Gbutes",fondoMenu.x+100,fondoMenu.y-20 );
        game.font.draw(game.batch,"USER  RAM : 4 Gbutes",fondoMenu.x+100,fondoMenu.y-40 );
        game.batch.end();


        /*if (Gdx.input.isTouched()) {
            game.setScreen(new MenuScreen(game));
            dispose();
        }*/

    }


}
