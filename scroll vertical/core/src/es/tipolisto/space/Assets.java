package es.tipolisto.space;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;

public class Assets {



    public static TextButton.TextButtonStyle txButtonStyle;
    public static Label.LabelStyle labelStyle;
    public static ScrollPane.ScrollPaneStyle scrollPaneStyle;

    public static void load(MyGame game) {


        TextureAtlas atlas = new TextureAtlas(Gdx.files.internal("data/ui.txt"));

        txButtonStyle = new TextButton.TextButtonStyle(new NinePatchDrawable(
                atlas.createPatch("bt")), new NinePatchDrawable(
                atlas.createPatch("btDown")), null, game.font);

        labelStyle = new Label.LabelStyle(game.font, Color.WHITE);

        NinePatchDrawable knob = new NinePatchDrawable(
                atlas.createPatch("scroll"));
        scrollPaneStyle = new ScrollPane.ScrollPaneStyle(null, knob, knob, knob, knob);
    }

}