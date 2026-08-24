package com.example.countrycurrency;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText editCountry;
    private EditText editCurrency;

    private Button btnAdd;
    private Button btnUpdate;
    private Button btnDelete;

    private ListView listViewCountries;

    private DatabaseHelper databaseHelper;
    private SQLiteDatabase database;

    private ArrayList<String> countryList;
    private ArrayList<Integer> countryIds;

    private ArrayAdapter<String> adapter;

    private int selectedId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // Connect XML components
        editCountry = findViewById(R.id.editCountry);
        editCurrency = findViewById(R.id.editCurrency);

        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        listViewCountries = findViewById(
                R.id.listViewCountries
        );

        // Create database
        databaseHelper = new DatabaseHelper(this);
        database = databaseHelper.getWritableDatabase();

        // Create lists
        countryList = new ArrayList<>();
        countryIds = new ArrayList<>();

        // Create adapter
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                countryList
        );

        listViewCountries.setAdapter(adapter);

        // Load existing records
        loadCountries();

        // ADD button
        btnAdd.setOnClickListener(v -> {

            String country = editCountry.getText()
                    .toString()
                    .trim();

            String currency = editCurrency.getText()
                    .toString()
                    .trim();

            if (country.isEmpty() || currency.isEmpty()) {

                Toast.makeText(
                        MainActivity.this,
                        "Please enter country and currency",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            ContentValues values = new ContentValues();

            values.put(
                    DatabaseHelper.COLUMN_COUNTRY,
                    country
            );

            values.put(
                    DatabaseHelper.COLUMN_CURRENCY,
                    currency
            );

            long result = database.insert(
                    DatabaseHelper.TABLE_NAME,
                    null,
                    values
            );

            if (result != -1) {

                Toast.makeText(
                        MainActivity.this,
                        "Country added successfully",
                        Toast.LENGTH_SHORT
                ).show();

                clearFields();
                loadCountries();

            } else {

                Toast.makeText(
                        MainActivity.this,
                        "Failed to add country",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // UPDATE button
        btnUpdate.setOnClickListener(v -> {

            if (selectedId == -1) {

                Toast.makeText(
                        MainActivity.this,
                        "Select a country first",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            String country = editCountry.getText()
                    .toString()
                    .trim();

            String currency = editCurrency.getText()
                    .toString()
                    .trim();

            if (country.isEmpty() || currency.isEmpty()) {

                Toast.makeText(
                        MainActivity.this,
                        "Please enter country and currency",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            ContentValues values = new ContentValues();

            values.put(
                    DatabaseHelper.COLUMN_COUNTRY,
                    country
            );

            values.put(
                    DatabaseHelper.COLUMN_CURRENCY,
                    currency
            );

            int result = database.update(
                    DatabaseHelper.TABLE_NAME,
                    values,
                    DatabaseHelper.COLUMN_ID + " = ?",
                    new String[]{
                            String.valueOf(selectedId)
                    }
            );

            if (result > 0) {

                Toast.makeText(
                        MainActivity.this,
                        "Country updated successfully",
                        Toast.LENGTH_SHORT
                ).show();

                clearFields();
                loadCountries();

            } else {

                Toast.makeText(
                        MainActivity.this,
                        "Update failed",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // DELETE button
        btnDelete.setOnClickListener(v -> {

            if (selectedId == -1) {

                Toast.makeText(
                        MainActivity.this,
                        "Select a country first",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            int result = database.delete(
                    DatabaseHelper.TABLE_NAME,
                    DatabaseHelper.COLUMN_ID + " = ?",
                    new String[]{
                            String.valueOf(selectedId)
                    }
            );

            if (result > 0) {

                Toast.makeText(
                        MainActivity.this,
                        "Country deleted successfully",
                        Toast.LENGTH_SHORT
                ).show();

                clearFields();
                loadCountries();

            } else {

                Toast.makeText(
                        MainActivity.this,
                        "Delete failed",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        // Select item from ListView
        listViewCountries.setOnItemClickListener(
                (parent, view, position, id) -> {

                    selectedId = countryIds.get(position);

                    String selectedCountry =
                            countryList.get(position);

                    String[] parts =
                            selectedCountry.split(" - ", 2);

                    editCountry.setText(parts[0]);

                    if (parts.length > 1) {
                        editCurrency.setText(parts[1]);
                    }
                }
        );
    }

    // Load all records from SQLite
    private void loadCountries() {

        countryList.clear();
        countryIds.clear();

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                DatabaseHelper.COLUMN_ID + " ASC"
        );

        while (cursor.moveToNext()) {

            int id = cursor.getInt(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COLUMN_ID
                    )
            );

            String country = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COLUMN_COUNTRY
                    )
            );

            String currency = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COLUMN_CURRENCY
                    )
            );

            countryIds.add(id);

            countryList.add(
                    country + " - " + currency
            );
        }

        cursor.close();

        adapter.notifyDataSetChanged();
    }

    // Clear input fields
    private void clearFields() {

        editCountry.setText("");
        editCurrency.setText("");

        selectedId = -1;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (database != null) {
            database.close();
        }

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}