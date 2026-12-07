package com.example.fragmentexample;

import android.os.Bundle;
import android.widget.GridView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Single screen of the app: a GridView of animals.
 *
 * The pieces involved are:
 *   two parallel arrays -> the data (a name + a drawable id at the same index)
 *   AnimalGridAdapter   -> turns that data into row views (extends BaseAdapter)
 *   grid_item_animal    -> the layout of one cell
 *   activity_main       -> holds the GridView
 */
public class MainActivity extends AppCompatActivity {

    /** Animal names, kept in the same order as {@link #ANIMAL_IMAGES}. */
    private static final String[] ANIMAL_NAMES = {
            "Dog", "Cat", "Cow", "Horse", "Sheep", "Pig", "Rabbit", "Fox", "Duck"
    };

    /** Animal pictures, kept in the same order as {@link #ANIMAL_NAMES}. */
    private static final int[] ANIMAL_IMAGES = {
            R.drawable.animal_dog, R.drawable.animal_cat, R.drawable.animal_cow,
            R.drawable.animal_horse, R.drawable.animal_sheep, R.drawable.animal_pig,
            R.drawable.animal_rabbit, R.drawable.animal_fox, R.drawable.animal_duck
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        GridView gridView = findViewById(R.id.grid_animals);

        AnimalGridAdapter adapter = new AnimalGridAdapter(this, ANIMAL_NAMES, ANIMAL_IMAGES);
        gridView.setAdapter(adapter);

        // getItem(position) returns the name at that position, so we can hand it
        // straight to the Toast without looking anything up ourselves.
        gridView.setOnItemClickListener((parent, view, position, id) ->
                Toast.makeText(
                        MainActivity.this,
                        getString(R.string.animal_selected, adapter.getItem(position)),
                        Toast.LENGTH_SHORT
                ).show());
    }
}
