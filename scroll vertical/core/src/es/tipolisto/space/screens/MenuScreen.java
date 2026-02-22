package es.tipolisto.space.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import es.tipolisto.space.Assets;
import es.tipolisto.space.MyGame;

public class MenuScreen extends Screens{
    private MyGame game;
    private OrthographicCamera camera;
    private Texture textureFondoMenu;
    private Rectangle fondoMenu;
    Stage stage;
    public MenuScreen(MyGame myGame){
        this.game =myGame;
        stage=new Stage(new FitViewport(800,480));
        /*camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 480);
        textureFondoMenu=new Texture(Gdx.files.internal("nemesis4.png"));
        fondoMenu=new Rectangle();
        fondoMenu.x=100;
        fondoMenu.y=-game.worldHeight-textureFondoMenu.getHeight();
        fondoMenu.width=textureFondoMenu.getWidth();
        fondoMenu.height=textureFondoMenu.getHeight();*/
        ScreenUtils.clear(1f, 1f, 1f, 1);
        Table table = new Table();
        table.defaults().expandY().fillY();
        table.setPosition(game.worldWidth/2,game.worldHeight-100);


        Label label=new Label("MSX Murcia 2021", Assets.labelStyle);
        //label.setSize(200,50);
        //label.setPosition(200,game.worldHeight-100);
        //label.setWrap(true);
        table.row().padTop(15).height(50);
        table.add(label).fillX();


        final TextButton button = new TextButton("START GAME", Assets.txButtonStyle);
        table.row().padTop(15).height(50);
        table.add(button).fillX();
        button.addListener(new ChangeListener() {
            public void changed (ChangeEvent event, Actor actor) {
                System.out.println("Clicked! Is checked: " + button.isChecked());
                //on.setText("Good job!");
                game.setScreen(new GameScreen(game));
                dispose();
            }
        });
        //bt.setSize(200,50);
        //bt.setPosition(300,280);


        TextButton button2 = new TextButton("RECORDS", Assets.txButtonStyle);
        table.row().padTop(15).height(50);
        table.add(button2).fillX();

        //stage.addActor(bt);
        //stage.addActor(label);
        //table.pack();
        stage.addActor(table);


    }

    @Override
    public void render(float delta) {


        ScreenUtils.clear(0f, 0f, 0f, 1);

        stage.act();
        stage.draw();



        if (Gdx.input.isTouched()) {
            game.setScreen(new GameScreen(game));
            dispose();
        }
    }


}
