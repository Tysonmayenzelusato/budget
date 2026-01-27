package com.example.personalbudget;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.SearchView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.personalbudget.adapter.TransactionAdapter;
import com.example.personalbudget.entity.Transaction;
import com.example.personalbudget.viewmodel.TransactionListViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

/**
 * Activity for displaying list of transactions
 * Implements FR1.3 from SRS: Display all transactions in a list view
 * Implements FR5.1 and FR5.2: Search and filter functionality
 */
public class  TransactionListActivity extends AppCompatActivity {
    
    private RecyclerView transactionRecyclerView;
    private TransactionAdapter transactionAdapter;
    private SearchView searchView;
    private FloatingActionButton addTransactionFab;
    
    private TransactionListViewModel transactionListViewModel;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_list);
        
        initializeViews();
        setupRecyclerView();
        setupViewModel();
        setupClickListeners();
        observeData();
    }
    
    private void initializeViews() {
        transactionRecyclerView = findViewById(R.id.transactionRecyclerView);
        searchView = findViewById(R.id.searchView);
        addTransactionFab = findViewById(R.id.addTransactionFab);
    }
    
    private void setupRecyclerView() {
        transactionAdapter = new TransactionAdapter(new TransactionAdapter.OnTransactionClickListener() {
            @Override
            public void onTransactionClick(Transaction transaction) {
                // Open transaction details or edit dialog
                openTransactionDetails(transaction);
            }
            
            @Override
            public void onTransactionLongClick(Transaction transaction) {
                // Show context menu for edit/delete
                showTransactionContextMenu(transaction);
            }
        });
        
        transactionRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        transactionRecyclerView.setAdapter(transactionAdapter);
    }
    
    private void setupViewModel() {
        transactionListViewModel = new ViewModelProvider(this).get(TransactionListViewModel.class);
    }
    
    private void setupClickListeners() {
        addTransactionFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TransactionListActivity.this, AddTransactionActivity.class);
                startActivity(intent);
            }
        });
        
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                transactionListViewModel.searchTransactions(query);
                return false;
            }
            
            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    transactionListViewModel.loadAllTransactions();
                } else {
                    transactionListViewModel.searchTransactions(newText);
                }
                return false;
            }
        });
    }
    
    private void observeData() {
        transactionListViewModel.getTransactions().observe(this, new Observer<List<Transaction>>() {
            @Override
            public void onChanged(List<Transaction> transactions) {
                transactionAdapter.setTransactions(transactions);
            }
        });
    }
    
    private void openTransactionDetails(Transaction transaction) {
        // TODO: Implement transaction details dialog
        // For now, just show a toast
        android.widget.Toast.makeText(this, "Transaction: " + transaction.getNote(), 
            android.widget.Toast.LENGTH_SHORT).show();
    }
    
    private void showTransactionContextMenu(Transaction transaction) {
        // TODO: Implement context menu for edit/delete
        // For now, just show a toast
        android.widget.Toast.makeText(this, "Long press: " + transaction.getNote(), 
            android.widget.Toast.LENGTH_SHORT).show();
    }
}

