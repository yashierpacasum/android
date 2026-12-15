package com.example.simpleattendance;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements AttendanceAdapter.Listener {

    private static final String[] STATUSES = {"Present", "Late", "Absent"};

    private final List<Attendance> list = new ArrayList<>();
    private AttendanceAdapter adapter;
    private CollectionReference col;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        col = FirebaseFirestore.getInstance().collection("attendance");

        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttendanceAdapter(list, this);
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> showDialog(null));

        // READ (realtime)
        col.orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (snap == null) return;
                    list.clear();
                    list.addAll(snap.toObjects(Attendance.class));
                    adapter.notifyDataSetChanged();
                });
    }

    // ADD (item == null) or EDIT/UPDATE (item != null)
    private void showDialog(Attendance item) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_attendance, null);
        EditText etName = view.findViewById(R.id.etName);
        Spinner spStatus = view.findViewById(R.id.spStatus);
        spStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, STATUSES));

        if (item != null) {
            etName.setText(item.getName());
            for (int i = 0; i < STATUSES.length; i++) {
                if (STATUSES[i].equals(item.getStatus())) spStatus.setSelection(i);
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(item == null ? "Add attendee" : "Edit attendee")
                .setView(view)
                .setPositiveButton(item == null ? "Add" : "Update", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    Object selectedItem = spStatus.getSelectedItem();
                    String status = selectedItem != null ? selectedItem.toString() : STATUSES[0];
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (item == null) {
                        Map<String, Object> data = new HashMap<>();
                        data.put("name", name);
                        data.put("status", status);
                        data.put("createdAt", FieldValue.serverTimestamp());
                        col.add(data)
                                .addOnFailureListener(ex -> toast(ex.getMessage()));
                    } else {
                        if (item.getId() == null || item.getId().isEmpty()) {
                            toast("Invalid document ID");
                            return;
                        }
                        Map<String, Object> data = new HashMap<>();
                        data.put("name", name);
                        data.put("status", status);
                        col.document(item.getId())
                                .update(data)
                                .addOnFailureListener(ex -> toast(ex.getMessage()));
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onEdit(Attendance item) {
        if (item != null) {
            showDialog(item);
        }
    }

    // DELETE
    @Override
    public void onDelete(Attendance item) {
        if (item == null || item.getId() == null || item.getId().isEmpty()) {
            toast("Invalid item or document ID");
            return;
        }
        String displayName = item.getName() != null ? item.getName() : "";
        new AlertDialog.Builder(this)
                .setTitle("Delete")
                .setMessage("Delete \"" + displayName + "\"?")
                .setPositiveButton("Delete", (d, w) ->
                        col.document(item.getId()).delete()
                                .addOnFailureListener(ex -> toast(ex.getMessage())))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void toast(String msg) {
        Toast.makeText(this, "Error: " + msg, Toast.LENGTH_LONG).show();
    }
}
