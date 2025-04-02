package com.example.chaiss;

// ADDED FOR MOVE FEED
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MoveFeedAdapter extends RecyclerView.Adapter<MoveFeedAdapter.MoveViewHolder> {

    private List<MoveItem> moveList;

    public MoveFeedAdapter(List<MoveItem> moveList) {
        this.moveList = moveList;
    }

    @Override
    public MoveViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_move, parent, false);
        return new MoveViewHolder(view);
    }

    @Override
    public void onBindViewHolder(MoveViewHolder holder, int position) {
        MoveItem moveItem = moveList.get(position);
        holder.moveNumberText.setText(moveItem.getMoveNumber() + ".");
        holder.playerText.setText(moveItem.getPlayer() + ":");
        holder.notationText.setText(moveItem.getNotation());
    }

    @Override
    public int getItemCount() {
        return moveList.size();
    }

    public void addMove(MoveItem moveItem) {
        moveList.add(moveItem);
        notifyItemInserted(moveList.size() - 1);
    }

    public void clearMoves() {
        moveList.clear();
        notifyDataSetChanged();
    }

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
