package com.pawflip.memorymatch.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.utils.Helper;

import java.util.ArrayList;
import java.util.List;

public class LeaderboardAdapter extends
        RecyclerView.Adapter<
                LeaderboardAdapter.LeaderboardViewHolder> {

    private final List<LeaderboardItem> items =
            new ArrayList<>();

    public LeaderboardAdapter() {
    }

    public void submitItems(List<LeaderboardItem> newItems) {

        items.clear();

        if (newItems != null) {
            items.addAll(newItems);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LeaderboardViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_leaderboard,
                        parent,
                        false
                );

        return new LeaderboardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull LeaderboardViewHolder holder,
            int position
    ) {

        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class LeaderboardViewHolder extends
            RecyclerView.ViewHolder {

        private final View itemContainer;

        private final ImageView ivMedal;

        private final TextView tvRank;
        private final TextView tvTitle;
        private final TextView tvDetails;
        private final TextView tvAccuracy;
        private final TextView tvStars;
        private final TextView tvDate;
        private final TextView tvScore;

        public LeaderboardViewHolder(
                @NonNull View itemView
        ) {

            super(itemView);

            itemContainer = itemView.findViewById(R.id.layout_leaderboard_item);
            ivMedal = itemView.findViewById(R.id.iv_medal);
            tvRank = itemView.findViewById(R.id.tv_rank);
            tvTitle = itemView.findViewById(R.id.tv_attempt_title);
            tvDetails = itemView.findViewById(R.id.tv_attempt_details);
            tvAccuracy = itemView.findViewById(R.id.tv_attempt_accuracy);
            tvStars = itemView.findViewById(R.id.tv_attempt_stars);
            tvDate = itemView.findViewById(R.id.tv_attempt_date);
            tvScore = itemView.findViewById(R.id.tv_attempt_score);
        }

        public void bind(LeaderboardItem item) {

            Context context = itemView.getContext();

            int rank = item.getRank();

            tvRank.setText(
                    context.getString(
                            R.string.rank_number,
                            rank
                    )
            );

            tvRank.setContentDescription(
                    context.getString(
                            R.string.rank_description,
                            rank
                    )
            );

            tvTitle.setText(item.getTitle());

            tvScore.setText(
                    String.valueOf(item.getScore())
            );

            tvDetails.setText(
                    context.getString(
                            R.string.leaderboard_details,
                            item.getMoves(),
                            Helper.formatTime(item.getElapsedSeconds())
                    )
            );

            tvAccuracy.setText(
                    context.getString(R.string.leaderboard_accuracy, item.getAccuracy())
            );

            tvStars.setText(Helper.formatStars(item.getStars()));

            tvStars.setContentDescription(
                    context.getString(R.string.star_rating, item.getStars())
            );

            if (item.getPlayedAt() > 0) {
                tvDate.setVisibility(View.VISIBLE);
                tvDate.setText(Helper.formatDate(item.getPlayedAt()));
            } else {
                tvDate.setVisibility(View.GONE);
            }

            displayRank(rank);
        }

        private void displayRank(int rank) {

            itemContainer.setBackgroundResource(
                    rank == 1
                            ? R.drawable.bg_leaderboard_best
                            : R.drawable.bg_leaderboard_item
            );

            switch (rank) {
                case 1:
                    ivMedal.setVisibility(View.VISIBLE);
                    ivMedal.setImageResource(R.drawable.ic_medal_gold);
                    break;
                case 2:
                    ivMedal.setVisibility(View.VISIBLE);
                    ivMedal.setImageResource(R.drawable.ic_medal_silver);
                    break;

                case 3:
                    ivMedal.setVisibility(View.VISIBLE);
                    ivMedal.setImageResource(R.drawable.ic_medal_bronze);
                    break;

                default:
                    ivMedal.setVisibility(View.GONE);
                    break;
            }
        }
    }
}