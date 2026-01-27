package com.example.personalbudget;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.personalbudget.entity.Transaction;
import com.example.personalbudget.repository.TransactionRepository;
import java.util.Calendar;

/**
 * Activity for adding new transactions
 * Implements FR1.1 from SRS: Add new transaction with amount, category, type, date, and note
 */
public class AddTransactionActivity extends AppCompatActivity {
    
    private EditText amountEditText;
    private EditText noteEditText;
    private RadioGroup typeRadioGroup;
    private RadioButton incomeRadioButton;
    private RadioButton expenseRadioButton;
    private Spinner categorySpinner;
    private Button dateButton;
    private Button saveButton;
    private Button cancelButton;
    
    private TransactionRepository transactionRepository;
    private long selectedDate;
    private String selectedType;
    
    // Predefined categories
    private String[] incomeCategories = {"mshahara","zawadi", "Uwekezaji", "Mengineyo"};
    private String[] expenseCategories = {"Chakula", "Usafiri", "Kujifurahisha", "Huduma za afya", "Manunuzi", "Mengineyo"};
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);
        
        initializeViews();
        setupSpinners();
        setupClickListeners();
        
        transactionRepository = new TransactionRepository(getApplication());
        
        // Set default date to today
        selectedDate = System.currentTimeMillis();
        updateDateButton();
    }
    
    private void initializeViews() {
        amountEditText = findViewById(R.id.amountEditText);
        noteEditText = findViewById(R.id.noteEditText);
        typeRadioGroup = findViewById(R.id.typeRadioGroup);
        incomeRadioButton = findViewById(R.id.incomeRadioButton);
        expenseRadioButton = findViewById(R.id.expenseRadioButton);
        categorySpinner = findViewById(R.id.categorySpinner);
        dateButton = findViewById(R.id.dateButton);
        saveButton = findViewById(R.id.saveButton);
        cancelButton = findViewById(R.id.cancelButton);
    }
    
    private void setupSpinners() {
        // Set up category spinner with expense categories by default
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, expenseCategories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
        
        // Set default type to expense
        selectedType = "Expense";
        expenseRadioButton.setChecked(true);
    }
    
    private void setupClickListeners() {
        // Type radio group listener
        typeRadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.incomeRadioButton) {
                    selectedType = "Income";
                    updateCategorySpinner(incomeCategories);
                } else if (checkedId == R.id.expenseRadioButton) {
                    selectedType = "Expense";
                    updateCategorySpinner(expenseCategories);
                }
            }
        });
        
        // Date button listener
        dateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });
        
        // Save button listener
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTransaction();
            }
        });
        
        // Cancel button listener
        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    
    private void updateCategorySpinner(String[] categories) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
    }
    
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(selectedDate);
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
            new DatePickerDialog.OnDateSetListener() {
                @Override
                public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                    Calendar selectedCalendar = Calendar.getInstance();
                    selectedCalendar.set(year, month, dayOfMonth);
                    selectedDate = selectedCalendar.getTimeInMillis();
                    updateDateButton();
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.show();
    }
    
    private void updateDateButton() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(selectedDate);
        
        String dateString = String.format("%02d/%02d/%04d",
            calendar.get(Calendar.DAY_OF_MONTH),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.YEAR));
        
        dateButton.setText(dateString);
    }
    
    private void saveTransaction() {
        // Validate input
        String amountText = amountEditText.getText().toString().trim();
        if (amountText.isEmpty()) {
            amountEditText.setError("Amount is required");
            return;
        }
        
        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                amountEditText.setError("Amount must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            amountEditText.setError("Invalid amount format");
            return;
        }
        
        String category = categorySpinner.getSelectedItem().toString();
        String note = noteEditText.getText().toString().trim();
        
        // Create transaction
        Transaction transaction = new Transaction(selectedType, category, amount, selectedDate, note);
        
        // Save to database
        transactionRepository.insertTransaction(transaction);
        
        Toast.makeText(this, "Transaction saved successfully", Toast.LENGTH_SHORT).show();
        finish();
    }
}

