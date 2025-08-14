package com.example.languagetranslatorapp;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.ml.common.modeldownload.FirebaseModelDownloadConditions;
import com.google.firebase.ml.naturallanguage.FirebaseNaturalLanguage;
import com.google.firebase.ml.naturallanguage.translate.FirebaseTranslateLanguage;
import com.google.firebase.ml.naturallanguage.translate.FirebaseTranslator;
import com.google.firebase.ml.naturallanguage.translate.FirebaseTranslatorOptions;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private Spinner fromSpinner,toSpinner;
    private TextInputEditText sourceEdt;
    private ImageView micIV;
    private MaterialButton TranslateBtn;
    private TextView translatedTV;
    String[] fromLanguages ={"From","English","Arabic","Japanese","Hindi","Telugu","Tamil","Kannada"};
    String[] toLanguages={"To","English","Arabic","Japanese","Hindi","Telugu","Tamil","Kannada"};
    private static final int REQUEST_PERMISSION_CODE=1;
    int languageCode,fromLanguageCode,tolanguagecode=0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        fromSpinner= findViewById(R.id.idFromSpinner);
        toSpinner=findViewById(R.id.idToSpinner);
        sourceEdt=findViewById(R.id.idEdtSource);
        micIV=findViewById(R.id.idIVMic);
        TranslateBtn=findViewById(R.id.idBtnTranslate);
        translatedTV=findViewById(R.id.idTVTranslatedTV);
        fromSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                fromLanguageCode=getLanguageCode(fromLanguages[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
        ArrayAdapter fromAdapter=new ArrayAdapter(this,R.layout.spinner_item,fromLanguages);
        fromAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        fromSpinner.setAdapter(fromAdapter);
        toSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                tolanguagecode=getLanguageCode(toLanguages[position]);
            }


            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
       ArrayAdapter toAdapter =new ArrayAdapter(this,R.layout.spinner_item,toLanguages);
       toAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
       toSpinner.setAdapter(toAdapter);

        TranslateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                translatedTV.setText("");
                String sourceText = sourceEdt.getText().toString();

                if(sourceText.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please Enter Your Text", Toast.LENGTH_SHORT).show();
                } else if (fromLanguageCode == 0) {
                    Toast.makeText(MainActivity.this, "Please Select the Language", Toast.LENGTH_SHORT).show();
                } else if (tolanguagecode == 0) {
                    Toast.makeText(MainActivity.this, "Please select the language to translate", Toast.LENGTH_SHORT).show();
                } else {
                    // ✅ Call the translate method here
                    translateText(fromLanguageCode, tolanguagecode, sourceText);
                }
            }
        });

        micIV.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View v) {
             Intent i= new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
             i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
             i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
             i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Speak to Convert into Text");
             try {
                 startActivityForResult(i,REQUEST_PERMISSION_CODE);
             }catch (Exception e){
                 Toast.makeText(MainActivity.this,""+e,Toast.LENGTH_SHORT).show();
             }
         }
     });
    }


    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if (requestCode==REQUEST_PERMISSION_CODE){
            if (resultCode==RESULT_OK && data!=null){
                ArrayList<String> result =data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                sourceEdt.setText(result.get(0));
            }
        }
    }
    private void translateText(int fromLanguageCode,int tolanguagecode,String source){
        translatedTV.setText("Translating...");
        FirebaseTranslatorOptions options = new FirebaseTranslatorOptions.Builder()
                .setSourceLanguage(fromLanguageCode)
                .setTargetLanguage(tolanguagecode)
                .build();

        FirebaseTranslator translator= FirebaseNaturalLanguage.getInstance().getTranslator(options);
        FirebaseModelDownloadConditions conditions= new FirebaseModelDownloadConditions.Builder().build();
        translator.downloadModelIfNeeded(conditions).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                translatedTV.setText("Translating...");
                translator.translate(source).addOnSuccessListener(new OnSuccessListener<String>() {
                    @Override
                    public void onSuccess(String s) {
                        translatedTV.setText(s);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(MainActivity.this,"Fail to Translate:"+e.getMessage(),Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(MainActivity.this,"Fail to download model"+e.getMessage(),Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    public int getLanguageCode(String languages){
        int languageCode=0;
        switch (languages){
            case "English":
                languageCode= FirebaseTranslateLanguage.EN;
                break;
            case"Arabic":
                languageCode=FirebaseTranslateLanguage.AR;
                break;
            case"Japanese":
                languageCode=FirebaseTranslateLanguage.JA;
                break;
            case "Hindi":
                languageCode=FirebaseTranslateLanguage.HI;
                break;
            case "Telugu":
                languageCode=FirebaseTranslateLanguage.TE;
                break;
            case "Tamil":
                languageCode=FirebaseTranslateLanguage.TA;
                break;
            case "Kannada":
                languageCode=FirebaseTranslateLanguage.KN;
                languageCode=0;
        }
        return languageCode;
    }
}