package com.example.librarydb;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements BookAdapter.BookActionListener {

    private DatabaseHelper db;
    private BookAdapter adapter;
    private final List<Book> books = new ArrayList<>();

    private EditText etSearch;
    private TextView tvCount, tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        etSearch = findViewById(R.id.etSearch);
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        ListView listView = findViewById(R.id.listBooks);
        Button btnAdd = findViewById(R.id.btnAdd);

        adapter = new BookAdapter(this, books, this);
        listView.setAdapter(adapter);
        listView.setEmptyView(tvEmpty);

        btnAdd.setOnClickListener(v -> showBookDialog(null));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { refreshList(); }
        });

        refreshList();
    }

    /** Reloads the list (respecting the current search text) and the total count. */
    private void refreshList() {
        String q = etSearch.getText().toString().trim();
        List<Book> result = q.isEmpty() ? db.getAllBooks() : db.searchByTitle(q);

        books.clear();
        books.addAll(result);
        adapter.notifyDataSetChanged();

        tvCount.setText("Total books: " + db.getBookCount());
        tvEmpty.setText(q.isEmpty() ? "No books yet. Tap \"Add Book\"." : "No books match your search.");
    }

    /** Shared dialog for Add (book == null) and Update (book != null). */
    private void showBookDialog(final Book book) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_book, null);
        final EditText etTitle = view.findViewById(R.id.etTitle);
        final EditText etAuthor = view.findViewById(R.id.etAuthor);
        final EditText etYear = view.findViewById(R.id.etYear);
        final CheckBox cbAvailable = view.findViewById(R.id.cbAvailable);

        if (book != null) {
            etTitle.setText(book.getTitle());
            etAuthor.setText(book.getAuthor());
            etYear.setText(String.valueOf(book.getYearPublished()));
            cbAvailable.setChecked(book.isAvailable());
        }

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(book == null ? "Add Book" : "Update Book")
                .setView(view)
                .setPositiveButton(book == null ? "Add" : "Update", null) // overridden below
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();

        // Overriding the click keeps the dialog open when validation fails.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String author = etAuthor.getText().toString().trim();
            String yearText = etYear.getText().toString().trim();

            String error = Validator.validate(title, author, yearText);
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
                return;
            }

            int year = Integer.parseInt(yearText);
            boolean available = cbAvailable.isChecked();

            if (book == null) {
                db.addBook(title, author, year, available);
                Toast.makeText(this, "Book added", Toast.LENGTH_SHORT).show();
            } else {
                db.updateBook(book.getId(), title, author, year, available);
                Toast.makeText(this, "Book updated", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
            refreshList();
        });
    }

    @Override
    public void onEdit(Book book) {
        showBookDialog(book);
    }

    @Override
    public void onDelete(final Book book) {
        new AlertDialog.Builder(this)
                .setTitle("Delete book")
                .setMessage("Are you sure you want to delete \"" + book.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, which) -> {
                    db.deleteBook(book.getId());
                    Toast.makeText(this, "Book deleted", Toast.LENGTH_SHORT).show();
                    refreshList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}