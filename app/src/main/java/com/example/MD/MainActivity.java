package com.example.MD;

import static com.example.MD.Admin.i;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
//import static com.example.MD.TerminalActivity.bluetoothSerial;

public class MainActivity extends AppCompatActivity {
    Button freemode, ordernow;
    Animation blink;
    MediaPlayer mMediaPlayer;
    private AlertDialog showSSIDDialog;
    private AlertDialog checkWifiAndShowDialog;
    private AlertDialog SSIDIncorrect;
    private AlertDialog connecting;
    private AlertDialog Dialog;
    private AlertDialog showNoInternetDialog;
    ImageView  wifiimg;


    private ProgressDialog progressDialog;
    SharedPreferences sharedPreferences;


    RelativeLayout relativeLayout;
    //    static int i = 0;
    String progress;
    Dialog dialogpick, dialogerror, dialogover;
    int cnt1 = 0;
    //    private BluetoothAdapter BA;
//    public static int Retrytime = 200000;
    ImageView Clean;
    ImageView logo;
    LinearLayout lyt_progress;
    //    private static final int REQUEST_ENABLE_BLUETOOTH = 1;
//    public static BluetoothSerial bluetoothSerialmain;
    Handler handlermain = new Handler();
    private String urlToCheck = "http://" +"10.42.0.1:5000" + ":" + 5000;
    Runnable runnablemain;
    int delay = 1000;
    SharedPreferences.OnSharedPreferenceChangeListener onSharedPreferenceChangeListener;

    String subtitle, BTaddress, BTname;
    private boolean crlf = false;
    Dialog dialogstock;
    Context context;
    TextView parameters, cowsnf, cowdensity, cowprotein, cowfat, buffalosnf, buffalodensity, buffaloprotein, buffalofat;

    int cnt2 = 0;

    public static int t = 0;
    SharedPreferences.OnSharedPreferenceChangeListener preferenceChangeListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //remove title bar  from window
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        //used for the full screen
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main);
        context = this;
        isUrlReady();
        IntentFilter filter = new IntentFilter("com.mdpuro.ACTION_CONNECTION_SUCCESS");
        LocalBroadcastManager.getInstance(this).registerReceiver(connectionReceiver, filter);
        sharedPreferences = getSharedPreferences("connectionPrefs", MODE_PRIVATE);



        // Register SharedPreferences listener
        // Initialize the listener
        preferenceChangeListener = (sharedPreferences, key) -> {
            if ("connection_successful".equals(key)) {
                boolean isConnected = sharedPreferences.getBoolean(key, false);
                if (isConnected) {
                    showNoInternetDialog.dismiss();
                }
            }
        };

        // Register the listener
        sharedPreferences.registerOnSharedPreferenceChangeListener(preferenceChangeListener);
        SharedPreferences sharedPreferences = getSharedPreferences("p006", MODE_PRIVATE);

        String val = sharedPreferences.getString("valuee", "");


        //This method overrides the default transition  animation when starting a new ACTIVITY
        //HERE it specifies no animation for entering and existing activity
        overridePendingTransition(0, 0);
//        bluetoothSerialmain = new BluetoothSerial(this, this);


        //these line loads an animation  resourse (defijned in animation blink.xml)these applied on UI element
        blink = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.anim_blink);
        ordernow = findViewById(R.id.order_now);
        freemode = findViewById(R.id.freemode);
        logo = findViewById(R.id.logomain);
//        lyt_progress = findViewById(R.id.lyt_progress);
        parameters = findViewById(R.id.quality);
        wifiimg =findViewById(R.id.wifi);

//
//        if (val.equals("free")) {
//            freemode.setVisibility(View.VISIBLE);
//            freemode.setAnimation(blink);
//            ordernow.setVisibility(View.GONE);
//        }
//        if (val.equals("paid")) {
//            freemode.setVisibility(View.GONE);
//            freemode.clearAnimation();
//            ordernow.setAnimation(blink);
//        }
//


//        BTname = sharedPreferences.getString("btname","");
//        BTaddress = sharedPreferences.getString("btadd","");


        parameters.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog();
            }


        });


        freemode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), Menu.class);
                startActivity(intent);
            }
        });

        ordernow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(getApplicationContext(), Menu.class);
                startActivity(intent);
            }
        });


// Call isUrlReady() to check if the URL is working or not


//-------------passcode----------
        logo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                i++;
                if (i == 5) {
                    i = 0;
                    Intent i = new Intent(getApplicationContext(), PasscodeActivity.class);
                    startActivity(i);
                    finish();
                }
            }
        });
    }



    //-------------------------------------------------------------------
    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        showExitConfirmationDialog();
    }


    private void showExitConfirmationDialog() {
        // Create an AlertDialog
        new AlertDialog.Builder(this)
                .setTitle("Exit Application")
                .setMessage("Are you sure you want to exit the application?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // User confirmed, exit the application
                        finishAffinity(); // Closes all activities in the app
                        System.exit(0);  // Optional: forcefully exit the application
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // User canceled, just dismiss the dialog
                        dialog.dismiss();
                    }
                })
                .show();
    }


    private void Errorfound() {
        dialogerror = new Dialog(this);
        dialogerror.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialogerror.setContentView(R.layout.errorfound);
        dialogerror.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialogerror.setCancelable(true);
        dialogerror.setCanceledOnTouchOutside(false);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialogerror.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;


        Button button = dialogerror.findViewById(R.id.okbtn);
//        button.setOnClickListener(new View.OnClickListener() {
////            @Override
//            public void onClick(View view) {
//
//                dialogerror.dismiss();
//                bluetoothSerialmain.write("(0,0,0,A,0,0)", crlf);
//               /* Intent intent = new Intent(getApplicationContext(), MainActivity.class);
//                startActivity(intent);*/
//                try {
//                    bluetoothSerial.stop();
//                }catch (Exception e){}
//
//            }
//        });

        if (!((Activity) context).isFinishing()) {
            //show dialog
            dialogerror.show();
        }
    }


    @SuppressLint("SuspiciousIndentation")
    private void stockrefiled() {
        dialogstock = new Dialog(this);
        dialogstock.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialogstock.setContentView(R.layout.stockrefailed);
        dialogstock.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialogstock.setCancelable(true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialogstock.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        Button button = dialogstock.findViewById(R.id.okbtn);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                dialogstock.dismiss();

            }
        });
        if (!((Activity) context).isFinishing()) {
            //show dialog
            dialogstock.show();
        }
    }
    public void isUrlReady() {
        Log.d("isUrlReady", "Checking if URL is ready...");

        // ExecutorService for the background task
        ExecutorService executorService = Executors.newSingleThreadExecutor();

        // Method to retry the check
        Runnable retryCheck = new Runnable() {
            @Override
            public void run() {
                executorService.execute(() -> {
                    boolean isB11Ready = false;
                    boolean isB3Ready = false;
                    boolean isServerUnavailable = false;

                    try {
                        // Log the URL being checked
                        URL url = new URL("http://10.42.0.1:5000");

                        Log.d("isUrlReady", "Connecting to URL: " + url.toString());

                        HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
                        urlConnection.setRequestMethod("GET");
                        urlConnection.setConnectTimeout(5000);
                        urlConnection.setReadTimeout(5000);

                        int responseCode = urlConnection.getResponseCode();
                        Log.d("isUrlReady", "Response Code: " + responseCode);

                        if (responseCode == HttpURLConnection.HTTP_OK) {
                            // Server responded OK
                            InputStream inputStream = urlConnection.getInputStream();
                            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                            StringBuilder response = new StringBuilder();
                            String line;
                            while ((line = reader.readLine()) != null) {
                                response.append(line);
                            }
                            String serverResponse = response.toString();
                            Log.d("isUrlReady", "Server Response: " + serverResponse);

                            if (serverResponse.contains("B11")) {
                                isB11Ready = true;
                            } else if (serverResponse.contains("B3")) {
                                isB3Ready = true;
                            }
                        } else {
                            isServerUnavailable = true;
                        }
                    } catch (IOException e) {
                        Log.e("isUrlReady", "Error connecting to server: " + e.getMessage());
                        isServerUnavailable = true;
                    }

                    final boolean finalIsB11Ready = isB11Ready;
                    final boolean finalIsB3Ready = isB3Ready;
                    final boolean finalIsServerUnavailable = isServerUnavailable;

                    // Update the UI on the main thread
                    runOnUiThread(() -> {
                        SharedPreferences sharedPreferences = getSharedPreferences("p006", MODE_PRIVATE);
                        String val = sharedPreferences.getString("valuee", "");


                        if (finalIsB11Ready) {
                            Log.d("isUrlReady", "B11 detected: Showing buttons and Connect popup");
                            wifiimg.setVisibility(View.GONE);

                            if ("free".equals(val)) {
                                freemode.setVisibility(View.VISIBLE);
                                freemode.setAnimation(blink);
                                ordernow.setVisibility(View.GONE);
                            } else if ("paid".equals(val)) {
                                freemode.setVisibility(View.GONE);
                                freemode.clearAnimation();
                                ordernow.setVisibility(View.VISIBLE);
                                ordernow.setAnimation(blink);
                            }
                        } else if (finalIsB3Ready) {
                            Log.d("isUrlReady", "B3 detected: Retrying in 30 seconds...");
                            wifiimg.setVisibility(View.VISIBLE);
                            freemode.setVisibility(View.INVISIBLE);
                            freemode.clearAnimation();
                            ordernow.setVisibility(View.INVISIBLE);
                            ordernow.clearAnimation();

                            // Retry after 30 seconds
                            new Handler(Looper.getMainLooper()).postDelayed(this, 30000);
                        } else if (finalIsServerUnavailable) {
                            Log.d("isUrlReady", "Server unavailable: Retrying in 30 seconds...");
                            wifiimg.setVisibility(View.VISIBLE);
                            freemode.setVisibility(View.INVISIBLE);
                            freemode.clearAnimation();
                            ordernow.setVisibility(View.INVISIBLE);
                            ordernow.clearAnimation();

                            // Retry after 30 seconds
                            new Handler(Looper.getMainLooper()).postDelayed(this, 30000);
                        }
                    });
                });
            }
        };

        // Start the first check
        retryCheck.run();
    }


    // BroadcastReceiver to listen for the connection success (B2)
    private BroadcastReceiver connectionReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            // If the connection was successful (B2), dismiss the "No Internet" dialog
            showNoInternetDialog.dismiss();

            // Save the connection status in SharedPreferences
            saveConnectionStatus(true); // Pass true because the "B2" response means success
            SharedPreferences sharedPreferences = getSharedPreferences("p006", MODE_PRIVATE);
            String val = sharedPreferences.getString("valuee", "");
            wifiimg.setVisibility(View.GONE);
            if ("free".equals(val)) {
                freemode.setVisibility(View.VISIBLE);
                freemode.setAnimation(blink);
                ordernow.setVisibility(View.GONE);
            } else if ("paid".equals(val)) {
                freemode.setVisibility(View.GONE);
                freemode.clearAnimation();
                ordernow.setVisibility(View.VISIBLE);
                ordernow.setAnimation(blink);
            }
        }
    };



    // Method to save connection status (B2) in SharedPreferences
    public void saveConnectionStatus(boolean isB2Received) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("connection_successful", isB2Received);
        editor.apply();
    }

//    @Override
//    protected void onPause() {
//        super.onPause();
//
//        // Check if sharedPreferences is not null before unregistering the listener
//        if (sharedPreferences != null) {
//            sharedPreferences.unregisterOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
//        }
//    }


    private void stockover() {
        dialogover = new Dialog(this); // Replace `context` with `this`
        dialogover.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialogover.setContentView(R.layout.stockover);
        dialogover.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialogover.setCancelable(true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialogover.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        Button button = dialogover.findViewById(R.id.okbtn);
        button.setOnClickListener(view -> dialogover.dismiss());

        if (!isFinishing()) {
            // Show dialog
            dialogover.show();
        }
    }

    private void dialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.snf);

        TextView cowsnf = dialog.findViewById(R.id.cowsnf);
        TextView cowdensity = dialog.findViewById(R.id.cowdensity);
        TextView cowprotein = dialog.findViewById(R.id.cowprotein);
        TextView cowfat = dialog.findViewById(R.id.cowfat);
        TextView buffalosnf = dialog.findViewById(R.id.buffalosnf);
        TextView buffalodensity = dialog.findViewById(R.id.buffalodensity);
        TextView buffaloprotein = dialog.findViewById(R.id.buffaloprotein);
        TextView buffalofat = dialog.findViewById(R.id.buffalofat);

        SharedPreferences sharedPreferences = getSharedPreferences("p006", MODE_PRIVATE);
        cowsnf.setText("COW SNF : " + sharedPreferences.getString("cowSNF", ""));
        cowdensity.setText("COW DENSITY :    " + sharedPreferences.getString("cowDensity", ""));
        cowprotein.setText("COW PROTEIN : " + sharedPreferences.getString("cowProtein", ""));
        cowfat.setText("COW FAT : " + sharedPreferences.getString("cowFat", ""));
        buffalosnf.setText("BUFFALO SNF : " + sharedPreferences.getString("buffaloSNF", ""));
        buffalodensity.setText("BUFFALO DENSITY : " + sharedPreferences.getString("buffaloDensity", ""));
        buffaloprotein.setText("BUFFALO PROTEIN : " + sharedPreferences.getString("buffaloProtein", ""));
        buffalofat.setText("BUFFALO FAT : " + sharedPreferences.getString("buffaloFat", ""));

        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.MATCH_PARENT;

        dialog.show();
    }
}