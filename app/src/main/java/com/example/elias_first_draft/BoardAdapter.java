package com.example.elias_first_draft;

import android.view.LayoutInflater;

import androidx.recyclerview.widget.RecyclerView;

import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class BoardAdapter extends RecyclerView.Adapter<BoardAdapter.ViewHolder> {
    private int boardSize;
    private List<Group> groups = new ArrayList<>();

    public BoardAdapter(int boardSize) {
        this.boardSize = boardSize;
    }

    public void updateGroups(List<Group> updatedGroups) {
        this.groups = updatedGroups;
        notifyDataSetChanged(); //
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView cellNumber;
        View group0;
        View group1;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cellNumber = itemView.findViewById(R.id.cellNumber);
            group0 = itemView.findViewById(R.id.group0);
            group1 = itemView.findViewById(R.id.group1);
        }
    }

// Creates a new a board cell
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType)
    {
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.board_cell, viewGroup, false);
        return new ViewHolder(view);
    }

// Binds data to a board cell.
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        int boardIndex = position + 1;
        int visualIndex = (position % 8) + 1;
        holder.cellNumber.setText(String.valueOf(visualIndex));

        holder.group0.setVisibility(View.INVISIBLE);
        holder.group1.setVisibility(View.INVISIBLE);

        if (groups != null && !groups.isEmpty()) {

            if (groups.size() > 0) {
                Group g0 = groups.get(0);
                if (g0.getIndex() == boardIndex) {
                    holder.group0.setVisibility(View.VISIBLE);
                }
            }

            // בדיקה עבור קבוצה 1 (חייל צהוב)
            if (groups.size() > 1) {
                Group g1 = groups.get(1);
                if (g1.getIndex() == boardIndex) {
                    holder.group1.setVisibility(View.VISIBLE);
                }
            }
        }


    }

    //Returns the number of cells in the board
    @Override
    public int getItemCount() {
        return boardSize;
    }
}
