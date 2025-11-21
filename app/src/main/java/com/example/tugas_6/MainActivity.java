package com.example.tugas_6;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etPhoneNumber;
    private Spinner spinnerCategory;
    private Button btnSave;
    private RecyclerView rvHistory;

    private List<Contact> contactList;
    private ContactAdapter contactAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupSpinner();
        setupRecyclerView();
        setupClickListeners();
    }

    private void initViews() {
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSave);
        rvHistory = findViewById(R.id.rvHistory);

        contactList = new ArrayList<>();
    }

    private void setupSpinner() {
        String[] categories = {"Kantor", "Rumah", "Sekolah", "Pribadi", "Keluarga", "Teman", "Darurat"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupRecyclerView() {
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        contactAdapter = new ContactAdapter(contactList);
        rvHistory.setAdapter(contactAdapter);
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> validateAndSave());
    }

    private void validateAndSave() {
        String phoneNumber = etPhoneNumber.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        // Validasi input
        if (TextUtils.isEmpty(phoneNumber)) {
            etPhoneNumber.setError("Nomor telepon tidak boleh kosong");
            return;
        }

        // Tampilkan dialog konfirmasi
        showConfirmationDialog(phoneNumber, category);
    }

    private void showConfirmationDialog(String phoneNumber, String category) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Konfirmasi");
        builder.setMessage("No: " + phoneNumber + "\nKategori: " + category + "\n\nApakah data sudah benar?");

        builder.setPositiveButton("OK", (dialog, which) -> {
            // Simpan data
            saveContact(phoneNumber, category);
            Toast.makeText(MainActivity.this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> {
            // Batal menyimpan
            Toast.makeText(MainActivity.this, "Dibatalkan", Toast.LENGTH_SHORT).show();
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void saveContact(String phoneNumber, String category) {
        String timestamp = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date());

        Contact contact = new Contact(phoneNumber, category, timestamp);
        contactList.add(0, contact); // Tambah di awal list
        contactAdapter.notifyItemInserted(0);

        // Reset form
        etPhoneNumber.setText("");
        spinnerCategory.setSelection(0);
    }

    // Model class untuk kontak
    private static class Contact {
        private String phoneNumber;
        private String category;
        private String timestamp;

        public Contact(String phoneNumber, String category, String timestamp) {
            this.phoneNumber = phoneNumber;
            this.category = category;
            this.timestamp = timestamp;
        }

        public String getPhoneNumber() { return phoneNumber; }
        public String getCategory() { return category; }
        public String getTimestamp() { return timestamp; }
    }

    // Adapter untuk RecyclerView
    private static class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {
        private List<Contact> contactList;

        public ContactAdapter(List<Contact> contactList) {
            this.contactList = contactList;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_history, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Contact contact = contactList.get(position);
            holder.tvPhoneNumber.setText(contact.getPhoneNumber());
            holder.tvCategory.setText(contact.getCategory());
            holder.tvTimestamp.setText(contact.getTimestamp());
        }

        @Override
        public int getItemCount() {
            return contactList.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            public TextView tvPhoneNumber;
            public TextView tvCategory;
            public TextView tvTimestamp;

            public ViewHolder(View view) {
                super(view);
                tvPhoneNumber = view.findViewById(R.id.tvPhoneNumber);
                tvCategory = view.findViewById(R.id.tvCategory);
                tvTimestamp = view.findViewById(R.id.tvTimestamp);
            }
        }
    }
}