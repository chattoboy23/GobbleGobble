package com.example.gobblegobble;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    TextView scoreText, timerText, messageText, bestScoreText;
    ImageView itemImage;
    Button restartButton;

    int score = 0;
    int bestScore = 0;
    int tapCount = 0; // tracks how many items have been shown, used to speed up
    Random random = new Random();

    Handler itemHandler = new Handler();
    Runnable showItemRunnable;
    CountDownTimer itemVisibilityTimer;
    boolean gameRunning = true;
    boolean itemReady = false; // prevents tapping empty/transitioning circle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        scoreText    = findViewById(R.id.scoreText);
        timerText    = findViewById(R.id.timerText);
        messageText  = findViewById(R.id.messageText);
        bestScoreText= findViewById(R.id.bestScoreText);
        itemImage    = findViewById(R.id.itemImage);
        restartButton= findViewById(R.id.restartButton);

        bestScoreText.setText("Best: 0");

        itemImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!gameRunning) return;
                if (!itemReady) return; // ignore taps when no item is shown

                if (itemVisibilityTimer != null) itemVisibilityTimer.cancel();
                itemReady = false;

                String type = (String) itemImage.getTag();

                if (type.equals("yellow")) {
                    score++;
                    tapCount++;
                    messageText.setText("+1 point!");
                    Toast.makeText(MainActivity.this, "+1", Toast.LENGTH_SHORT).show();

                } else if (type.equals("red")) {
                    score--;
                    tapCount++;
                    messageText.setText("-1 point!");
                    Toast.makeText(MainActivity.this, "-1", Toast.LENGTH_SHORT).show();

                } else if (type.equals("gray")) {
                    messageText.setText("GRAY BOMB! Game over... restarting.");
                    Toast.makeText(MainActivity.this, "GRAY BOMB! Game over", Toast.LENGTH_SHORT).show();
                    gameRunning = false;
                    itemImage.setVisibility(View.INVISIBLE);
                    if (score > bestScore) {
                        bestScore = score;
                        bestScoreText.setText("Best: " + bestScore);
                    }
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            restartGame();
                        }
                    }, 1500);
                    return;
                }

                if (score > bestScore) {
                    bestScore = score;
                    bestScoreText.setText("Best: " + bestScore);
                }

                updateScore();
                itemImage.setVisibility(View.INVISIBLE);
                scheduleNextItem(getDelay());
            }
        });

        restartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (score > bestScore) {
                    bestScore = score;
                    bestScoreText.setText("Best: " + bestScore);
                }
                restartGame();
            }
        });

        restartGame();
    }

    // Speed increases every 5 taps. Starts at 700ms, minimum 200ms.
    int getDelay() {
        int speedLevel = tapCount / 5; // goes up every 5 taps
        int delay = 700 - (speedLevel * 80);
        if (delay < 200) delay = 200; // cap at 200ms minimum
        return delay;
    }

    // Visible time also shrinks as speed increases. Starts at 800ms, minimum 300ms.
    int getVisibleTime() {
        int speedLevel = tapCount / 5;
        int visible = 800 - (speedLevel * 70);
        if (visible < 300) visible = 300;
        return visible;
    }

    void restartGame() {
        score = 0;
        tapCount = 0;
        gameRunning = true;
        itemReady = false;
        updateScore();
        messageText.setText("Game restarted! (yellow=+1, red=-1, gray=game over)");
        if (itemHandler != null && showItemRunnable != null)
            itemHandler.removeCallbacks(showItemRunnable);
        if (itemVisibilityTimer != null)
            itemVisibilityTimer.cancel();
        itemImage.setVisibility(View.INVISIBLE);
        scheduleNextItem(700);
    }

    void updateScore() {
        scoreText.setText("Score: " + score);
    }

    void scheduleNextItem(int delayMs) {
        if (!gameRunning) return;
        showItemRunnable = new Runnable() {
            @Override
            public void run() {
                if (!gameRunning) return;
                showRandomItem();
            }
        };
        itemHandler.postDelayed(showItemRunnable, delayMs);

        // show current speed level to player
        int speedLevel = tapCount / 5;
        if (speedLevel == 0) {
            timerText.setText("Speed: Normal");
        } else if (speedLevel < 3) {
            timerText.setText("Speed: Fast x" + speedLevel);
        } else if (speedLevel < 6) {
            timerText.setText("Speed: Very Fast x" + speedLevel);
        } else {
            timerText.setText("Speed: INSANE x" + speedLevel);
        }
    }

    void showRandomItem() {
        if (!gameRunning) return;

        // set image BEFORE making it visible — no empty circle flash
        int r = random.nextInt(100);
        if (r < 60) {
            itemImage.setImageResource(R.drawable.yellow_circle);
            itemImage.setTag("yellow");
            messageText.setText("YELLOW! Tap to get +1");
        } else if (r < 90) {
            itemImage.setImageResource(R.drawable.red_circle);
            itemImage.setTag("red");
            messageText.setText("RED! Tap to lose 1 point");
        } else {
            itemImage.setImageResource(R.drawable.gray_circle);
            itemImage.setTag("gray");
            messageText.setText("GRAY BOMB! Game over if you tap!");
        }

        itemReady = true; // only now allow taps
        itemImage.setVisibility(View.VISIBLE);

        int visibleTime = getVisibleTime();
        itemVisibilityTimer = new CountDownTimer(visibleTime, visibleTime) {
            @Override
            public void onTick(long millisUntilFinished) {}

            @Override
            public void onFinish() {
                if (itemImage.getVisibility() == View.VISIBLE) {
                    itemReady = false;
                    itemImage.setVisibility(View.INVISIBLE);
                    messageText.setText("Too slow! Item disappeared.");
                    scheduleNextItem(getDelay());
                }
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (itemHandler != null && showItemRunnable != null)
            itemHandler.removeCallbacks(showItemRunnable);
        if (itemVisibilityTimer != null)
            itemVisibilityTimer.cancel();
    }
}