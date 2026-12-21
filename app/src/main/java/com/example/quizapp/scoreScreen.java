package com.example.quizapp;

import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import static java.lang.Math.round;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.ColorMatrixColorFilter;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.text.InputType;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Objects;
import java.util.Scanner;

public class scoreScreen extends AppCompatActivity {

    Button btnExitScore;

    int score = 0;

    Double time_taken = 0.0;

    String quiz_id;

    String[] saved_answers;

    TextView txtScore;

    TextView txtTime;

    TextView txtQuestionNumber;

    TextView txtQuestion;

    TextView txtPlayerAnswer;

    TextView txtQuestionAnswer;

    TextView txtQuestionTip;

    Button btnPreviousQuestion;

    Button btnNextQuestion;

    Button btnSaveToLeaderboard;

    int[] questionIDs;

    String[][] portedAnswers;

    int page = 0;

    int backKeyPressed = 0;

    boolean isScoreScreen = true;

    private String m_Text = "";

    MediaPlayer SEApplause;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_score_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Bundle extras = getIntent().getExtras();
        assert extras != null;
        score = extras.getInt("score");
        time_taken = extras.getDouble("time");
        quiz_id = extras.getString("quizID");
        saved_answers = extras.getStringArray("answers");
        questionIDs = extras.getIntArray("questionID");

        txtScore = findViewById(R.id.txtScore);
        txtTime = findViewById(R.id.txtTime);
        txtQuestionNumber = findViewById(R.id.txtQuestionNo);
        txtQuestion = findViewById(R.id.txtQuestion);
        txtPlayerAnswer = findViewById(R.id.txtPlayerAnswer);
        txtQuestionAnswer = findViewById(R.id.txtQuestionAnswer);
        txtQuestionTip = findViewById(R.id.txtQuestionTip);
        btnPreviousQuestion = findViewById(R.id.btnPrevious);
        btnNextQuestion = findViewById(R.id.btnNext);
        btnExitScore = findViewById(R.id.btnExit);
        btnSaveToLeaderboard = findViewById(R.id.btnSaveToLeaderboard);
        SEApplause = MediaPlayer.create(this, R.raw.clapping);

        isScoreScreen = true;
        txtQuestionTip.setMovementMethod(new ScrollingMovementMethod());
        txtScore.setText(score + "/20");
        txtTime.setText("Done in: " + getTimerText());
        playSound(SEApplause);

        switch (quiz_id) {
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

        loadQuestion(page);

        btnExitScore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent openMainMenu = new Intent(getApplicationContext(), quizMenu.class);
                startActivity(openMainMenu);
                finish();
            }
        });

        btnPreviousQuestion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                page--;
                loadQuestion(page);
            }
        });

        btnNextQuestion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                page++;
                loadQuestion(page);
            }
        });

        btnSaveToLeaderboard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendToLeaderboard();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                backKeyPressed++;
                if(backKeyPressed == 1){
                    Toast.makeText(getApplicationContext(), "Press back again to go back to main menu. (You will never save your score on the leaderboard.)",
                            Toast.LENGTH_LONG).show();
                }
                if(backKeyPressed >= 2) {
                    Intent openMainMenu = new Intent(getApplicationContext(), quizMenu.class);
                    startActivity(openMainMenu);
                    finish();
                }
            }
        });
    }

    protected void onStart(){

        super.onStart();
        isScoreScreen = true;
    }

    protected void onRestart(){

        super.onRestart();
        isScoreScreen = true;
    }

    protected void onStop(){

        super.onStop();
        isScoreScreen = false;
    }

    protected void onDestroy(){

        super.onDestroy();
        isScoreScreen = false;
    }

    public void playSound(MediaPlayer mediaPlayer) {
        SharedPreferences settings = getApplicationContext().getSharedPreferences("usersettings", MODE_PRIVATE);
        if(settings.getBoolean("sound", false) && isScoreScreen){
            mediaPlayer.start();
        }
    }

    private void sendToLeaderboard() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Input your name on the Leaderboard");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        builder.setView(input);

        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                m_Text = input.getText().toString();
                if(m_Text.isEmpty() || m_Text.isBlank()){
                    Toast.makeText(getApplicationContext(), "Please input a name.",
                            Toast.LENGTH_LONG).show();
                } else {
                    checkOnDatabase(m_Text, quiz_id);
                }
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        builder.show();
    }

    private void checkOnDatabase(String name, String mainRoot){
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
        DatabaseReference usersRef = rootRef.child(mainRoot);
        DatabaseReference userNameRef = usersRef.child(name);
        userNameRef.get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (task.isSuccessful()) {
                    DataSnapshot snapshot = task.getResult();
                    if(snapshot.exists()) {
                        Toast.makeText(getApplicationContext(), "This name exists in the leaderboard",
                                Toast.LENGTH_LONG).show();
                    } else {
                        saveOnLeaderboardDB(name, mainRoot);
                        Intent openMainMenu = new Intent(getApplicationContext(), quizMenu.class);
                        startActivity(openMainMenu);
                        finish();
                    }
                } else {
                    Log.d("TAG", task.getException().getMessage()); //Don't ignore potential errors!
                }
            }
        });
    }

    private void saveOnLeaderboardDB(String name, String mainRoot){
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
        DatabaseReference usersRef = rootRef.child(mainRoot);
        DatabaseReference userNameRef = usersRef.child(name);

        Double scoreTime = (score * 100) - time_taken;

        userNameRef.child("name").setValue(name);
        userNameRef.child("score").setValue(score);
        userNameRef.child("time").setValue(time_taken);
        userNameRef.child("scoreTime").setValue(scoreTime);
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

    private void loadQuestion(int questionNo){
        int qNo = questionNo;
        if(qNo <= 0){
            qNo = 0;
            btnPreviousQuestion.setVisibility(INVISIBLE);
            btnPreviousQuestion.setEnabled(false);
        } else {
            btnPreviousQuestion.setVisibility(VISIBLE);
            btnPreviousQuestion.setEnabled(true);
        }
        if(qNo >= questionIDs.length - 1){
            qNo = questionIDs.length - 1;
            btnNextQuestion.setVisibility(INVISIBLE);
            btnNextQuestion.setEnabled(false);
        } else {
            btnNextQuestion.setVisibility(VISIBLE);
            btnNextQuestion.setEnabled(true);
        }
        page = qNo;
        txtQuestionNumber.setText("Question #" + (page + 1));
        txtQuestion.setText(portedAnswers[questionIDs[page]][0]);
        txtPlayerAnswer.setText("Your Answer : " + saved_answers[page]);
        txtQuestionAnswer.setText("Correct Answer : " + portedAnswers[questionIDs[page]][1]);
        txtQuestionTip.setText(portedAnswers[questionIDs[page]][6]);
        if(Objects.equals(saved_answers[page], portedAnswers[questionIDs[page]][1])){
            txtPlayerAnswer.setTextColor(Color.GREEN);
            txtQuestionAnswer.setTextColor(Color.GREEN);
        } else {
            txtPlayerAnswer.setTextColor(Color.RED);
            txtQuestionAnswer.setTextColor(Color.RED);
        }
    }

    private String getTimerText(){
        int rounded = (int) round(time_taken);
        int seconds = ((rounded % 86400) % 3600) % 60;
        int minutes = ((rounded % 86400) % 3600) / 60;
        int hours = ((rounded % 86400) / 3600);
        return formatTime(seconds, minutes, hours);
    }

    @SuppressLint("DefaultLocale")
    private String formatTime(int seconds, int minutes, int hours){
        return String.format("%02d", hours) + ":" + String.format("%02d", minutes) + ":" + String.format("%02d", seconds);
    }
}