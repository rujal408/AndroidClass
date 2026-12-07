package com.example.fragmentexample;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * Fills the GridView with animals.
 *
 * A GridView cannot draw anything by itself. It asks its adapter four questions,
 * and this class answers them:
 *
 *   1. getCount()  -> how many cells are there?
 *   2. getItem()   -> which animal name goes in cell N?
 *   3. getItemId() -> what is the id of cell N?
 *   4. getView()   -> what should cell N look like?
 *
 * The data is two parallel arrays: names[i] pairs with imageResIds[i].
 */
public class AnimalGridAdapter extends BaseAdapter {

    private final Context context;
    private final String[] names;
    private final int[] imageResIds;

    public AnimalGridAdapter(Context context, String[] names, int[] imageResIds) {
        this.context = context;
        this.names = names;
        this.imageResIds = imageResIds;
    }

    @Override
    public int getCount() {
        return names.length;
    }

    @Override
    public String getItem(int position) {
        return names[position];
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // 1. Build one cell from grid_item_animal.xml
        View view = LayoutInflater.from(context).inflate(R.layout.grid_item_animal, parent, false);

        // 2. Find the picture and the text inside that cell
        ImageView image = view.findViewById(R.id.img_animal);
        TextView name = view.findViewById(R.id.txt_animal_name);

        // 3. Put this animal's data into them
        image.setImageResource(imageResIds[position]);
        name.setText(names[position]);

        return view;
    }
}
