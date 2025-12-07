package com.example.clickergame;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    TextView txtScore, txtTapPower, txtMultiplier;
    Button btnClick, btnUpgrade, btnTapPower, btnMultiplier;

    int score = 0;
    int perClick = 1;
    int upgradeCost = 50;

    int tapPower = 1;
    int tapPowerCost = 50;

    int multiplier = 1;
    int multiplierCost = 200;

    int critChance = 10;
    int critMultiplier = 10;

    SharedPreferences prefs;

    Handler handler = new Handler();
    Runnable autoIncrement;

    ImageView imgBackground;
    Handler bgHandler = new Handler();
    int index = 0;

    int[] backgrounds = {
            R.drawable.bg_spring_day,
            R.drawable.bg_spring_night,
            R.drawable.bg_summer_day,
            R.drawable.bg_summer_night,
            R.drawable.bg_autum_day,
            R.drawable.bg_autum_night,
            R.drawable.bg_winter_day,
            R.drawable.bg_winter_night
    };

    int combo = 0;

    long lastTapTime = 0;

    Handler comboHandler = new Handler();

    private void spawnParticleEffect(float x, float y)
    {
        int particleCount = 30;

        for(int i = 0; i < particleCount; i++ )
        {
            ImageView particle = new ImageView(this);
            particle.setImageResource(R.drawable.particle_circle);

            int size = 20;
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(size, size);
            particle.setLayoutParams(params);

            ViewGroup root = findViewById(android.R.id.content);
            root.addView(particle);

            particle.setX(x);
            particle.setY(y);

            float dx = (float) (Math.random() * 600 - 250);
            float dy = (float) (Math.random() * 600 - 250);

            particle.animate()
                    .x(x + dx)
                    .y(y + dy)
                    .alpha(0f)
                    .setDuration(500)
                    .withEndAction(() -> root.removeView(particle))
                    .start();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        txtScore = findViewById(R.id.txtScore);
        txtTapPower = findViewById(R.id.txtTapPower);
        txtMultiplier = findViewById(R.id.txtMultiplier);

        btnClick = findViewById(R.id.btnClick);
        btnUpgrade = findViewById(R.id.btnUpgrade);
        btnTapPower = findViewById(R.id.btnTapPower);
        btnMultiplier = findViewById(R.id.btnMultiplier);

        imgBackground = findViewById(R.id.imgBackground);


        prefs = getSharedPreferences("gameData", MODE_PRIVATE);
        score = prefs.getInt("score", 0);
        perClick = prefs.getInt("perClick", 1);


        Animation bounce = AnimationUtils.loadAnimation(this, R.anim.anim);
        Animation pop = AnimationUtils.loadAnimation(this, R.anim.score_pop);

        bgHandler.post(changeBackground);

        btnUpgrade.setText("Upgrade (+1) - Cost: " + upgradeCost);
        btnTapPower.setText("Tap Power (+1) - Cost: " + tapPowerCost);
        btnMultiplier.setText("Multiplier (+1) - Cost: " + multiplierCost);

        comboHandler.post(resetComboRunnable);

        btnClick.setOnClickListener(v -> {

            v.startAnimation(bounce);

            int[] location = new int[2];
            btnClick.getLocationOnScreen(location);

            float x = location[0] + btnClick.getWidth() / 2f;
            float y = location[1] + btnClick.getHeight() / 2f;

            spawnParticleEffect(x, y);

            long now = System.currentTimeMillis();
            if (now - lastTapTime <= 1500) {
                combo++;
            } else {
                combo = 1;
            }
            lastTapTime = now;


            double comboBonus = 1 + (combo * 0.10);

            int roll = (int) (Math.random() * 100) + 1;
            int gain;

            if (roll <= critChance) {
                gain = (int) (tapPower * multiplier * critMultiplier * comboBonus);
                showFloatingText("CRIT x" + combo + " +" + gain);
            } else {
                gain = (int) (tapPower * multiplier * comboBonus);
                showFloatingText("+" + gain + " (x" + combo + ")");
            }

            score += gain;

            updateUI();
            saveData();
            txtScore.startAnimation(pop);
        });


        // PER CLICK UPGRADE BUTTON
        btnUpgrade.setOnClickListener(v -> {
            if (score >= upgradeCost) {
                score -= upgradeCost;
                perClick++;
                upgradeCost *= 2;

                btnUpgrade.setText("Upgrade(+1) - Cost:" + upgradeCost);
                updateUI();
                saveData();
            }
        });

        // TAP POWER UPGRADE BUTTON
        btnTapPower.setOnClickListener(v -> {
            if (score >= tapPowerCost) {
                score -= tapPowerCost;
                tapPower++;
                tapPowerCost *= 2;

                btnTapPower.setText("Tap Power(+1) - Cost:" + tapPowerCost);

                Toast.makeText(this, "Tap Power Upgraded!", Toast.LENGTH_SHORT).show();
                updateUI();
            } else {
                Toast.makeText(this, "Not enough score!", Toast.LENGTH_SHORT).show();
            }
        });

        // MULTIPLIER UPGRADE BUTTON
        btnMultiplier.setOnClickListener(v -> {
            if (score >= multiplierCost) {
                score -= multiplierCost;
                multiplier++;
                multiplierCost *= 3;

                btnMultiplier.setText("Multiplier(+1) - Cost: " + multiplierCost);

                Toast.makeText(this, "Multiplier Increased!", Toast.LENGTH_SHORT).show();
                updateUI();
            } else {
                Toast.makeText(this, "Not enough score!", Toast.LENGTH_SHORT).show();
            }
        });


        autoIncrement = new Runnable() {
            @Override
            public void run() {
                score += perClick / 2;
                updateUI();
                saveData();
                handler.postDelayed(this, 1000);
            }
        };

        handler.post(autoIncrement);

        updateUI();
    }

    public void updateUI() {
        txtScore.setText("Score: " + score);
        txtTapPower.setText("Tap Power: " + tapPower);
        txtMultiplier.setText("Multiplier: " + multiplier + "   Combo: " + combo);
    }

    private void saveData() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("score", score);
        editor.putInt("perClick", perClick);
        editor.apply();
    }

    private void showFloatingText(String text) {

        TextView floatText = new TextView(MainActivity.this);
        floatText.setText(text);
        floatText.setTextSize(20f);

        ((ViewGroup) findViewById(android.R.id.content)).addView(floatText);

        Animation floatAnim = AnimationUtils.loadAnimation(this, R.anim.floating_text);
        floatText.startAnimation(floatAnim);

        floatAnim.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationEnd(Animation animation) {
                ((ViewGroup) floatText.getParent()).removeView(floatText);
            }

            @Override public void onAnimationStart(Animation animation) {}
            @Override public void onAnimationRepeat(Animation animation) {}
        });
    }

    Runnable changeBackground = new Runnable() {
        @Override
        public void run() {

            Animation fade = AnimationUtils.loadAnimation(MainActivity.this, R.anim.fade);

            imgBackground.startAnimation(fade);
            imgBackground.setImageResource(backgrounds[index]);

            index++;
            if (index >= backgrounds.length) index = 0;
    
            bgHandler.postDelayed(this, 30000); // every 30 seconds
        }
    };

    Runnable resetComboRunnable = this::run;

    private void run() {
        long now = System.currentTimeMillis();
        if (now - lastTapTime >= 1500) {
            combo = 0;
            updateUI();
        }
        comboHandler.postDelayed(resetComboRunnable, 300);
    }
}