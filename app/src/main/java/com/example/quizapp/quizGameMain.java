package com.example.quizapp;

import static android.view.View.GONE;
import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;
import java.util.Timer;
import java.util.TimerTask;

public class quizGameMain extends AppCompatActivity {

    Button btnSubmitAns;

    Button btnExitQuiz;

    ImageButton hint;

    ImageButton freeze;

    ImageButton megaHint;

    ImageButton chQuestion;

    ImageButton btnSound;

    LinearLayout lyBlackOverlay;

    LinearLayout lyTxtOverlay;

    TextView txtStatus;

    TextView txtPowerUp;

    TextView hintValue;

    TextView freezeValue;

    TextView superHintValue;

    TextView chQuestionValue;

    Button choiceA;

    Button choiceB;

    Button choiceC;

    Button choiceD;

    ProgressBar prgTime;

    TextView txtTime;

    TextView txtQuestion;

    Timer timer;

    Timer timer_forBar;
    TimerTask timer_task;

    TimerTask timerTask_forBar;

    int score = 0;

    int timerCap = 3000;

    int questionNo = 0;

    int questionCount = 0;

    int correct = 0;

    boolean isPowerUpUsed = false;

    boolean isQuestion = false;

    boolean isQuizActivity = true;

    String answer = "";

    String[] saved_answers;

    String[][] portedAnswers;

    int[] questionPicker;

    int[] quizQuestionID;

    String[][] quizButtons;

    int[][] answerIDs; //each entry has 3 contents, first for correct, other two for hints

    int timer_remain = 3000;

    int choicePicked = 0;

    Double time_taken = 0.0;

    boolean timerStart = true;

    int hints_remain = 3;

    int freezes_remain = 0;

    int megaHints_remain = 0;

    int questionChange_remain = 0;

    boolean disableHint = false;

    boolean disableFreeze = false;

    boolean disableSuperHint = false;

    boolean disableChQuestion = false;

    MediaPlayer SEbutton03a;
    MediaPlayer SEchquestion;
    MediaPlayer SEcorrect;
    MediaPlayer SEfreeze;
    MediaPlayer SEhint;
    MediaPlayer SEpowerUp;
    MediaPlayer SESelect;
    MediaPlayer SEWrong;

    String quizID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz_game_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prgTime = findViewById(R.id.progressTime);
        prgTime.setMax(timerCap);

        //ObjectAnimator.ofInt(prgTime, "progress", timer_remain).setDuration(1200).start();

        btnSubmitAns = findViewById(R.id.btnSubmit);
        btnExitQuiz = findViewById(R.id.btnExit);
        txtTime = findViewById(R.id.txtTimeTaken);
        choiceA = findViewById(R.id.btnA);
        choiceB = findViewById(R.id.btnB);
        choiceC = findViewById(R.id.btnC);
        choiceD = findViewById(R.id.btnD);
        hint = findViewById(R.id.btnHint);
        freeze = findViewById(R.id.btnFreeze);
        megaHint = findViewById(R.id.btnMegahint);
        chQuestion = findViewById(R.id.btnChQuestion);
        lyBlackOverlay = findViewById(R.id.lyOverlay);
        lyTxtOverlay = findViewById(R.id.lyTxtOverlay);
        txtStatus = findViewById(R.id.txtStatus);
        hintValue = findViewById(R.id.txtHintVal);
        freezeValue = findViewById(R.id.txtFreezeVal);
        superHintValue = findViewById(R.id.txtMegahintVal);
        chQuestionValue = findViewById(R.id.txtChQuestionVal);
        txtPowerUp = findViewById(R.id.txtPowerUp);
        btnSound = findViewById(R.id.btnSound);
        txtQuestion = findViewById(R.id.txtQuestion);

        SEbutton03a = MediaPlayer.create(this, R.raw.button03a);
        SEchquestion = MediaPlayer.create(this, R.raw.chquestion);
        SEcorrect = MediaPlayer.create(this, R.raw.correct);
        SEfreeze = MediaPlayer.create(this, R.raw.freeze);
        SEhint = MediaPlayer.create(this, R.raw.hint);
        SEpowerUp = MediaPlayer.create(this, R.raw.powerup04);
        SESelect = MediaPlayer.create(this, R.raw.select01);
        SEWrong = MediaPlayer.create(this, R.raw.wrong);

        isQuizActivity = true;

        timer = new Timer();
        timer_forBar = new Timer();

        setSoundButton();

        quizID = getIntent().getStringExtra("quizID");
        switch (quizID) {
            case "eng":
                ReadAnswers(getApplicationContext().getResources().openRawResource(R.raw.english_data));
                break;
            case "fil":
                ReadAnswers(getApplicationContext().getResources().openRawResource(R.raw.filipino_data));
                break;
            case "chi":
                ReadAnswers(getApplicationContext().getResources().openRawResource(R.raw.chinese_data));
                break;
            case "jap":
                ReadAnswers(getApplicationContext().getResources().openRawResource(R.raw.japanese_data));
                break;
            case "kor":
                ReadAnswers(getApplicationContext().getResources().openRawResource(R.raw.korean_data));
                break;
        }

        generateQuiz(20);
        introCountdown();

        btnExitQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog exitDialog = newExitDialog();
                exitDialog.show();
            }
        });

        btnSubmitAns.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(choicePicked == 0){
                    saved_answers[questionNo] = "";
                } else {
                    saved_answers[questionNo] = quizButtons[questionNo][choicePicked - 1];
                }
                if(choicePicked - 1 == answerIDs[questionNo][0]){
                    handleCorrect();
                } else {
                    handleWrong();
                }
            }
        });

        choiceA.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playSound(SESelect);
                choicePicked = 1;
                buttonHandle(choicePicked);
            }
        });

        choiceB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playSound(SESelect);
                choicePicked = 2;
                buttonHandle(choicePicked);
            }
        });

        choiceC.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playSound(SESelect);
                choicePicked = 3;
                buttonHandle(choicePicked);
            }
        });

        choiceD.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playSound(SESelect);
                choicePicked = 4;
                buttonHandle(choicePicked);
            }
        });

        hint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(hints_remain > 0 && !disableHint){
                    playSound(SEhint);
                    switch(answerIDs[questionNo][1]){
                        case 0:
                            choiceA.setEnabled(false);
                            choiceA.setVisibility(INVISIBLE);
                            break;
                        case 1:
                            choiceB.setEnabled(false);
                            choiceB.setVisibility(INVISIBLE);
                            break;
                        case 2:
                            choiceC.setEnabled(false);
                            choiceC.setVisibility(INVISIBLE);
                            break;
                        case 3:
                            choiceD.setEnabled(false);
                            choiceD.setVisibility(INVISIBLE);
                            break;
                    }
                    disableHint = true;
                    hints_remain--;
                }
                handlePowerUpButton();
            }
        });

        freeze.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(freezes_remain > 0 && !disableFreeze){
                    playSound(SEfreeze);
                    setTimerBarStart(false);
                    disableFreeze = true;
                    freezes_remain--;
                }
                handlePowerUpButton();
            }
        });

        megaHint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(megaHints_remain > 0 && !disableSuperHint){
                    playSound(SEhint);
                    switch(answerIDs[questionNo][1]){
                        case 0:
                            choiceA.setEnabled(false);
                            choiceA.setVisibility(INVISIBLE);
                            break;
                        case 1:
                            choiceB.setEnabled(false);
                            choiceB.setVisibility(INVISIBLE);
                            break;
                        case 2:
                            choiceC.setEnabled(false);
                            choiceC.setVisibility(INVISIBLE);
                            break;
                        case 3:
                            choiceD.setEnabled(false);
                            choiceD.setVisibility(INVISIBLE);
                            break;
                    }
                    switch(answerIDs[questionNo][2]){
                        case 0:
                            choiceA.setEnabled(false);
                            choiceA.setVisibility(INVISIBLE);
                            break;
                        case 1:
                            choiceB.setEnabled(false);
                            choiceB.setVisibility(INVISIBLE);
                            break;
                        case 2:
                            choiceC.setEnabled(false);
                            choiceC.setVisibility(INVISIBLE);
                            break;
                        case 3:
                            choiceD.setEnabled(false);
                            choiceD.setVisibility(INVISIBLE);
                            break;
                    }
                    disableSuperHint = true;
                    disableHint = true;
                    megaHints_remain--;
                }
                handlePowerUpButton();
            }
        });

        chQuestion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(questionChange_remain > 0 && !disableChQuestion){
                    playSound(SEchquestion);
                    setQuizButton_text(true, questionNo);
                    disableChQuestion = true;
                    questionChange_remain--;
                }
                handlePowerUpButton();
            }
        });

        btnSound.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences settings = getApplicationContext().getSharedPreferences("usersettings", MODE_PRIVATE);
                boolean sound = settings.getBoolean("sound", false);
                SharedPreferences.Editor editor = settings.edit();
                editor.putBoolean("sound", !sound);
                editor.apply();
                setSoundButton();
                playSound(SEbutton03a);
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                AlertDialog exitDialog = newExitDialog();
                exitDialog.show();
            }
        });
    }

    protected void onStart(){

        super.onStart();
        isQuizActivity = true;
    }

    protected void onRestart(){

        super.onRestart();
        isQuizActivity = true;
    }

    protected void onStop(){

        super.onStop();
        isQuizActivity = false;
    }

    protected void onDestroy(){

        super.onDestroy();
        isQuizActivity = false;
    }

    public void setSoundButton(){
        SharedPreferences settings = getApplicationContext().getSharedPreferences("usersettings", MODE_PRIVATE);
        boolean sound = settings.getBoolean("sound", false);
        if(sound){
            btnSound.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.sound_on, null));
        } else {
            btnSound.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.sound_off, null));
        }
    }

    public void playSound(MediaPlayer mediaPlayer) {
        SharedPreferences settings = getApplicationContext().getSharedPreferences("usersettings", MODE_PRIVATE);
        if(settings.getBoolean("sound", false) && isQuizActivity){
            mediaPlayer.start();
        }
    }

    public void ReadAnswers(InputStream filename) {
        try {
            readAnswerFile(filename);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void readAnswerFile(InputStream filename) throws IOException {
        Scanner s = new Scanner(filename).useDelimiter("\\A");
        String stFile = s.hasNext() ? s.next() : "\n";

        String[] lines = stFile.split("\n");
        portedAnswers = new String[lines.length][];

        for (int i=0; i<lines.length; i++) {
            portedAnswers[i] = lines[i].split("_");
        }

        for(int i=0;i<portedAnswers.length;i++) {
            Log.d("Answer Tester", Arrays.toString(portedAnswers[i]));
        }
    }

    private void generateQuiz(int quizLength){
        questionPicker = new int[portedAnswers.length];
        saved_answers = new String[quizLength];
        quizQuestionID = new int[quizLength];
        quizButtons = new String[quizLength][4];
        answerIDs = new int[quizLength][3];
        questionCount = quizLength;
        int answerPicker;
        for(int i = 0; i < portedAnswers.length; i++){
            questionPicker[i] = i;
        }
        for(int j = 0; j < questionCount; j++){
            int questionPickerResult = getRandomNumber(0, questionPicker.length - 1);
            quizQuestionID[j] = questionPicker[questionPickerResult];

            questionPicker = remove(questionPicker, questionPickerResult);
        }
        Log.d("TesterQuestionID", Arrays.toString(quizQuestionID));
        for(int j2 = 0; j2 < quizQuestionID.length; j2++){
            int[] choicePicker= {0,1,2,3};
            for(int k = 0; k < 3; k++) {
                answerPicker = getRandomNumber(0, choicePicker.length - 1);
                answerIDs[j2][k] = choicePicker[answerPicker];
                choicePicker = remove(choicePicker, answerPicker);
            }
            Log.d("Tester Ans", Arrays.toString(answerIDs[j2]));
            int[] wrongAnswerPicker = {2,3,4,5};
            for(int l = 0; l < 4; l++){
                if(answerIDs[j2][0] == l){
                    quizButtons[j2][l] = portedAnswers[quizQuestionID[j2]][1];
                } else {
                    answerPicker = getRandomNumber(0, wrongAnswerPicker.length - 1);
                    quizButtons[j2][l] = portedAnswers[quizQuestionID[j2]][wrongAnswerPicker[answerPicker]];
                    wrongAnswerPicker = remove(wrongAnswerPicker, answerPicker);
                }
            }
            Log.d("quizButton", Arrays.toString(quizButtons[j2]));
        }
    }



    public static int[] remove(int[] arr, int in) {

        if (arr == null || in < 0 || in >= arr.length) {
            return arr;
        }

        int[] arr2 = new int[arr.length - 1];

        // Copy the elements except the index
        // from original array to the other array
        for (int i = 0, k = 0; i < arr.length; i++) {
            if (i == in)
                continue;

            arr2[k++] = arr[i];
        }

        return arr2;
    }

    AlertDialog newExitDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Are you sure you want to exit?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent openMainMenu = new Intent(getApplicationContext(), quizMenu.class);
                startActivity(openMainMenu);
                finish();
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        return builder.create();
    }

    public void setQuizButton_text(boolean isOnQuestionChange, int questionNo){
        if(isOnQuestionChange){
            int questionPickerResult = getRandomNumber(0, questionPicker.length - 1);
            quizQuestionID[questionNo] = questionPicker[questionPickerResult];
            questionPicker = remove(questionPicker, questionPickerResult);
            if(questionPicker.length == 0){
                questionPicker = new int[portedAnswers.length];
                for(int i = 0; i < portedAnswers.length; i++){
                    questionPicker[i] = i;
                }
            }
            int answerPicker;
            int[] choicePicker= {0,1,2,3};
            for(int k = 0; k < 3; k++) {
                answerPicker = getRandomNumber(0, choicePicker.length - 1);
                answerIDs[questionNo][k] = choicePicker[answerPicker];
                choicePicker = remove(choicePicker, answerPicker);
            }
            int[] wrongAnswerPicker = {2,3,4,5};
            for(int l = 0; l < 4; l++){
                if(answerIDs[questionNo][0] == l){
                    quizButtons[questionNo][l] = portedAnswers[quizQuestionID[questionNo]][1];
                } else {
                    answerPicker = getRandomNumber(0, wrongAnswerPicker.length - 1);
                    quizButtons[questionNo][l] = portedAnswers[quizQuestionID[questionNo]][wrongAnswerPicker[answerPicker]];
                    wrongAnswerPicker = remove(wrongAnswerPicker, answerPicker);
                }
            }
        }
        txtQuestion.setText(portedAnswers[quizQuestionID[questionNo]][0]);
        choiceA.setText(quizButtons[questionNo][0]);
        choiceB.setText(quizButtons[questionNo][1]);
        choiceC.setText(quizButtons[questionNo][2]);
        choiceD.setText(quizButtons[questionNo][3]);
        choiceA.setEnabled(true);
        choiceB.setEnabled(true);
        choiceC.setEnabled(true);
        choiceD.setEnabled(true);
        choiceA.setVisibility(VISIBLE);
        choiceB.setVisibility(VISIBLE);
        choiceC.setVisibility(VISIBLE);
        choiceD.setVisibility(VISIBLE);
    }

    public void introCountdown(){
        disableAll();
        lyBlackOverlay.setVisibility(VISIBLE);
        lyTxtOverlay.setVisibility(VISIBLE);
        txtStatus.setText("READY?");
        final long[] time = {3};
        new CountDownTimer(3000, 1000){

            @Override
            public void onTick(long millisUntilFinished) {
                txtStatus.setText("" + ((millisUntilFinished/1000) + 1));
                if(time[0] != ((millisUntilFinished/1000) + 1)){
                    playSound(SEbutton03a);
                    time[0] = (millisUntilFinished/1000) + 1;
                }
            }

            @Override
            public void onFinish() {
                lyBlackOverlay.setVisibility(INVISIBLE);
                lyTxtOverlay.setVisibility(INVISIBLE);
                initializeNewQuestion(0);
            }
        }.start();
    }

    public void initializeNewQuestion(int question){
        if(isQuizActivity) {
            if (question >= questionCount) {
                Intent openMainMenu = new Intent(getApplicationContext(), scoreScreen.class);
                openMainMenu.putExtra("quizID", quizID);
                openMainMenu.putExtra("score", score);
                openMainMenu.putExtra("time", time_taken);
                openMainMenu.putExtra("answers", saved_answers);
                openMainMenu.putExtra("questionID", quizQuestionID);
                startActivity(openMainMenu);
                finish();
            } else {
                setTimerStart(true);
                setTimerBarStart(true);
                choicePicked = 0;
                isPowerUpUsed = false;
                disableHint = false;
                disableFreeze = false;
                disableSuperHint = false;
                disableChQuestion = false;
                handlePowerUpButton();
                buttonHandle(choicePicked);
                setQuizButton_text(false, question);
                hint.setEnabled(true);
                freeze.setEnabled(true);
                megaHint.setEnabled(true);
                chQuestion.setEnabled(true);
                btnSubmitAns.setEnabled(true);
                btnExitQuiz.setEnabled(true);
                isQuestion = true;
            }
        }
    }

    public void buttonHandle(int choicePicked) {
        if(choicePicked == 1){
            answer = choiceA.getText().toString();
            choiceA.setBackgroundColor(Color.rgb(255, 255, 255));
            choiceA.setTextColor(Color.rgb(103, 80, 164));
        } else {
            choiceA.setBackgroundColor(Color.rgb(103, 80, 164));
            choiceA.setTextColor(Color.rgb(255, 255, 255));
        }
        if(choicePicked == 2){
            answer = choiceB.getText().toString();
            choiceB.setBackgroundColor(Color.rgb(255, 255, 255));
            choiceB.setTextColor(Color.rgb(103, 80, 164));
        } else {
            choiceB.setBackgroundColor(Color.rgb(103, 80, 164));
            choiceB.setTextColor(Color.rgb(255, 255, 255));
        }
        if(choicePicked == 3){
            answer = choiceC.getText().toString();
            choiceC.setBackgroundColor(Color.rgb(255, 255, 255));
            choiceC.setTextColor(Color.rgb(103, 80, 164));
        } else {
            choiceC.setBackgroundColor(Color.rgb(103, 80, 164));
            choiceC.setTextColor(Color.rgb(255, 255, 255));
        }
        if(choicePicked == 4){
            answer = choiceD.getText().toString();
            choiceD.setBackgroundColor(Color.rgb(255, 255, 255));
            choiceD.setTextColor(Color.rgb(103, 80, 164));
        } else {
            choiceD.setBackgroundColor(Color.rgb(103, 80, 164));
            choiceD.setTextColor(Color.rgb(255, 255, 255));
        }
    }

    public void handlePowerUpButton(){
        if (hints_remain <= 0 || disableHint){
            hint.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.hint_inactive, null));
        } else {
            hint.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.hint_active, null));
        }
        if (freezes_remain <= 0 || disableFreeze){
            freeze.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.freezetime_inactive, null));
        } else {
            freeze.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.freezetime_active, null));
        }
        if (megaHints_remain <= 0 || disableSuperHint){
            megaHint.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.megahint_inactive, null));
        } else {
            megaHint.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.megahint_active, null));
        }
        if (questionChange_remain <= 0 || disableChQuestion){
            chQuestion.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.question_inactive, null));
        } else {
            chQuestion.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.question_active, null));
        }
        hintValue.setText("" + hints_remain);
        freezeValue.setText("" + freezes_remain);
        superHintValue.setText("" + megaHints_remain);
        chQuestionValue.setText("" + questionChange_remain);
    }

    public void setTimerStart(boolean condition){
        timerStart = condition;
        if(condition){
            startTimer();
        } else {
            timer_task.cancel();
        }
    }

    public void setTimerBarStart(boolean condition){
        timerStart = condition;
        if(condition){
            timer_remain = timerCap;
            prgTime.setMax(timerCap);
            startTimerBar();
        } else {
            prgTime.getProgressDrawable().setColorFilter(
                    Color.BLUE, android.graphics.PorterDuff.Mode.SRC_IN);
            timerTask_forBar.cancel();
        }
    }

    private void startTimerBar(){
        timerTask_forBar = new TimerTask() {
            @Override
            public void run() {
                runOnUiThread(new Runnable() {
                    @SuppressLint("SetTextI18n")
                    @Override
                    public void run() {
                        timer_remain -= 30;
                        ObjectAnimator.ofInt(prgTime, "progress", timer_remain).setDuration(100).start();
                        if(timer_remain <= 0){
                            handleTimesUp();
                            setTimerBarStart(false);
                        }
                        if(timer_remain <= 1000){
                            prgTime.getProgressDrawable().setColorFilter(
                                    Color.RED, android.graphics.PorterDuff.Mode.SRC_IN);
                        } else {
                            prgTime.getProgressDrawable().setColorFilter(
                                    Color.GREEN, android.graphics.PorterDuff.Mode.SRC_IN);
                        }
                    }
                });
            }
        };
        timer.scheduleAtFixedRate(timerTask_forBar, 0, 100);
    }

    private void startTimer(){
        timer_task = new TimerTask() {
            @Override
            public void run() {
                runOnUiThread(new Runnable() {
                    @SuppressLint("SetTextI18n")
                    @Override
                    public void run() {
                        time_taken++;
                        txtTime.setText("Time Taken:" + getTimerText());
                    }
                });
            }
        };
        timer.scheduleAtFixedRate(timer_task, 0, 1000);
    }

    private void handleTimesUp(){
        setTimerStart(false);
        setTimerBarStart(false);
        disableAll();
        lyBlackOverlay.setVisibility(VISIBLE);
        lyTxtOverlay.setVisibility(INVISIBLE);
        txtPowerUp.setVisibility(GONE);
        txtStatus.setTextColor(Color.WHITE);
        txtStatus.setText("TIMES UP");
        timerCap += 500;
        if(timerCap >= 3000){timerCap = 3000;}
        new CountDownTimer(3000, 1000){

            @Override
            public void onTick(long millisUntilFinished) {
                if((millisUntilFinished/1000) + 1 <= 2){

                    lyTxtOverlay.setVisibility(VISIBLE);
                }
                if((millisUntilFinished/1000) + 1 == 2){
                    playSound(SEWrong);
                }
            }

            @Override
            public void onFinish() {
                lyBlackOverlay.setVisibility(INVISIBLE);
                lyTxtOverlay.setVisibility(INVISIBLE);
                chPowerUp(getRandomNumber(1,4));
            }
        }.start();
    }

    private void handleCorrect(){
        setTimerStart(false);
        setTimerBarStart(false);
        score++;
        correct++;
        timerCap -= 100;
        if(timerCap <= 800){timerCap = 800;}
        disableAll();
        lyBlackOverlay.setVisibility(VISIBLE);
        lyTxtOverlay.setVisibility(INVISIBLE);
        txtPowerUp.setVisibility(GONE);
        txtStatus.setTextColor(Color.GREEN);
        txtStatus.setText("CORRECT");
        new CountDownTimer(3000, 1000){

            @Override
            public void onTick(long millisUntilFinished) {
                if((millisUntilFinished/1000) + 1 <= 2){
                    lyTxtOverlay.setVisibility(VISIBLE);
                }
                if((millisUntilFinished/1000) + 1 == 2){
                    playSound(SEcorrect);
                }
            }

            @Override
            public void onFinish() {
                lyBlackOverlay.setVisibility(INVISIBLE);
                lyTxtOverlay.setVisibility(INVISIBLE);
                chPowerUp(getRandomNumber(1,4));
            }
        }.start();
    }

    private void handleWrong(){
        setTimerStart(false);
        setTimerBarStart(false);
        timerCap += 500;
        if(timerCap >= 3000){timerCap = 3000;}
        disableAll();
        lyBlackOverlay.setVisibility(VISIBLE);
        lyTxtOverlay.setVisibility(INVISIBLE);
        txtPowerUp.setVisibility(GONE);
        txtStatus.setTextColor(Color.RED);
        txtStatus.setText("WRONG");
        new CountDownTimer(3000, 1000){

            @Override
            public void onTick(long millisUntilFinished) {
                if((millisUntilFinished/1000) + 1 <= 2){
                    lyTxtOverlay.setVisibility(VISIBLE);
                }
                if((millisUntilFinished/1000) + 1 == 2){
                    playSound(SEWrong);
                }
            }

            @Override
            public void onFinish() {
                lyBlackOverlay.setVisibility(INVISIBLE);
                lyTxtOverlay.setVisibility(INVISIBLE);

                chPowerUp(getRandomNumber(1,4));
            }
        }.start();
    }

    private void chPowerUp(int powerUp){
        if(correct >= 4) {
            setTimerStart(false);
            setTimerBarStart(false);
            disableAll();
            lyBlackOverlay.setVisibility(VISIBLE);
            lyTxtOverlay.setVisibility(INVISIBLE);
            txtPowerUp.setVisibility(INVISIBLE);
            txtStatus.setTextColor(Color.YELLOW);
            txtStatus.setText("POWER UP!");
            switch(powerUp){
                case 1:
                    hints_remain++;
                    txtPowerUp.setText("HINT +1");
                    txtPowerUp.setTextColor(Color.GREEN);
                    break;
                case 2:
                    freezes_remain++;
                    txtPowerUp.setText("FREEZE TIME +1");
                    txtPowerUp.setTextColor(Color.BLUE);
                    break;
                case 3:
                    megaHints_remain++;
                    txtPowerUp.setText("SUPER HINT +1");
                    txtPowerUp.setTextColor(Color.YELLOW);
                    break;
                case 4:
                    questionChange_remain++;
                    txtPowerUp.setText("CHANGE QUESTION +1");
                    txtPowerUp.setTextColor(Color.MAGENTA);
                    break;
            }
            new CountDownTimer(3000, 1000) {

                @Override
                public void onTick(long millisUntilFinished) {
                    if ((millisUntilFinished / 1000) + 1 <= 2) {

                        lyTxtOverlay.setVisibility(VISIBLE);
                    }
                    if ((millisUntilFinished / 1000) + 1 <= 1) {
                        txtPowerUp.setVisibility(VISIBLE);

                    }
                    if((millisUntilFinished/1000) + 1 == 2){
                        playSound(SEpowerUp);
                    }
                }

                @Override
                public void onFinish() {
                    txtPowerUp.setVisibility(GONE);
                    lyBlackOverlay.setVisibility(INVISIBLE);
                    lyTxtOverlay.setVisibility(INVISIBLE);
                    questionNo++;
                    initializeNewQuestion(questionNo);
                    correct = 0;
                }
            }.start();
        } else {
            questionNo++;
            initializeNewQuestion(questionNo);
        }
    }

    private void disableAll(){
        handlePowerUpButton();
        isQuestion = false;
        choiceA.setEnabled(false);
        choiceB.setEnabled(false);
        choiceC.setEnabled(false);
        choiceD.setEnabled(false);
        hint.setEnabled(false);
        freeze.setEnabled(false);
        megaHint.setEnabled(false);
        chQuestion.setEnabled(false);
        btnExitQuiz.setEnabled(false);
        btnExitQuiz.setBackgroundColor(Color.rgb(103, 80, 164));
        btnExitQuiz.setTextColor(Color.rgb(255, 255, 255));
        btnSubmitAns.setEnabled(false);
        btnSubmitAns.setBackgroundColor(Color.rgb(103, 80, 164));
        btnSubmitAns.setTextColor(Color.rgb(255, 255, 255));
    }

    private String getTimerText(){
        int rounded = (int)Math.round(time_taken);

        int seconds = ((rounded % 86400) % 3600) % 60;
        int minutes = ((rounded % 86400) % 3600) / 60;
        int hours = ((rounded % 86400) / 3600);
        return formatTime(seconds, minutes, hours);
    }

    @SuppressLint("DefaultLocale")
    private String formatTime(int seconds, int minutes, int hours){
        return String.format("%02d", hours) + ":" + String.format("%02d", minutes) + ":" + String.format("%02d", seconds);
    }

    public static int getRandomNumber(int min, int max) {
        return (new Random()).nextInt((max - min) + 1) + min;
    }
}