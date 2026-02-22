package es.tipolisto.space.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Array.*;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.TimeUtils;



import java.util.Iterator;

import es.tipolisto.space.MyGame;
import es.tipolisto.space.entities.Enemy;
import es.tipolisto.space.entities.MotherShip;

public class GameScreen extends Screens{
    MyGame game;
    //La clase Texture representa una imagen que se almacena en la memoria ram de video
    private Texture textureFondo;
    private Texture texturePlayer;
    private Texture textureEnemy;
    private Texture textureMotheShip;
    private Texture textureShot;
    private Texture textureBombEnemy;
    private Texture textureDeath;
    private TextureRegion textureRegionDeath;
    private Animation animationDeath;
    private boolean animationAllow;
    private float deathX,deathY;
    private float duracion=0;
    //Necesitamos la clase Rectangule para poner unas posiciones x e y
    private Rectangle player;
    private Rectangle fondo;
    private int playerPoints;
    private int playerLives;
    private Array<Enemy> enemies;
    //private Rectangle motherShip;
    private MotherShip motherShip;
    private Array<Rectangle> shots;
    private Array<Rectangle> bombsEnemy;
    private ArrayIterator<Rectangle> iteratorShots;

    //Las cámaras son las ventanas virtuales a nuestro juego
    private OrthographicCamera camera;
    //Efectos de sonido
    private Sound shotSound;
    private Sound enemyExplosion;
    //música del juego
    private Music music;
    private boolean musicEnabled;

    private int level;
    private long time;
    private long lastTime;
    private long lastShotTime;
    private long lastBombTime;
    private int endLevel;
    public GameScreen(MyGame game){
        this.game=game;
        lastTime= TimeUtils.nanoTime();
        lastShotTime=TimeUtils.nanoTime();
        lastBombTime=TimeUtils.nanoTime();
        endLevel=7;
        musicEnabled=true;
        /**
         * Cargamos los assets
         */
        textureFondo = new Texture(Gdx.files.internal("fondo2.png"));
        texturePlayer = new Texture(Gdx.files.internal("player.png"));
        textureMotheShip = new Texture(Gdx.files.internal("mothership.png"));
        textureEnemy = new Texture(Gdx.files.internal("enemy.png"));
        textureShot = new Texture(Gdx.files.internal("disparo.png"));
        textureBombEnemy = new Texture(Gdx.files.internal("bomba.png"));
        textureDeath = new Texture(Gdx.files.internal("death.png"));
        textureRegionDeath=new TextureRegion(textureDeath, textureDeath.getWidth(), textureDeath.getHeight());
        TextureRegion arrayFotosDeathMultidimensional[][]=textureRegionDeath.split(textureDeath.getWidth()/ 12, textureDeath.getHeight());
        TextureRegion arrayFotosDeath[]=new TextureRegion[arrayFotosDeathMultidimensional.length*arrayFotosDeathMultidimensional[0].length];
        int indice=0;
        for(int i=0;i<arrayFotosDeathMultidimensional.length;i++){
            for(int j=0;j<arrayFotosDeathMultidimensional[i].length;j++){
                arrayFotosDeath[indice++]=arrayFotosDeathMultidimensional[i][j];
            }
        }
        animationDeath=new Animation(0.2f,arrayFotosDeath);


        /**
         * Fin de carga de assets
         */
        //Crear rectangulo para representar el scroll del fondo
        fondo=new Rectangle();
        fondo.x=0;
        fondo.y=0;
        //crear un rectángulo para representar lógicamente al player
        player = new Rectangle();
        player.height=texturePlayer.getHeight();
        player.width=texturePlayer.getWidth();
        player.x=game.worldWidth/2 - player.width/2;
        player.y=20;
        playerPoints=0;
        playerLives=5;
        //Creamos el array de disparos para que al pulsar espacio se vayan creando
        shots = new Array<Rectangle>();
        //Creamos la mothership
        motherShip=new MotherShip(game);
        //creamos los enemigos
        enemies = new Array<Enemy>();
        createEnemies(5);
        //Creamos las bombas el enemigo
        bombsEnemy = new Array<Rectangle>();

        // Crea la cámara y la SpriteBatch
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 480);
        game.batch = new SpriteBatch();
        level=1;

		// carga el efecto de sonido de gota y la "música" de fondo de lluvia
		shotSound = Gdx.audio.newSound(Gdx.files.internal("laser.wav"));
		//shotSound.setVolume(0,0.1f);
		enemyExplosion = Gdx.audio.newSound(Gdx.files.internal("explosion.wav"));
		music = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));
		//iniciar la reproducción de la música de fondo inmediatamente
        if (musicEnabled){
            music.setLooping(true);
            music.setVolume(0.1f);
            music.play();
        }
;

    }

    @Override
    public void render(float delta) {

        if (TimeUtils.nanoTime()-lastTime>1000000000){
            time++;
            lastTime=TimeUtils.nanoTime();
        }
        if (playerLives<=0){
            if (musicEnabled){
                music.stop();
            }

            game.setScreen(new MenuScreen(game));
        }
        inputSystem();
        colissionSystem();
        ScreenUtils.clear(1, 0, 0, 1);
        // tell the camera to update its matrices.
        camera.update();
        //Le decimos al spriteBach que use el sistema de coordenadas especificado por la cámara
        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        game.batch.draw(textureFondo, fondo.x, fondo.y);
        game.batch.draw(texturePlayer, player.x, player.y);
        //Movemos el fondo
        fondo.y-=1;
        if (fondo.y==-600) fondo.y=0;
        /*******************************
         *         MotherShip
         ******************************/
        if (level>endLevel){
            if (motherShip.x>=game.worldWidth-motherShip.getWidth())motherShip.setDirection(7);
            else if (motherShip.x<=0)motherShip.setDirection(3);
            if (motherShip.getDirection()==3) motherShip.x++;
            else motherShip.x--;
            game.batch.draw(textureMotheShip, motherShip.x, motherShip.y);
            if (time % 2==0) createBombMotherShip(motherShip);
            //System.out.println(" "+time % 2);
        }

        /*******************************
         *        Final MotherShip
         ******************************/
        /*******************************
         *         enemigos
         ******************************/
        if (level>=endLevel){
            enemies.clear();
        }else{
            for (Iterator<Enemy> iteratorEnemy = enemies.iterator(); iteratorEnemy.hasNext(); ) {
                Enemy enemy=iteratorEnemy.next();
                updateEnemy(enemy);
                if(enemy.y < 0) iteratorEnemy.remove();
                game.batch.draw(textureEnemy, enemy.x, enemy.y);
                if (enemy.overlaps(player)){
                    iteratorEnemy.remove();
                    deathPlayer();
                }
                //Comprobaamos si ya es la hora de crear una nueva bomba
                long nanoTime=TimeUtils.nanoTime()/1000000000;
                long nanoTimeBomb=enemy.getLastTimeCreateBomb()/1000000000;
                if(nanoTime - nanoTimeBomb >2 ){
                    createBombEnemy(enemy);
                    enemy.setLastTimeCreateBomb(TimeUtils.nanoTime());
                }
            }
        }


        if (enemies.size<=0 && level<=endLevel){
            createEnemies(2*level);
            level++;
        }
        /*******************************
         *        Final enemigos
         ******************************/

        /*******************************
         *         Shots
         ******************************/
        for (Iterator<Rectangle> iteratorShot = shots.iterator(); iteratorShot.hasNext(); ) {
            Rectangle shot=iteratorShot.next();
            updateShot(shot);
            if (shot.y>=game.worldHeight || shot.y<=0) iteratorShot.remove();
            if (shot.x>=game.worldWidth || shot.x<=0) iteratorShot.remove();
            game.batch.draw(textureShot, shot.x, shot.y);
            for (Iterator<Enemy> iteratorEnemy = enemies.iterator(); iteratorEnemy.hasNext(); ) {
                Rectangle enemy = iteratorEnemy.next();
                if(shot.overlaps(enemy)) {
                    deathX=enemy.x;
                    deathY=enemy.y;
                    animationAllow=true;
                    iteratorShot.remove();
                    iteratorEnemy.remove();
                    playerPoints+=10;
                    enemyExplosion.stop();
                    long id=enemyExplosion.play(1.0f);
                    enemyExplosion.setVolume(id,  0.1f);
                }
            }
        }
        /*******************************
         *        Final shots
         ******************************/
        /*******************************
         *        Bombas enemigos
         ******************************/
        for (Iterator<Rectangle> iteratorBombEnemy = bombsEnemy.iterator(); iteratorBombEnemy.hasNext(); ) {
            Rectangle bombEnemy=iteratorBombEnemy.next();
            updateBomb(bombEnemy);
            if (bombEnemy.y>=game.worldHeight || bombEnemy.y<=0) iteratorBombEnemy.remove();
            game.batch.draw(textureBombEnemy, bombEnemy.x, bombEnemy.y);
            //Colsiión de las bombas con el player
            if(bombEnemy.overlaps(player)) {
                iteratorBombEnemy.remove();
                deathPlayer();
            }
        }
        /*******************************
         *    Final bombas enemigos
         ******************************/

        /*duracion+=Gdx.graphics.getDeltaTime();
        TextureRegion frame= (TextureRegion) animationDeath.getKeyFrame(duracion, true);
        game.batch.draw(frame,100,150);*/
        animeDeath();


        game.font.draw(game.batch,"Level: "+level,10,game.worldHeight-10);
        game.font.draw(game.batch,"Points: "+playerPoints,10,game.worldHeight-30);
        game.font.draw(game.batch,"Lives: "+playerLives,10,game.worldHeight-50);
        game.font.draw(game.batch," "+time,10,game.worldHeight-70);



        game.batch.end();
    }

    @Override
    public void dispose() {
        textureFondo.dispose();
        textureEnemy.dispose();
        textureMotheShip.dispose();
        texturePlayer.dispose();
        shotSound.dispose();
        enemyExplosion.dispose();
        if(musicEnabled) music.dispose();
    }

    private void inputSystem(){
        //Primero le preguntamos al módulo de entrada si la pantalla está actualmente tocada (o si se presiona un botón del mouse)
        if(Gdx.input.isTouched()) {
            //queremos transformar las coordenadas del tacto / mouse al sistema de coordenadas de nuestra cámara,
            // // esto es necesario poque según la plataforma el sistema de coordenadas puede ser diferente
            Vector3 touchPos = new Vector3();
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(touchPos);
            //Cambiamos las corrdenadas del cubo a las del toque
            player.x = touchPos.x - player.width / 2;
            player.y = touchPos.y - player.height / 2;
        }
        //deltaTime lo utilzamos para hacer un movimiento continuo
        if(Gdx.input.isKeyPressed(Input.Keys.LEFT)) player.x -= 200 * Gdx.graphics.getDeltaTime();
        if(Gdx.input.isKeyPressed(Input.Keys.RIGHT)) player.x += 200 * Gdx.graphics.getDeltaTime();
        if(Gdx.input.isKeyPressed(Input.Keys.DOWN)) player.y -= 200 * Gdx.graphics.getDeltaTime();
        if(Gdx.input.isKeyPressed(Input.Keys.UP)) player.y += 200 * Gdx.graphics.getDeltaTime();
        if(Gdx.input.isKeyPressed(Input.Keys.SPACE)) createShot();
    }

    private void colissionSystem(){
        // Chequeamos los bordes de la pantalla
        if(player.x < 0) player.x = 0;
        if(player.x > game.worldWidth - player.width) player.x = game.worldWidth - player.width;
        if(player.y < 0) player.y = 0;
        if(player.y > game.worldHeight - player.height) player.y = game.worldHeight - player.height;
    }
    private void deathPlayer(){
        playerLives-=1;
        player.x=game.worldWidth/2 - player.width/2;
        player.y=20;
        enemyExplosion.stop();
        long id=enemyExplosion.play(1.0f);
        enemyExplosion.setVolume(id,  0.1f);
    }
    private void createEnemies(int size){
        for (int i=0; i<size;i++){
            createEnemy();

        }
    }

    private void createEnemy() {
        Enemy enemy=new Enemy(game);
        //Agrega el rectágulo al Array (es un array especial de libgdx) de gotas de lluvia
        enemies.add(enemy);
        enemy.setLastTimeCreateBomb(TimeUtils.nanoTime()-enemies.size*1000000000);
    }
    private void createShot() {
        //Tans solo se podrán crear 5 disparos seguidos
        if(TimeUtils.nanoTime() - lastShotTime > 500000000){
            //Instancia un nuevo rectágulo
            Rectangle shot = new Rectangle();
            //Lo establece en una posición en el borde superior de la pantalla
            shot.x = player.x+player.width/2;
            shot.y = player.y;
            shot.width = textureShot.getWidth();
            shot.height = textureShot.getHeight();
            //Agrega el rectágulo al Array (es un array especial de libgdx) de gotas de lluvia
            shots.add(shot);
            long id=shotSound.play(2.0f);
            shotSound.setVolume(id,  0.1f);
            //Guardamos la hora de creación para que no se cree un nuevo disparo hasta pasado 1 segundo
            lastShotTime = TimeUtils.nanoTime();
        }
    }
    private void createBombEnemy(Enemy enemy) {
        Rectangle bombEnemy=new Rectangle();
        bombEnemy.x=enemy.x+enemy.width/2;
        bombEnemy.y=enemy.y-enemy.height;
        bombsEnemy.add(bombEnemy);
    }
    private void createBombMotherShip(MotherShip motherShip) {
        if(TimeUtils.nanoTime() - lastBombTime > 100000000) {
            Rectangle bombEnemy = new Rectangle();
            bombEnemy.x = motherShip.x + motherShip.width / 2;
            bombEnemy.y = motherShip.y - motherShip.height;
            bombsEnemy.add(bombEnemy);
            lastBombTime = TimeUtils.nanoTime();
        }
    }

    private void updateEnemy(Enemy enemy){
        if (enemy.x>=game.worldWidth-enemy.getWidth())enemy.setDirection(7);
        else if (enemy.x<=0)enemy.setDirection(3);

        if (enemy.getDirection()==3) enemy.x++;
        else enemy.x--;

        enemy.y--;
    }

    private void updateShot(Rectangle shot){
        shot.y+=10;
    }
    private void updateBomb(Rectangle bomb){
        bomb.y-=4;
    }
    int contador=0;
    private void animeDeath(){
        if (animationAllow){
            while (contador<12){
                contador+=Gdx.graphics.getDeltaTime();
                TextureRegion frame= (TextureRegion) animationDeath.getKeyFrame(contador, true);
                game.batch.draw(frame,deathX,deathY);
                contador++;
            }
            if (contador>=12){
                animationAllow=false;
                contador=0;
            }
        }





    }
}

