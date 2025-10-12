package com.e.notesapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private List<Note> notesList;
    private OnNoteDeleteListener deleteListener;

    public interface OnNoteDeleteListener {
        void onNoteDelete(int position);
    }

    public NoteAdapter(List<Note> notesList, OnNoteDeleteListener listener) {
        this.notesList = notesList;
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note currentNote = notesList.get(position);
        holder.titleTextView.setText(currentNote.getTitle());
        holder.contentTextView.setText(currentNote.getText());

        SimpleDateFormat formatter = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

        if (currentNote.getTime() != null) {
            // ✅ Convert Firebase Timestamp → java.util.Date properly
            holder.timestampTextView.setText(formatter.format(currentNote.getTime().toDate()));
        } else {
            // Fallback (older docs or mismatched writes)
            holder.timestampTextView.setText("—");
        }

        holder.deleteButton.setOnClickListener(v -> {
            if (deleteListener != null) {
                int currentPosition = holder.getAdapterPosition();
                if (currentPosition != RecyclerView.NO_POSITION) {
                    deleteListener.onNoteDelete(currentPosition);
                }
            }
        });
    }


    @Override
    public int getItemCount() {
        return notesList.size();
    }

    public class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        TextView contentTextView;
        TextView timestampTextView;
        ImageButton deleteButton;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.noteTitleTextView);
            contentTextView = itemView.findViewById(R.id.noteContentTextView);
            timestampTextView = itemView.findViewById(R.id.noteTimestampTextView);
            deleteButton = itemView.findViewById(R.id.deleteNoteButton);
        }
    }
}