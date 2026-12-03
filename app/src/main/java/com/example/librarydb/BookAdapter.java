package com.example.librarydb;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class BookAdapter extends ArrayAdapter<Book> {

    public interface BookActionListener {
        void onEdit(Book book);
        void onDelete(Book book);
    }

    private final BookActionListener listener;

    public BookAdapter(Context context, List<Book> books, BookActionListener listener) {
        super(context, 0, books);
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_book, parent, false);
        }
        final Book book = getItem(position);

        ((TextView) convertView.findViewById(R.id.tvTitle)).setText(book.getTitle());
        ((TextView) convertView.findViewById(R.id.tvAuthorYear))
                .setText(book.getAuthor() + " • " + book.getYearPublished());
        ((TextView) convertView.findViewById(R.id.tvAvailable))
                .setText(book.isAvailable() ? "Available" : "Not available");

        Button edit = convertView.findViewById(R.id.btnEdit);
        Button delete = convertView.findViewById(R.id.btnDelete);
        edit.setOnClickListener(v -> listener.onEdit(book));
        delete.setOnClickListener(v -> listener.onDelete(book));
        return convertView;
    }
}