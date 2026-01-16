package com.example.todoapp;

import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cavisson.rum.NvAPIApm;
import com.cavisson.rum.NvCap;
import com.cavisson.rum.NvAction;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class MainActivity extends AppCompatActivity implements TodoAdapter.OnTodoClickListener {
    private EditText todoInput;
    private Button addBtn;
    private RecyclerView recyclerView;
    private TodoAdapter adapter;
    private DatabaseHelper dbHelper;
    private TextView statsText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        
        todoInput = findViewById(R.id.todo_input);
        addBtn = findViewById(R.id.add_btn);
        recyclerView = findViewById(R.id.recycler_view);
        statsText = findViewById(R.id.stats_text);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        loadTodos();

        addBtn.setOnClickListener(v -> {
            String title = todoInput.getText().toString().trim();

            // 1. Execute your app logic
            addTodo();

            // 2. Prepare JSON data for the action
            // Note: You can use org.json.JSONObject to build the string
            try {
                JSONObject actionData = new JSONObject();
                actionData.put("taskTitle", title);
                actionData.put("viewType", "Button");
                actionData.put("isInputEmpty", title.isEmpty());

                // 3. Manually add the user action
                NvCap.addUserAction(
                        this,               // The current Activity
                        v,                  // The View (addBtn) being clicked
                        "AddTodoButtonClick", // Descriptive action name
                        actionData.toString() // JSON data as a String
                );
            } catch (JSONException e) {
                e.printStackTrace();
            }
        });

        NvCap.start(this, "123232321313123213");

        // 4. Capture the Login ID to identify this user session
        StringBuffer userId = new StringBuffer("user_12345@example.com");
        NvCap.setLoginId("UserLogin", userId);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 3. Name the screen for Replay/Analytics
        NvCap.captureScreen(this, "TodoMainList");
    }
    private void pauseRecording() {
        // Pauses the recording of the current session
        NvCap.pause();
    }
    private void resumeRecording() {
        // Resumes a previously paused session recording
        NvCap.resume();
    }

    private void addTodo() {
        String title = todoInput.getText().toString().trim();

        // Create a property map to send with the events
        java.util.Map<String, Object> taskProperties = new java.util.HashMap<>();
        if (!title.isEmpty()) {
            Todo newTodo = new Todo(title);
            dbHelper.addTodo(newTodo);
            todoInput.setText("");
            loadTodos();

            // 2. Track successful task creation
            taskProperties.put("TaskTitle", title);
            taskProperties.put("Status", "Success");
            taskProperties.put("Timestamp", System.currentTimeMillis());

            NvCap.addNvEvent("TodoAdded", taskProperties);
        } else {
            // 2. Track a validation error event
            taskProperties.put("ErrorType", "EmptyInput");
            taskProperties.put("Status", "Failed");

            NvCap.addNvEvent("TodoAdditionFailed", taskProperties);
        }

        /*if (!title.isEmpty()) {
            Todo newTodo = new Todo(title);
            dbHelper.addTodo(newTodo);
            todoInput.setText("");
            loadTodos();
        }*/
    }

    private void loadTodos() {
        // 1. Start a high-level transaction
        NvAction dbTransaction = NvCap.startTransaction("LoadTodoList", "{\"source\":\"SQLite\"}");

        try {
            // Intermediate stage: Fetching data from DB
            if (dbTransaction != null) dbTransaction.reportAction("DB_Fetch");
            List<Todo> todos = dbHelper.getAllTodos();

            // Intermediate stage: Updating UI
            if (dbTransaction != null) dbTransaction.reportAction("UI_Update");
            adapter = new TodoAdapter(todos, this);
            recyclerView.setAdapter(adapter);
            updateStats(todos);

            // 2. End transaction successfully
            if (dbTransaction != null) {
                dbTransaction.endTransaction("{\"status\":\"success\", \"count\":" + todos.size() + "}");
            }
        } catch (Exception e) {
            // End transaction with error details if something fails
            if (dbTransaction != null) {
                dbTransaction.endTransaction("{\"status\":\"failed\", \"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    private void updateStats(List<Todo> todos) {
        int total = todos.size();
        long completed = 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            completed = todos.stream().filter(Todo::isCompleted).count();
        }
        statsText.setText("Active: " + (total - completed) + " | Completed: " + completed);
    }

    @Override
    public void onTodoToggle(Todo todo) {
        dbHelper.updateTodo(todo);
        loadTodos();
    }

    @Override
    public void onTodoDelete(int id) {
        // Start a granular performance action
        NvAction deleteAction = NvCap.nvapiApm.startAction("DeleteTodoTask", "{\"taskId\":" + id + "}");

        dbHelper.deleteTodo(id);
        loadTodos();

        // End the action
        if (deleteAction != null) {
            deleteAction.endAction("{\"result\":\"deleted\"}");
        }
    }
}

