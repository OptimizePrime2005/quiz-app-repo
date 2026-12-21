package com.example.quizapp;

import static android.content.Context.MODE_PRIVATE;
import static androidx.core.app.ActivityCompat.finishAffinity;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link OptionsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class OptionsFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    Button btnExit;

    Button btnSound;

    boolean isOptions = true;

    MediaPlayer SEbutton03a;

    public OptionsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment OptionsFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static OptionsFragment newInstance(String param1, String param2) {
        OptionsFragment fragment = new OptionsFragment();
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
        View contentView = inflater.inflate(R.layout.fragment_options, container, false);

        btnExit = contentView.findViewById(R.id.buttonExit);
        btnSound = contentView.findViewById(R.id.buttonSound);

        SEbutton03a = MediaPlayer.create(requireActivity().getApplicationContext(), R.raw.button03a);

        isOptions = true;
        setSoundButton();

        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog exitDialog = newExitDialog();
                exitDialog.show();
            }
        });

        btnSound.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences settings = requireActivity().getApplicationContext().getSharedPreferences("usersettings", MODE_PRIVATE);
                boolean sound = settings.getBoolean("sound", false);
                SharedPreferences.Editor editor = settings.edit();
                editor.putBoolean("sound", !sound);
                editor.apply();
                setSoundButton();
                playSound(SEbutton03a);
            }
        });

        return contentView;

    }

    public void playSound(MediaPlayer mediaPlayer) {
        SharedPreferences settings = requireActivity().getApplicationContext().getSharedPreferences("usersettings", MODE_PRIVATE);
        if(settings.getBoolean("sound", false) && isOptions){
            mediaPlayer.start();
        }
    }

    public void setSoundButton(){
        SharedPreferences settings = requireActivity().getApplicationContext().getSharedPreferences("usersettings", MODE_PRIVATE);
        boolean sound = settings.getBoolean("sound", false);
        if(sound){
            btnSound.setText("Sound: On");
            btnSound.setBackgroundColor(Color.rgb(255, 255, 255));
            btnSound.setTextColor(Color.rgb(103, 80, 164));
        } else {
            btnSound.setText("Sound: Off");
            btnSound.setBackgroundColor(Color.rgb(103, 80, 164));
            btnSound.setTextColor(Color.rgb(255, 255, 255));
        }
    }

    AlertDialog newExitDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setMessage("Are you sure you want to exit?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finishAffinity(getActivity());
            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                //go back to options
            }
        });
        return builder.create();
    }
}