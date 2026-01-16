package com.example.todoapp;
import android.util.Log;
import com.cavisson.app.NvApplication;
//import com.cavisson.rum.NvCap;

public class MyApp extends NvApplication {
    
    @Override
    public void onCreate() {
        super.onCreate();
        Log.d("NV", "Application started");


        //NvCap.start(this);
    }
    
}
