package com.pawflip.memorymatch.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.models.MemoryCard;
import com.pawflip.memorymatch.utils.CardAssets;
import com.pawflip.memorymatch.utils.Constants;

import java.util.List;

public class MemoryCardAdapter extends RecyclerView.Adapter<MemoryCardAdapter.CardViewHolder> {

    public interface OnCardClickListener {
        void onCardClick(int position);
    }

    private final List<MemoryCard> cards;
    private final OnCardClickListener listener;

    private boolean interactionEnabled = true;

    public MemoryCardAdapter(List<MemoryCard> cards, OnCardClickListener listener) {
        this.cards = cards;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.item_memory_card, parent, false);

        return new CardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CardViewHolder holder,
                                 int position) {
        holder.bind(cards.get(position), position);
    }

    @Override
    public int getItemCount() {
        return cards.size();
    }

    public void setInteractionEnabled(boolean enabled) {
        interactionEnabled = enabled;
    }

    public void refreshCards() {
        notifyDataSetChanged();
    }

    public void refreshCard(int position) {

        if (position >= 0 && position < cards.size()) {
            notifyItemChanged(position);
        }
    }

    public class CardViewHolder extends RecyclerView.ViewHolder {

        private final View cardContainer;
        private final ImageView ivCardFace;

        private int boundCardId = -1;
        private boolean previousFlipped;

        public CardViewHolder(@NonNull View itemView) {
            super(itemView);

            cardContainer = itemView.findViewById(R.id.card_container);

            ivCardFace = itemView.findViewById(R.id.iv_card_face);

            cardContainer.setCameraDistance(
                    8000f * itemView.getResources()
                            .getDisplayMetrics().density
            );

            cardContainer.setOnClickListener(v -> {

                int position = getBindingAdapterPosition();

                if (position == RecyclerView.NO_POSITION || !interactionEnabled) {
                    return;
                }

                if (cards.get(position).canFlip()) {
                    listener.onCardClick(position);
                }
            });
        }

        private void bind(MemoryCard card, int position) {

            boolean shouldAnimate =
                    boundCardId == card.getId()
                            && previousFlipped != card.isFlipped();

            cardContainer.animate().cancel();
            cardContainer.setRotationY(0f);

            boundCardId = card.getId();
            previousFlipped = card.isFlipped();

            updateAccessibility(card, position);

            if (shouldAnimate) {
                long halfDuration = Constants.CARD_ANIMATION_DURATION / 2;

                cardContainer.animate()
                        .rotationY(90f)
                        .setDuration(halfDuration)
                        .withEndAction(() -> {

                            displayCard(card);

                            cardContainer.setRotationY(-90f);

                            cardContainer.animate()
                                    .rotationY(0f)
                                    .setDuration(halfDuration)
                                    .start();
                        })
                        .start();

            } else {
                displayCard(card);
            }
        }

        private void displayCard(MemoryCard card) {

            if (card.isMatched()) {
                cardContainer.setBackgroundResource(R.drawable.bg_memory_card_matched);
                ivCardFace.setImageResource(CardAssets.getCardFace(card.getPairId()));
            } else if (card.isFlipped()) {
                cardContainer.setBackgroundResource(R.drawable.bg_memory_card_front);
                ivCardFace.setImageResource(CardAssets.getCardFace(card.getPairId()));
            } else {
                cardContainer.setBackgroundResource(R.drawable.bg_memory_card_back);
                ivCardFace.setImageResource(CardAssets.getCardBack());
            }
        }

        private void updateAccessibility(
                MemoryCard card,
                int position
        ) {

            if (!card.isFlipped()) {

                cardContainer.setContentDescription(
                        itemView.getContext().getString(
                                R.string.hidden_card,
                                position + 1
                        )
                );

                return;
            }

            String[] animalNames = itemView.getResources()
                    .getStringArray(R.array.card_animal_names);

            int description = card.isMatched()
                    ? R.string.matched_card
                    : R.string.revealed_card;

            cardContainer.setContentDescription(
                    itemView.getContext().getString(
                            description,
                            position + 1,
                            animalNames[card.getPairId()]
                    )
            );
        }
    }

    @Override
    public void onViewRecycled(
            @NonNull CardViewHolder holder
    ) {
        holder.cardContainer.animate().cancel();
        holder.cardContainer.setRotationY(0f);
        holder.boundCardId = -1;

        super.onViewRecycled(holder);
    }
}