package es.tipolisto.drop.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.TimeUtils;

import java.util.Iterator;

import es.tipolisto.drop.Drop;

public class GameScreen implements Screen {
    final Drop game;
    //La clase Texture representa una imagen que se almacena en la memoria ram de video
    private Texture dropImage;
    private Texture bucketImage;
    private Sound dropSound;
    private Music rainMusic;
    //Las cámaras son las ventanas virtuales a nuestro juego
    private OrthographicCamera camera;
    //Para que nuestro cubo y gotas de lluvia puedan tener una posición x e y y un ancho y alto tenemos que echar mano de un objeto rectánulo
    //Agregue esta importación y NO la de la biblioteca estándar: import com.badlogic.gdx.math.Rectangle;
    private Rectangle bucket;
    //Array de rectángulos para representar las gotas
    private Array<Rectangle> raindrops;
    private long lastDropTime;
    private int points;
    private int lives;
    public GameScreen(Drop game){
        this.game=game;
        this.points=0;
        this.lives=5;
        // load the images for the droplet and the bucket, 64x64 pixels each
        // cargue las imágenes para la gota y el cubo, 64x64 píxeles cada una
        dropImage = new Texture(Gdx.files.internal("droplet.png"));
        bucketImage = new Texture(Gdx.files.internal("bucket.png"));

        // load the drop sound effect and the rain background "music"
        // carga el efecto de sonido de gota y la "música" de fondo de lluvia
        dropSound = Gdx.audio.newSound(Gdx.files.internal("drop.wav"));
        rainMusic = Gdx.audio.newMusic(Gdx.files.internal("rain.mp3"));

        // start the playback of the background music immediately
        //iniciar la reproducción de la música de fondo inmediatamente
        rainMusic.setLooping(true);
        rainMusic.play();

        // create the camera and the SpriteBatch
        // Crea la cámara y la SpriteBatch
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 480);


        // create a Rectangle to logically represent the bucket
        //crear un rectángulo para representar lógicamente el cubo
        bucket = new Rectangle();
        bucket.x = 800 / 2 - 64 / 2; // center the bucket horizontally
        bucket.y = 20; // bottom left corner of the bucket is 20 pixels above the bottom screen edge
        bucket.width = 64;
        bucket.height = 64;

        // create the raindrops array and spawn the first raindrop
        raindrops = new Array<Rectangle>();
        spawnRaindrop();
    }

    private void spawnRaindrop() {
        //Instancia un nuevo rectágulo
        Rectangle raindrop = new Rectangle();
        //Lo establece en una posición en el borde superior de la pantalla
        raindrop.x = MathUtils.random(0, 800-64);
        raindrop.y = 480;
        raindrop.width = 64;
        raindrop.height = 64;
        //Agrega el rectágulo al Array (es un array especial de libgdx) de gotas de lluvia
        raindrops.add(raindrop);
        lastDropTime = TimeUtils.nanoTime();
    }

    @Override
    public void show() {

    }

    @Override
    public void render(float delta) {
        // clear the screen with a dark blue color. The
        // arguments to clear are the red, green
        // blue and alpha component in the range [0,1]
        // of the color to be used to clear the screen.
        ScreenUtils.clear(0, 0, 0.2f, 1);

        // tell the camera to update its matrices.
        camera.update();

        // tell the SpriteBatch to render in the
        // coordinate system specified by the camera.
        //Le decimos al spriteBach que use el sistema de coordenadas especificado por la cámara
        game.batch.setProjectionMatrix(camera.combined);

        // begin a new batch and draw the bucket and
        // all drops
        //Como openGL necesita que le digamos todas las imágenes a renderizar a la vez tenemos que carga un batch:
        game.batch.begin();
        game.batch.draw(bucketImage, bucket.x, bucket.y);
        for(Rectangle raindrop: raindrops) {
            game.batch.draw(dropImage, raindrop.x, raindrop.y);
        }
        HUD();
        //Una vez llamemos a batch.end enviará a openGL todas las solicitudes de renderizado
        game.batch.end();

        // process user input
        //Primero le preguntamos al módulo de entrada si la pantalla está actualmente tocada (o si se presiona un botón del mouse)
        if(Gdx.input.isTouched()) {
            //queremos transformar las coordenadas del tacto / mouse al sistema de coordenadas de nuestra cámara,
            // // esto es necesario poque según la plataforma el sistema de coordenadas puede ser diferente
            Vector3 touchPos = new Vector3();
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(touchPos);
            //Cambiamos las corrdenadas del cubo a las del toque
            bucket.x = touchPos.x - 64 / 2;
        }
        //deltaTime lo utilzamos para hacer un movimiento continuo
        if(Gdx.input.isKeyPressed(Input.Keys.LEFT)) bucket.x -= 200 * Gdx.graphics.getDeltaTime();
        if(Gdx.input.isKeyPressed(Input.Keys.RIGHT)) bucket.x += 200 * Gdx.graphics.getDeltaTime();

        // make sure the bucket stays within the screen bounds
        if(bucket.x < 0) bucket.x = 0;
        if(bucket.x > 800 - 64) bucket.x = 800 - 64;

        // check if we need to create a new raindrop
        //Si ha pasdo un segundo llamamos al método aprecerGotasDeLluvia()
        if(TimeUtils.nanoTime() - lastDropTime > 1000000000) spawnRaindrop();

        // move the raindrops, remove any that are beneath the bottom edge of
        // the screen or that hit the bucket. In the latter case we play back
        // a sound effect as well.
        for (Iterator<Rectangle> iter = raindrops.iterator(); iter.hasNext(); ) {
            Rectangle raindrop = iter.next();
            raindrop.y -= 200 * Gdx.graphics.getDeltaTime();
            if(raindrop.y + 64 < 0){
                iter.remove();
                lives -=1;
                if (lives<=0){
                    game.setScreen(new MainMenuScreen(game));
                    dispose();
                }
            }
            if(raindrop.overlaps(bucket)) {
                dropSound.play();
                iter.remove();
                points +=10;
            }
        }
    }

    private void HUD(){
        game.font.draw(game.batch, "Ponits: "+points+" Lives:"+lives, 20, game.height-10);
    }

    @Override
    public void resize(int width, int height) {

    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
        dropImage.dispose();
        bucketImage.dispose();
        dropSound.dispose();
        rainMusic.dispose();
    }
}
