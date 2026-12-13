package com.example.mda2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CarouselAdapter extends
        RecyclerView.Adapter<CarouselAdapter.CarouselViewHolder> {

    private final List<Integer> imageList;

    public CarouselAdapter(List<Integer> imageList) {
        this.imageList = imageList;
    }

    @NonNull
    @Override
    public CarouselViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carousel, parent, false);

        return new CarouselViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CarouselViewHolder holder,
            int position) {

        // Reuse the view and swap the poster as the user scrolls.
        holder.imageView.setImageResource(imageList.get(position));
        holder.imageView.setContentDescription(itemTitle(position));
        holder.imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
    }

    private String itemTitle(int position) {
        int poster = imageList.get(position);
        if (poster == R.drawable.image1) return "Sunrise on the Reaping";
        if (poster == R.drawable.image2) return "The Ballad of Songbirds and Snakes";
        if (poster == R.drawable.image3) return "The Hunger Games";
        if (poster == R.drawable.image4) return "Catching Fire";
        return "Mockingjay – Part 1";
    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }

    static class CarouselViewHolder extends RecyclerView.ViewHolder {

        ImageView imageView;

        public CarouselViewHolder(@NonNull View itemView) {
            super(itemView);

            imageView = itemView.findViewById(R.id.imageView);
        }
    }
}
