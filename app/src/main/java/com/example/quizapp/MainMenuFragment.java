package com.example.quizapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link MainMenuFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class MainMenuFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    String selectID = "eng";

    Button btnEnter;

    Button btnEnglish;

    Button btnFilipino;

    Button btnChinese;

    Button btnJapanese;

    Button btnKorean;

    public MainMenuFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment MainMenuFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static MainMenuFragment newInstance(String param1, String param2) {
        MainMenuFragment fragment = new MainMenuFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View contentView = inflater.inflate(R.layout.fragment_main_menu, container, false);

        loadLeaderboard(contentView, selectID);

        btnEnter = contentView.findViewById(R.id.btnStartQuiz);
        btnEnglish = contentView.findViewById(R.id.btnEnglish);
        btnFilipino = contentView.findViewById(R.id.btnFilipino);
        btnChinese = contentView.findViewById(R.id.btnChinese);
        btnJapanese = contentView.findViewById(R.id.btnJapanese);
        btnKorean = contentView.findViewById(R.id.btnKorean);

        setButtons(selectID);

        btnEnter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent openMainMenu = new Intent(contentView.getContext(), quizGameMain.class);
                openMainMenu.putExtra("quizID", selectID);
                startActivity(openMainMenu);
            }
        });

        btnEnglish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectID = "eng";
                setButtons(selectID);
                loadLeaderboard(contentView, selectID);
            }
        });

        btnFilipino.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectID = "fil";
                setButtons(selectID);
                loadLeaderboard(contentView, selectID);
            }
        });

        btnChinese.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectID = "chi";
                setButtons(selectID);
                loadLeaderboard(contentView, selectID);
            }
        });

        btnJapanese.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectID = "jap";
                setButtons(selectID);
                loadLeaderboard(contentView, selectID);
            }
        });

        btnKorean.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectID = "kor";
                setButtons(selectID);
                loadLeaderboard(contentView, selectID);
            }
        });

        return contentView;
    }

    public void loadLeaderboard(View contentView, String id){
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
        DatabaseReference usersRef = rootRef.child(id);
        Query newQuery = usersRef.orderByChild("scoreTime");

        newQuery.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                RecyclerView recyclerView = contentView.findViewById(R.id.recyclerLeaderboard);
                List<ExamItem> examList = new ArrayList<>();
                if(snapshot.exists()){
                    for(DataSnapshot Dsnapshot: snapshot.getChildren()){
                        ScoreData newScoreData = Dsnapshot.getValue(ScoreData.class);
                        assert newScoreData != null;
                        String name = newScoreData.name;
                        int score = newScoreData.score;
                        String time = getTimerText(newScoreData.time);
                        examList.add(new ExamItem(name, "Score: " + score + "/20",
                                "Time: " + time));
                    }
                }
                Collections.reverse(examList);
                recyclerView.setLayoutManager(new LinearLayoutManager(contentView.getContext()));
                MyAdapter adapter = new MyAdapter(examList);
                recyclerView.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });


    }

    private String getTimerText(int time){
        int rounded = (int)Math.round(time);
        int seconds = ((rounded % 86400) % 3600) % 60;
        int minutes = ((rounded % 86400) % 3600) / 60;
        int hours = ((rounded % 86400) / 3600);
        return formatTime(seconds, minutes, hours);
    }

    @SuppressLint("DefaultLocale")
    private String formatTime(int seconds, int minutes, int hours){
        return String.format("%02d", hours) + ":" + String.format("%02d", minutes) + ":" + String.format("%02d", seconds);
    }

    private void setButtons(String id){
        if(Objects.equals(id, "eng")){
            btnEnglish.setBackgroundColor(Color.rgb(255, 255, 255));
            btnEnglish.setTextColor(Color.rgb(103, 80, 164));
        } else {
            btnEnglish.setBackgroundColor(Color.rgb(103, 80, 164));
            btnEnglish.setTextColor(Color.rgb(255, 255, 255));
        }
        if(Objects.equals(id, "fil")){
            btnFilipino.setBackgroundColor(Color.rgb(255, 255, 255));
            btnFilipino.setTextColor(Color.rgb(103, 80, 164));
        } else {
            btnFilipino.setBackgroundColor(Color.rgb(103, 80, 164));
            btnFilipino.setTextColor(Color.rgb(255, 255, 255));
        }
        if(Objects.equals(id, "chi")){
            btnChinese.setBackgroundColor(Color.rgb(255, 255, 255));
            btnChinese.setTextColor(Color.rgb(103, 80, 164));
        } else {
            btnChinese.setBackgroundColor(Color.rgb(103, 80, 164));
            btnChinese.setTextColor(Color.rgb(255, 255, 255));
        }
        if(Objects.equals(id, "jap")){
            btnJapanese.setBackgroundColor(Color.rgb(255, 255, 255));
            btnJapanese.setTextColor(Color.rgb(103, 80, 164));
        } else {
            btnJapanese.setBackgroundColor(Color.rgb(103, 80, 164));
            btnJapanese.setTextColor(Color.rgb(255, 255, 255));
        }
        if(Objects.equals(id, "kor")){
            btnKorean.setBackgroundColor(Color.rgb(255, 255, 255));
            btnKorean.setTextColor(Color.rgb(103, 80, 164));
        } else {
            btnKorean.setBackgroundColor(Color.rgb(103, 80, 164));
            btnKorean.setTextColor(Color.rgb(255, 255, 255));
        }
    }

    public class ExamItem {
        private String leadername;
        private String leaderscore;
        private String leadertime;

        public ExamItem(String name, String score, String time) {
            this.leadername = name;
            this.leaderscore = score;
            this.leadertime = time;
        }

        public String getName() {
            return leadername;
        }

        public String getScore() {
            return leaderscore;
        }

        public String getTime() {
            return leadertime;
        }
    }

    public class MyAdapter extends RecyclerView.Adapter<MyAdapter.MyViewHolder> {

        private List<ExamItem> leaderboard;

        // Constructor
        public MyAdapter(List<ExamItem> leaderboard) {
            this.leaderboard = leaderboard;
        }

        @NonNull
        @Override
        public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.leaderboardcard, parent, false);
            return new MyViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
            ExamItem examItem = leaderboard.get(position);
            holder.leaderboardName.setText(examItem.getName());
            holder.leaderboardScore.setText(examItem.getScore());
            holder.leaderboardTime.setText(examItem.getTime());
        }

        @Override
        public int getItemCount() {
            return leaderboard.size();
        }

        // ViewHolder class
        class MyViewHolder extends RecyclerView.ViewHolder {
            TextView leaderboardName, leaderboardScore, leaderboardTime;
            public MyViewHolder(@NonNull View itemView) {

                super(itemView);

                leaderboardName = itemView.findViewById(R.id.leaderboardName);
                leaderboardScore = itemView.findViewById(R.id.txtScore);
                leaderboardTime = itemView.findViewById(R.id.txtTime);
            }
        }
    }
}