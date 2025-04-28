package com.example.chaiss;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

// Adapter class for managing and displaying chess moves in a RecyclerView.
public class MoveFeedAdapter extends RecyclerView.Adapter<MoveFeedAdapter.MoveViewHolder> {

    private List<MoveItem> moveList;

    // Constructor to initialize the adapter with a list of move items.
    public MoveFeedAdapter(List<MoveItem> moveList) {
        this.moveList = moveList;
    }

    // Creates new view holders for the RecyclerView items.
    @Override
    public MoveViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_move, parent, false);
        return new MoveViewHolder(view);
    }

    // Binds the data to each item in the RecyclerView.
    @Override
    public void onBindViewHolder(MoveViewHolder holder, int position) {
        MoveItem moveItem = moveList.get(position);
        holder.moveNumberText.setText(moveItem.getMoveNumber() + ".");
        holder.playerText.setText(moveItem.getPlayer() + ":");
        holder.notationText.setText(moveItem.getNotation());
    }

    // Returns the total number of items in the move list.
    @Override
    public int getItemCount() {
        return moveList.size();
    }

    // Adds a new move to the list and updates the RecyclerView.
    public void addMove(MoveItem moveItem) {
        moveList.add(moveItem);
        notifyItemInserted(moveList.size() - 1);
    }

    // Clears all moves from the list and refreshes the RecyclerView.
    public void clearMoves() {
        moveList.clear();
        notifyDataSetChanged();
    }

    // ViewHolder class that holds references to each move item’s views.
    static class MoveViewHolder extends RecyclerView.ViewHolder {
        TextView moveNumberText, playerText, notationText;

        public MoveViewHolder(View itemView) {
            super(itemView);
            moveNumberText = itemView.findViewById(R.id.move_number);
            playerText = itemView.findViewById(R.id.player);
            notationText = itemView.findViewById(R.id.notation);
        }
    }
}
