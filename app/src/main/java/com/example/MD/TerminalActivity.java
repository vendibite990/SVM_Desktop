package com.example.MD;

import static com.example.MD.Menu.hasordecode;
import static com.example.MD.Menu.hasordecodeliststock;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.MD.R;


import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.BreakIterator;
import java.util.Iterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.net.ssl.HttpsURLConnection;

import pl.droidsonroids.gif.GifImageView;

public class  TerminalActivity extends AppCompatActivity {
    TextView display;
    private ScrollView svTerminal;
    private TextView tvTerminal;
    private EditText etSend;
    private MenuItem actionConnect, actionDisconnect;
    private boolean crlf = false;
    TextView plswait;
    Handler handler = new Handler();
    Handler handlerorder = new Handler();
    Handler handlerordercompleted = new Handler();
    Handler handlerorderprocess = new Handler();
    Runnable runnable, runnableorder, runnableordercompleted;
    int delay = 1000;
    Dialog dialogpick, dialogpleasewait, orderlist, dialog1, dialogbottle, dialogsuccs, dialogsuccs1, dialogsuccs3, dialogsuccs6, dialogsuccs33;
    GifImageView GIFProcess;
    LinearLayout lyt_progress;
    String BTaddress, BTname;
    int delayorder = 13000;
    int delayordercompleted = 2000;
    int delayordercompletedlist = 1000;
    String subtitle;
    int cnt = 0;
    int cnt1 = 0;
    int cnt2 = 0;
    static int y = 0;
    int cnt3 = 0;
    TextView textView;
    MediaPlayer pleasewaitaudio, dishreadyaudio, thankyouaudio, supportaudio;
    String dish_1, dish_2, dish_3, dish_4, dish_5;
    ProgressDialog progressDialog;
    Context context;
    String Modelno, ModelName;
    Animation blink;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_terminal);
        context = this;
        this.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);

        // Fetch the Machine ID from SharedPreferences



        // Log the Machine ID for debugging

        // Find UI views and set listeners
        plswait = findViewById(R.id.pleasewait);
        svTerminal = (ScrollView) findViewById(R.id.terminal);
        tvTerminal = (TextView) findViewById(R.id.tv_terminal);
        etSend = (EditText) findViewById(R.id.et_send);
        lyt_progress = findViewById(R.id.lyt_progress);

        GIFProcess = findViewById(R.id.gif);
        textView = findViewById(R.id.textviewprogress);
        blink = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.anim_blink);
        SharedPreferences sharedPreferences = getSharedPreferences("p006", MODE_PRIVATE);

        String machineId = sharedPreferences.getString("machineId", "defaultMachineId"); // Use a default value if not set
        Log.d("TerminalActivity", "Machine ID: " + machineId);



        try {
            pleasewaitaudio = new MediaPlayer();
            pleasewaitaudio = MediaPlayer.create(this, R.raw.its_being_prepaired_pls_wait);
            pleasewaitaudio.setAudioStreamType(AudioManager.STREAM_MUSIC);
            pleasewaitaudio.setLooping(false);
            pleasewaitaudio.start();
        } catch (Exception e) {
        }
         updateStock();
        String bitdata = hasordecode.get("D");
        if (bitdata != null) {
            Log.d("Code", bitdata);
        } else {
            Log.d("Code", "bitdata is null");
        }

        if (bitdata != null) {
            sendCommandToServer(bitdata.getBytes());
        } else {
            Log.e("Error", "bitdata is null, cannot send command");
        }

        // Start checking
        checkReceivedData();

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
                        finish(); // Close the activity
                        System.exit(0); // Optional: forcefully exit the application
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


    @Override
    public void onResume() {
        super.onResume();
//        setFilters();  // Start listening notifications from UsbService
//        startService(EthernetService.class, EthernetConnection, null);

// Start UsbService(if it was not started before) and Bind it
    }

    // Method to check received data and handle the loop

    String receivedBitData = "B11";
    int count = 0;
    Handler handlerforcheck = new Handler();
    final String[] temp = {""};

    private void checkReceivedData() {
        getCommandfromServer(new CommandCallback() {

            @Override
            public void onResult(String result) {
                if (result == null) {
                    // Stop the loop if there's an error (null result)
                    Log.d("Error", "Error occurred while getting data from server");
                    return; // Exit the loop
                }
                count++;
                if (count == 50) {
                    Log.d("Stopping", "So many time API hit stopping!");
                    return;
                }
                receivedBitData = result.substring(1, result.length() - 1);
                Log.d("temp", temp[0]);
                Log.d("result",receivedBitData);
                if(temp[0].equals(receivedBitData)){
                    Log.d("same","same result do nothing");
                } else{
                    // Update receivedBitData with the server result
                    Log.d("recieved bitsdata",receivedBitData);

                    if (receivedBitData.equals("B11")) {
                        try {  // showDialogProductYellow();
                            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {

                                private EthernetService sendCommandToServer;

                                @Override
                                public void run() {
                                    handler.removeCallbacks(runnable);
                                    int cnt4 = 0;
                                    cnt4++;
                                    if (cnt4 == 1) {
                                        String bitdata = hasordecode.get("D");
                                        Log.e("Code", bitdata);
                                        // if UsbService was correctly binded, Send data
                                        //                                        sendCommandToServer.write(bitdata.getBytes());
                                        BreakIterator display = null;
                                        display.setText("");
                                    }
                                }

                            }, 5000);

                        } catch (Exception e) {
                        }

                    }
                    if (receivedBitData.equals("B6")) {
                        try {
                            orderlist.dismiss();
                            dialogsuccs.dismiss();
                            dialogsuccs6.dismiss();
                            dialogsuccs3.dismiss();
                            dialogsuccs33.dismiss();

                        } catch (Exception e) {
                            Log.d("error in B6",e.toString());
                        }

                        //showDialogProductYellow2();
                        cnt++;
                        if (cnt == 1) {
    //                        display.setText("");

                            try {
                                dialogsuccs.dismiss();
                                dialogsuccs6.dismiss();
                                dialogsuccs3.dismiss();
                                dialogsuccs33.dismiss();

                            } catch (Exception e) {
                                Log.d("error in B6",e.toString());
                            }

                        }
                    }

                    if (receivedBitData.equals("B1")) {
                        try {  // showDialogProductYellow();
                            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {

                                private EthernetService sendCommandToServer;

                                @Override
                                public void run() {
                                    handler.removeCallbacks(runnable);
                                  Errorfound();

                                }

                            }, 5000);

                        } catch (Exception e) {
                        }

                    }
                    if (receivedBitData.equals("B3")) {

                        showDialogProductYellow6();
                        try {
    //                        dialogsuccs3.dismiss();
                            Log.d("in the try of B3"," I am in try of B3 line 243");
                        } catch (Exception e) {
                            Log.d("error in B3",e.toString());
                        }
                    }
                    if (receivedBitData.equals("B5")) {
                        try {
                            orderlist.dismiss();
    //                        dialogsuccs1.dismiss();
                            Log.d("in the try of B3"," I am in try of B3 line 243");

                        } catch (Exception e) {
                            Log.d("error in B5",e.toString());

                        }
                        // Toast.makeText(mActivity.get(), "processing",Toast.LENGTH_LONG).show();
                        cnt1++;
                        if (cnt1 == 1) {

                            display.setText("");
                            try {
                                dialogsuccs6.dismiss();
                                dialogsuccs3.dismiss();
                                dialogsuccs33.dismiss();
                            } catch (Exception e) {
                                Log.d("error in B5",e.toString());

                            }
                        }
                    } else if (receivedBitData.equals("B4,B,B")) {

                        cnt++;
                        try {
                            if (cnt == 1) {
                                Insertbottle();
                            }
                        } catch (Exception e) {
                            Log.d("error in B4",e.toString());

                        }


                    } else if (receivedBitData.equals("1,1,1B4,B,B")) {

                        cnt++;
                        try {
                            if (cnt == 1) {
                                Insertbottle();
                            }
                        } catch (Exception e) {
                            Log.d("error in B kaypan",e.toString());

                        }

                    }
                    else if (receivedBitData.equals("B11,B11,B1,1,1B4,B,B")) {
                        cnt++;
                        try {
                            if (cnt == 1) {
                                Insertbottle();
                            }
                        } catch (Exception e) {
                            Log.d("error in B kaypan",e.toString());

                        }
                    } else if (receivedBitData.equals("B10")) {

                        Log.d("in B10","we are in B10");
                        try {
                            cnt2++;
                            if (cnt2 == 1) {
                                try {

                                    orderlist.dismiss();
                                    sendStockDataToServer();
                                    thankyouaudio();
                                    // Assuming menuDetailsString and totalAmount are available from the intent or somewhere
                                    String menuDetailsString = getIntent().getStringExtra("menuDetails");
                                    String totalAmount = getIntent().getStringExtra("totalAmount");

                                    if (totalAmount == null || totalAmount.isEmpty()) {
                                        Log.e("Error", "Total amount is null or empty");
                                        totalAmount = "0"; // Provide a default value if needed
                                    }

                                    // Check if menuDetailsString is not null
                                    if (menuDetailsString != null) {
                                        try {
                                            // Convert the JSON string to a JSONObject
                                            JSONObject menuDetailsJson = new JSONObject(menuDetailsString);

                                            // Log the details for debugging
                                            Log.d("ReceivedMenuDetails", menuDetailsJson.toString());

                                            // Dynamically construct the URL
                                            String apiUrl = constructApiUrl(menuDetailsJson, totalAmount);

                                            // Log the constructed API URL
                                            Log.d("ConstructedApiUrl", apiUrl);

                                            // Send the API request
                                            sendMenuDetailsToApi(apiUrl);

                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                } catch (Exception e) {
                                    Log.d("error in B10",e.toString());
                                }
                            }

                        } catch (Exception e) {
                            Log.d("error in B10",e.toString());

                        }
                        return;
                    }
                    if (receivedBitData.equals("B12")) {
                        try {

                            //dialogsuccs33.dismiss();
                            firstordercomplted();
    //                        dialogsuccs1.dismiss();
    //                        dialogsuccs.dismiss();
                        } catch (Exception e) {
                            Log.d("error in B12",e.toString());
                            Errorfound();

                        }
                    }



                    // Update temp after processing to track the last result received

                }
                handlerforcheck.postDelayed(() -> {
                    Log.d("Continuing", "Continuing to check data from server...");
                    checkReceivedData(); // Recursive call after the delay
                }, 1000);
                temp[0] = receivedBitData;
            }
            // Method to construct the API URL
            public String constructApiUrl(JSONObject menuDetailsJson, String totalAmount) throws JSONException, UnsupportedEncodingException {
                String baseUrl = "https://mdvmm.vendibite.com/machinetoserver.php?action=place_order";

                // Fetch machine ID dynamically from SharedPreferences
                SharedPreferences r = getSharedPreferences("p006", MODE_PRIVATE);
                String machineId = r.getString("machineId", "defaultMachineId");

                // Fetch RFID dynamically from SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences("user_data", MODE_PRIVATE);
//                String rfid = sharedPreferences.getString("rfid_id", "defaultRFID");

                // Log retrieved values
//                Log.d("constructApiUrl", "Machine ID: " + machineId + ", RFID: " + rfid);
                Log.d("constructApiUrl", "Total Amount: " + totalAmount);

                // Build the order_details string with proper encoding
                StringBuilder orderDetailsBuilder = new StringBuilder();
                Iterator<String> keys = menuDetailsJson.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    JSONObject dish = menuDetailsJson.getJSONObject(key);

                    String name = URLEncoder.encode(dish.getString("name"), "UTF-8");
                    String quantity = dish.getString("quantity");
                    String total = dish.getString("total"); // Fetch the 'total' field

                    // Log each dish processed, including 'total'
                    Log.d("constructApiUrl", "Dish added: " + name + " - Quantity: " + quantity + " - Total: " + total);

                    // Add name, quantity, and total to the order details string
                    orderDetailsBuilder.append(name).append("-").append(quantity).append("-").append(total);

                    if (keys.hasNext()) {
                        orderDetailsBuilder.append(",");
                    }
                }

                // Construct the complete URL including the RFID and Total Amount
                String constructedUrl = baseUrl + "&machine_id=" + machineId +
                        "&order_details=" + orderDetailsBuilder.toString() +
                        "&amount=" + totalAmount ;


                // Log the constructed URL for debugging
                Log.d("constructApiUrl", "Final Constructed URL: " + constructedUrl);

                return constructedUrl;
            }

            // Function to send data to the API using the constructed URL
            private void sendMenuDetailsToApi(String apiUrl) {
                // Initialize the Volley RequestQueue
                RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());

                Log.d("sendMenuDetailsToApi", "Sending request to URL: " + apiUrl); // Log the API URL

                // Create a StringRequest to send the GET request
                StringRequest stringRequest = new StringRequest(
                        Request.Method.GET,
                        apiUrl,
                        response -> {
                            // Log the server's response
                            Log.d("ApiResponse", "Server Response: " + response);

                            // Show a success message
                            Toast.makeText(getApplicationContext(), "Order sent successfully!", Toast.LENGTH_SHORT).show();
                        },
                        error -> {
                            // Log the error details
                            Log.e("ApiError", "Error Response: " + error.toString());

                            // Show an error message
                            // Toast.makeText(getApplicationContext(), "Error sending data to API", Toast.LENGTH_SHORT).show();
                        }
                );

                // Set a retry policy for the request
                stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                        20000, // 20 seconds timeout
                        3, // Retry up to 3 times
                        2.0f // Backoff multiplier
                ));

                // Add the request to the Volley RequestQueue
                requestQueue.add(stringRequest);
            }

            private void firstordercomplted() {


                Log.d("in somewhere", "I am in the firstordercompleted function");
                try {
                    Log.d("Debug", "Initializing orderlist dialog.");

                    runOnUiThread(() -> {
                        orderlist = new Dialog(context);
                        orderlist.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        orderlist.setContentView(R.layout.ordernamelist);
                        orderlist.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                        orderlist.setCancelable(true);

                        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
                        lp.copyFrom(orderlist.getWindow().getAttributes());
                        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
                        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
                        orderlist.getWindow().setAttributes(lp);

                        TextView textView = orderlist.findViewById(R.id.orderlist);
                        if (textView != null) {
                            textView.setText("Order Completed ");
                        } else {
                            Log.d("Debug", "TextView orderlist is null.");
                        }

                        orderlist.show();

                        Log.d("Debug", "Dialog displayed successfully.");
                    });
                } catch (Exception e) {
                    Log.d("Debug", "Error displaying dialog: " + e.toString());
                }
                try {


                    dishreadyaudio = new MediaPlayer();
                    dishreadyaudio = MediaPlayer.create(getApplicationContext(), R.raw.orderready);
                    dishreadyaudio.setAudioStreamType(AudioManager.STREAM_MUSIC);
                    dishreadyaudio.setLooping(false);
                    dishreadyaudio.start();

                    // Pause the current thread for 2 seconds
                    Thread.sleep(4000);

                    dishreadyaudio.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                        @Override
                        public void onCompletion(MediaPlayer mp) {
                            if (mp != null) {
                                mp.release();  // Release MediaPlayer when audio finishes
                            }
                        }
                    });

//                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
//                    startActivity(intent);
//                    finish();
                }catch (Exception e){
                    Log.d("error in ", "error in thank you audio");
                }
            }
            private void showDialogProductYellow6() {
                Log.d("dialog product yellow"," I am in showdialogproductyellow line 243");

            }
            private void thankyouaudio() {
                try {
                    // Check if another MediaPlayer instance is playing
                    if (thankyouaudio != null && thankyouaudio.isPlaying()) {
                        // Wait for the current audio to complete before playing the thankyouaudio
                        thankyouaudio.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                            @Override
                            public void onCompletion(MediaPlayer mp) {
                                // Play the thankyou audio once the current audio completes
                                try {
                                    thankyouaudio = new MediaPlayer();
                                    thankyouaudio = MediaPlayer.create(getApplicationContext(), R.raw.thankyouvisitagain);
                                    thankyouaudio.setAudioStreamType(AudioManager.STREAM_MUSIC);
                                    thankyouaudio.setLooping(false);
                                    thankyouaudio.start();

                                    thankyouaudio.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                                        @Override
                                        public void onCompletion(MediaPlayer mp) {
                                            if (mp != null) {
                                                mp.release();  // Release MediaPlayer when audio finishes
                                            }
                                        }
                                    });
                                    // Pause the current thread for 2 seconds
                                    Thread.sleep(3000);
                                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                                    startActivity(intent);
                                    finish();

                                }catch (Exception e){
                                    Log.d("error in thank you ", e.toString());
                                }
                            }
                        });
                    } else {
                        // No audio is playing, so play thankyou audio immediately
                        try {
                            thankyouaudio = new MediaPlayer();
                            thankyouaudio = MediaPlayer.create(getApplicationContext(), R.raw.thankyouvisitagain);
                            thankyouaudio.setAudioStreamType(AudioManager.STREAM_MUSIC);
                            thankyouaudio.setLooping(false);
                            thankyouaudio.start();

                            thankyouaudio.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                                @Override
                                public void onCompletion(MediaPlayer mp) {
                                    if (mp != null) {
                                        mp.release();  // Release MediaPlayer when audio finishes
                                    }
                                }
                            });
                            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                            startActivity(intent);
                            finish();

                        }catch (Exception e){
                            Log.d("error in thank you ", e.toString());
                        }

                    }

                } catch (Exception e) {
                    Log.d("Error in thank you", e.toString());
                }
            }
        });
    }


    private void setFilters() {
        try {
            IntentFilter filter = new IntentFilter();
            filter.addAction(EthernetService.ACTION_Ethernet_PERMISSION_GRANTED);
            filter.addAction(EthernetService.ACTION_NO_ETHERNET);
            filter.addAction(EthernetService.ACTION_ETHERNET_DISCONNECTED);
            filter.addAction(EthernetService.ACTION_ETHERNET_NOT_SUPPORTED);
            filter.addAction(EthernetService.ACTION_Ethernet_PERMISSION_GRANTED);

        } catch (Exception e) {
            Log.d("error in kuthetari",e.toString());

        }
    }

    //-----------------------------
    public class MyHandler extends Handler {
        private final WeakReference<TerminalActivity> mActivity;

        public MyHandler(TerminalActivity activity) {
            super(Looper.getMainLooper());
            mActivity = new WeakReference<>(activity);
        }
        @Override
        public void handleMessage(Message msg) {


            Log.d("msg", "hello how are you");

            switch (msg.what) {
                case EthernetService.MESSAGE_FROM_SERIAL_PORT:
                    String data = (String) msg.obj;
                    mActivity.get().display.append(data);
                    //   mActivity.get().display.setText(data);
                    String var = mActivity.get().display.getText().toString();
                    //  Toast.makeText(context, var,Toast.LENGTH_LONG).show();

                    if (var.contains("B11")) {
                        try {  // showDialogProductYellow();
                            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {

                                private EthernetService sendCommandToServer;

                                @Override
                                public void run() {
                                    handler.removeCallbacks(runnable);
                                    int cnt4 = 0;
                                    cnt4++;
                                    if (cnt4 == 1) {
                                        String bitdata = hasordecode.get("D");
                                        Log.e("Code", bitdata);
                                        // if UsbService was correctly binded, Send data
//                                        sendCommandToServer.write(bitdata.getBytes());
                                        display.setText("");
                                    }
                                }

                            }, 5000);

                        } catch (Exception e) {
                        }

                    }
                    if (var.contains("B6")) {
                        cnt++;
                        if (cnt == 1) {
                            display.setText("");

                            try {
                                dialogsuccs.dismiss();
                                dialogsuccs6.dismiss();
                                dialogsuccs3.dismiss();
                                dialogsuccs33.dismiss();

                            } catch (Exception e) {
                            }

                        }
                    }


                    if (var.contains("B3")) {
//                        showDialogProductYellow6();
                        try {
                            dialogsuccs3.dismiss();
                        } catch (Exception e) {
                        }

                    }


                    if (var.contains("B5")) {
                        try {
                            dialogsuccs1.dismiss();

                        } catch (Exception e) {
                        }

                        cnt1++;
                        if (cnt1 == 1) {

                            display.setText("");
                            try {
                                dialogsuccs6.dismiss();
                                dialogsuccs3.dismiss();
                                dialogsuccs33.dismiss();
                            } catch (Exception e) {
                            }
                        }
                    } else if (var.contains("B4,B,B")) {

                        cnt++;
                        try {
                            if (cnt == 1) {
                                Insertbottle();
                            }
                        } catch (Exception e) {
                        }


                    } else if (var.contains("1,1,1B4,B,B")) {

                        cnt++;
                        try {
                            if (cnt == 1) {
                                Insertbottle();
                            }
                        } catch (Exception e) {
                        }

                    } else if (var.contains("B11,B11,B1,1,1B4,B,B")) {

                        cnt++;
                        try {
                            if (cnt == 1) {
                                Insertbottle();
                            }
                        } catch (Exception e) {
                        }
                    } else if (var.contains("B10")) {
                        try {

                            cnt2++;
                            if (cnt2 == 1) {
                                try {
                                    // Send stock data to server
//                                    thankyouaudio();
                                } catch (Exception e) {
                                }

                            }

                        } catch (Exception e) {
                        }

                    }
                    else if (var.contains("B1")) {
                        try {

                            cnt2++;
                            if (cnt2 == 1) {
                                try {

                                    Errorfound();
                                } catch (Exception e) {

                                }

                            }

                        } catch (Exception e) {
                        }

                    }

                    if (var.contains("B12")) {
                        //  Toast.makeText(mActivity.get(), "Completed",Toast.LENGTH_LONG).show();
                        try {
//                            firstordercomplted();
                            //dialogsuccs33.dismiss();
                            dialogsuccs1.dismiss();
                            dialogsuccs.dismiss();
                        } catch (Exception e) {
                        }

                    }


                    break;

                case EthernetService.CTS_CHANGE:
                    Toast.makeText(mActivity.get(), "CTS_CHANGE", Toast.LENGTH_LONG).show();
                    break;
                case EthernetService.DSR_CHANGE:
                    Toast.makeText(mActivity.get(), "DSR_CHANGE", Toast.LENGTH_LONG).show();
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + msg.what);
            }
        }
    }

    //------------------------------
    @Override
    public void onPause() {
        super.onPause();
    }

    private void updateStock() {
        Log.d("check", "Inside updateStock");

        try {
            SharedPreferences sharedPreferences = getSharedPreferences("jc", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();

            int[] dishStock = new int[6];
            Integer[] val = new Integer[6];
            boolean stockUpdated = false;

            for (int i = 0; i < 6; i++) {
                String stockKey = "stock" + (i + 1);
                String stockValue = sharedPreferences.getString(stockKey, "0");

                try {
                    // Validate stock value and parse it
                    dishStock[i] = Integer.parseInt(stockValue);
                } catch (NumberFormatException e) {
                    Log.e("check", "Invalid stock value for " + stockKey + ", defaulting to 0");
                    dishStock[i] = 0;  // Default to 0 if parsing fails
                }

                // Ensure val[i] has a valid value, default to 0 if null
                val[i] = hasordecodeliststock.get(String.valueOf(i + 1));
                if (val[i] == null) val[i] = 0;  // Default to 0 if null

                // Update stock if valid
                if (val[i] > 0 && dishStock[i] >= val[i]) {
                    dishStock[i] -= val[i];
                    editor.putString(stockKey, String.valueOf(dishStock[i]));
                    stockUpdated = true;
                    Log.d("check", stockKey + " updated to " + dishStock[i]);
                } else if (val[i] > 0) {
                    Log.e("check", "Insufficient stock for " + stockKey);
                }
            }

            // Apply the changes and send data if stock was updated
            if (stockUpdated) {
                // Use runOnUiThread to ensure UI updates happen on the main thread
                runOnUiThread(() -> {
                    editor.apply();  // Apply changes to SharedPreferences

                    Log.d("check", "Stock successfully updated and sent to server.");
                });
            } else {
                Log.d("check", "No stock was updated.");
            }

        } catch (Exception e) {
            Log.e("check", "Error updating stock: " + e.toString());
        }
    }

    public void sendStockDataToServer() {
        ExecutorService executorService = Executors.newSingleThreadExecutor();

        executorService.execute(() -> {
            String result = null;

            try {
                // Fetch stored Machine ID from SharedPreferences
                SharedPreferences sharedPreferences = getSharedPreferences("p006", MODE_PRIVATE);
                String machineId = sharedPreferences.getString("machineId", "default_id"); // Use a default ID if not found

                SharedPreferences sharedPreferencesforstock = getSharedPreferences("jc", MODE_PRIVATE);
                SharedPreferences sharedPreferencesforname = getSharedPreferences("p006", MODE_PRIVATE);
                SharedPreferences sharedPreferencesforstatus = getSharedPreferences("p006", MODE_PRIVATE);

                String[] dishStockArray = new String[5];
                String[] dishnameArray = new String[5];
                String[] dishStatusArray = new String[5];

                StringBuilder resultb = new StringBuilder();

                for (int i = 0; i < 5; i++) {
                    String stockKey = "stock" + (i + 1);
                    String nameKey = "dish" + (i + 1);
                    String statusKey = "dishstatus" + (i + 1);

                    dishStockArray[i] = sharedPreferencesforstock.getString(stockKey, "0");
                    dishnameArray[i] = sharedPreferencesforname.getString(nameKey, "0");
                    dishStatusArray[i] = sharedPreferencesforstatus.getString(statusKey, "disable");

                    Log.d("Dish Data", "Dish " + (i + 1) + ": Stock=" + dishStockArray[i] + ", Name=" + dishnameArray[i] + ", Status=" + dishStatusArray[i]);
                }

                resultb.append("[{");
                for (int i = 0; i < 5; i++) {
                    if (dishStatusArray[i].equals("enable")) {
                        resultb.append("\"quantity").append(i + 1).append("\":").append(dishStockArray[i]).append(",");
                    }
                }

                if (resultb.charAt(resultb.length() - 1) == ',') {
                    resultb.deleteCharAt(resultb.length() - 1);
                }

                resultb.append(",");

                for (int i = 0; i < 5; i++) {
                    if (dishStatusArray[i].equals("enable")) {
                        resultb.append("\"name").append(i + 1).append("\":\"").append(dishnameArray[i]).append("\"").append(",");
                    }
                }

                if (resultb.charAt(resultb.length() - 1) == ',') {
                    resultb.deleteCharAt(resultb.length() - 1);
                }

                resultb.append("}]");

                Log.d("Constructed Data", resultb.toString());

                if (resultb.toString().equals("{}")) {
                    Log.d("sendStockDataToServer", "No enabled dishes to send.");
                    return;
                }

                String encodedData = URLEncoder.encode(resultb.toString(), "UTF-8");

                // Use dynamically fetched machineId in the URL
                String urlString = "https://mdvmm.vendibite.com/machinetoserver.php?action=update_stock&machine_unique_id=" + machineId + "&stock_data=" + encodedData;
                Log.d("sendStockDataToServer", "Sending URL to server: " + urlString);

                URL url = new URL(urlString);
                HttpsURLConnection urlConnection = (HttpsURLConnection) url.openConnection();
                urlConnection.setUseCaches(false);
                urlConnection.addRequestProperty("Cache-Control", "no-cache");
                urlConnection.addRequestProperty("Pragma", "no-cache");
                urlConnection.setRequestMethod("GET");
                urlConnection.setConnectTimeout(60000);
                urlConnection.setReadTimeout(60000);

                int responseCode = urlConnection.getResponseCode();
                Log.d("ServerResponse", "Response Code: " + responseCode);

                if (responseCode == HttpsURLConnection.HTTP_OK) {
                    InputStream inputStream = urlConnection.getInputStream();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    result = response.toString();
                    Log.d("ServerResponse", "Response Body: " + result);
                } else {
                    result = "Error: Server returned response code " + responseCode;
                    Log.e("ServerResponse", result);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result = "Error sending stock data: " + e.getMessage();
                Log.e("sendStockDataToServer", result);
            }

            final String finalResult = result;

            runOnUiThread(() -> {
                Log.d("sendStockDataToServer", "Final Server Response: " + finalResult);

                if (finalResult != null && finalResult.contains("success")) {
                    Log.d("sendStockDataToServer", "Stock data updated successfully.");
                } else {
                    Log.d("sendStockDataToServer", "Failed to update stock data.");
                }
            });
        });
    }

    private void Errorfound() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.errorfound);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false); // Prevent manual dismissal

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        Button button = dialog.findViewById(R.id.okbtn);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handler.removeCallbacksAndMessages(null); // Remove any pending tasks
                dialog.dismiss();
                navigateToMainActivity();
            }
        });

        dialog.show();

        // Auto dismiss after 5 seconds and go to MainActivity
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (dialog.isShowing()) {
                    dialog.dismiss();
                    navigateToMainActivity();
                }
            }
        }, 5000); // 5000ms = 5 seconds
    }

    // Separate method to handle navigation
    private void navigateToMainActivity() {
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }


    private void stockrefiled() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.stockrefailed);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        Button button = dialog.findViewById(R.id.okbtn);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handler.removeCallbacks(runnable);
                dialog.dismiss();
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
            }
        });
        dialog.show();
    }
    private void Pleasewait() {
        dialogpleasewait = new Dialog(this);
        dialogpleasewait.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialogpleasewait.setContentView(R.layout.pleasewait);
        dialogpleasewait.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialogpleasewait.setCancelable(true);
        dialogpleasewait.setCanceledOnTouchOutside(false);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialogpleasewait.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialogpleasewait.show();
    }
    private void orderlist() {
        try {
            Log.d("Debug", "Initializing orderlist dialog.");

            runOnUiThread(() -> {
                orderlist = new Dialog(this);
                orderlist.requestWindowFeature(Window.FEATURE_NO_TITLE);
                orderlist.setContentView(R.layout.ordernamelist);
                orderlist.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                orderlist.setCancelable(true);

                WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
                lp.copyFrom(orderlist.getWindow().getAttributes());
                lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
                lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
                orderlist.getWindow().setAttributes(lp);

                TextView textView = orderlist.findViewById(R.id.orderlist);
                if (textView != null) {
                    textView.setText("Order Completed ");
                } else {
                    Log.d("Debug", "TextView orderlist is null.");
                }

                orderlist.show();

                Log.d("Debug", "Dialog displayed successfully.");
            });
        } catch (Exception e) {
            Log.d("Debug", "Error displaying dialog: " + e.toString());
        }
    }
    private void stockover() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.stockover);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(false);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;


        Button button = dialog.findViewById(R.id.okbtn);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handler.removeCallbacks(runnable);
                dialog.dismiss();
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
            }
        });
        dialog.show();
    }

    private void ordercompleted() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog.setContentView(R.layout.ordercompleted);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(false);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        handlerordercompleted.postDelayed(runnableordercompleted = new Runnable() {
            public void run() {
                handlerordercompleted.postDelayed(runnableordercompleted, delayordercompleted);
                dialog.dismiss();
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
                handlerordercompleted.removeCallbacks(runnableordercompleted);

            }
        }, delayordercompleted);
        super.onResume();

        Button button = dialog.findViewById(R.id.okbtn);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
            }
        });
        dialog.show();
    }

    private void pickdish() {
        dialog1 = new Dialog(this);
        dialog1.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialog1.setContentView(R.layout.pickdish);
        dialog1.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog1.setCancelable(true);
        dialog1.setCanceledOnTouchOutside(false);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog1.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.WRAP_CONTENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        handlerordercompleted.postDelayed(runnableordercompleted = new Runnable() {
            public void run() {
                handlerordercompleted.postDelayed(runnableordercompleted, delayordercompleted);
                // dialog1.dismiss();

                handlerordercompleted.removeCallbacks(runnableordercompleted);

            }
        }, delayordercompleted);
        super.onResume();

        Button button = dialog1.findViewById(R.id.okbtn);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog1.dismiss();
            }
        });
        dialog1.show();
    }

    public void audio() {
        thankyouaudio = new MediaPlayer();
        thankyouaudio = MediaPlayer.create(this, R.raw.thankyouvisitagain);
        thankyouaudio.setAudioStreamType(AudioManager.STREAM_MUSIC);
        thankyouaudio.setLooping(false);
        thankyouaudio.start();
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        startActivity(intent);

    }

    private void Insertbottle() {
        dialogbottle = new Dialog(this);
        dialogbottle.requestWindowFeature(Window.FEATURE_NO_TITLE); // before
        dialogbottle.setContentView(R.layout.insertbottle);
        dialogbottle.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialogbottle.setCancelable(true);
    }

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    // Function to send the command to the Raspberry Pi server via HTTP GET request
    private void sendCommandToServer(final byte[] command) {
        executorService.execute(() -> {
            String result;
            try {
                // Construct the URL for sending the command
                String urlString = "http://" + "10.42.0.1" + ":" + 5000 + "/sendbits?bits=" + new String(command);
                URL url = new URL(urlString);
                HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("GET");

                // Read the response from the server
                BufferedReader in = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                // Assign the response to result
                result = response.toString();
            } catch (Exception e) {
                e.printStackTrace();
                result = "Error sending command";
            }

            // Handle server response on the UI thread
            final String finalResult = result;
            runOnUiThread(() -> {
                // Update UI or display a toast here
                Log.d("Server response: ", finalResult);
            });
        });
    }

    public interface CommandCallback {
        void onResult(String result);
    }

    private void getCommandfromServer(CommandCallback callback) {
        try {
            executorService.execute(() -> {
                String result;
                try {
                    // Construct the URL for sending the command
                    String urlString = "http://" + "10.42.0.1" + ":" + 5000 + "/getbits";
                    URL url = new URL(urlString);
                    HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
                    urlConnection.setRequestMethod("GET");

                    // Read the response from the server
                    BufferedReader in = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    // Assign the response to result
                    result = response.toString();
                } catch (Exception e) {
                    e.printStackTrace();
                    result = "Error sending command";
                }

                // Handle serv er response on the UI thread
                final String finalResult = result;
                runOnUiThread(() -> {
                    // Update UI or display a toast here
                    Log.d("Server response: ", finalResult);
                });

                // Call the callback with the result
                if (callback != null) {
                    callback.onResult(finalResult);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            Log.d("Error in getcommand",e.toString());
            String result = "Error sending command";
        }
    }
}
