# Student Notes — FragmentManager Best Practices (Java)

> Two activities (`MainActivity` and `SecondActivity`) that reuse the same
> `ReusableFragment` and demonstrate the best ways to use the `FragmentManager`.

---

## 1. What this app shows

- **Fragment reuse** — one `ReusableFragment` class is dropped into **two**
  different activities without duplicating layout or logic.
- **The `savedInstanceState == null` guard** — the single most important habit
  to stop fragments from being duplicated after a screen rotation.
- **Back stack (`addToBackStack()`)** — lets the system **Back** button reverse
  a fragment transaction.
- **Static factory (`newInstance`) + argument Bundles** — the correct way to
  pass data into a fragment so it survives configuration changes.

---

## 2. Shared fragment (reused by both activities)

`ReusableFragment.java` — one fragment, two hosts.

```java
package com.example.fragmentexample;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/*
 * ReusableFragment — a single Fragment class that can be dropped into ANY
 * activity's layout. Fragments are self-contained UI building blocks, so
 * re-using one avoids duplicating layout + logic (DRY).
 *
 * BEST PRACTICE: pass data via a Bundle of "arguments" (newInstance method)
 * instead of a plain constructor. Android keeps the Bundle when it destroys
 * and recreates the fragment on rotation, so the data survives.
 */
public class ReusableFragment extends Fragment {

    private static final String ARG_MESSAGE = "arg_message";
    private static final String DEFAULT_MESSAGE = "Shared Fragment UI";

    // Static factory — the recommended way to build a fragment.
    public static ReusableFragment newInstance(@Nullable String message) {
        ReusableFragment fragment = new ReusableFragment();
        Bundle args = new Bundle();
        args.putString(ARG_MESSAGE,
                (message == null || message.trim().isEmpty()) ? DEFAULT_MESSAGE : message);
        fragment.setArguments(args); // Bundle travels with the fragment
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.resuable_fragment, container, false);

        String message = DEFAULT_MESSAGE;
        if (getArguments() != null) {
            message = getArguments().getString(ARG_MESSAGE, DEFAULT_MESSAGE);
        }

        TextView textView = root.findViewById(R.id.tv_message);
        textView.setText(message);
        return root;
    }
}
```

---

## 3. MainActivity — using the FragmentManager

`MainActivity.java` — demonstrates the core `FragmentManager` operations.

```java
package com.example.fragmentexample;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

/*
 * MainActivity — demonstrates BEST PRACTICES of the FragmentManager (Java).
 *
 * What is a FragmentManager?
 *   Every Activity hosting Fragments has a FragmentManager
 *   (getSupportFragmentManager()). It is the "traffic controller" that adds,
 *   removes and replaces fragments, and it keeps a BACK STACK of transactions
 *   you ask it to remember.
 *
 * BEST PRACTICES shown:
 *   1. REUSE one fragment class in multiple places (ReusableFragment).
 *   2. Guard adds with "savedInstanceState == null" so rotation does not stack
 *      duplicate fragments.
 *   3. Use .addToBackStack() so the system Back button reverses each
 *      transaction step-by-step.
 *   4. Build fragments via static factory methods + argument Bundles.
 */
public class MainActivity extends AppCompatActivity {

    private static final int DYNAMIC_CONTAINER = R.id.fragment_container_dynamic;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // BEST PRACTICE #2: "savedInstanceState == null"
        // First launch => savedInstanceState is null. On rotation Android
        // RECREATES the activity, and the FragmentManager automatically
        // restores previously added fragments. Guarding first-time setup with
        // this null-check prevents duplicate fragments after rotation.
        if (savedInstanceState == null) {

            // BEST PRACTICE #1 & #4: REUSE a fragment via its factory method.
            getSupportFragmentManager()
                    .beginTransaction()
                    .add(R.id.fragment_container_1, ReusableFragment.newInstance(null))
                    .commit();
        }

        // Best-practice example of the back stack on a dynamic container.
        // We add a default FirstFragment so the user has something to swap away.
        getSupportFragmentManager()
                .beginTransaction()
                .replace(DYNAMIC_CONTAINER, FirstFragment.newInstance("First Fragment", Color.BLUE))
                .commit();

        // Wire up the buttons that drive the transactions.
        Button btnReplace = findViewById(R.id.btn_replace);
        Button btnAddToStack = findViewById(R.id.btn_add_to_stack);
        Button btnPop = findViewById(R.id.btn_pop_back);
        Button btnOpenSecond = findViewById(R.id.btn_open_second);

        // (A) REPLACE without back stack.
        btnReplace.setOnClickListener(v -> replaceNoBackStack());

        // (B) REPLACE + add to the BACK STACK (so Back undoes it).
        btnAddToStack.setOnClickListener(v -> replaceWithBackStack());

        // (C) POP the back stack manually (same effect as the Back button).
        btnPop.setOnClickListener(v -> getSupportFragmentManager().popBackStack());

        // (D) Reuse the same fragment in a second Activity.
        btnOpenSecond.setOnClickListener(v ->
                startActivity(new Intent(this, SecondActivity.class)));
    }

    /*
     * Replaces the current fragment WITHOUT adding to the back stack.
     * Pressing Back will EXIT the activity directly; the old fragment is gone.
     * Use this when you never want to return to the previous screen.
     */
    private void replaceNoBackStack() {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(DYNAMIC_CONTAINER,
                        FirstFragment.newInstance("Replaced (no back stack)", Color.MAGENTA))
                .commit();
    }

    /*
     * Replaces the current fragment AND adds the transaction to the back stack.
     * The system now remembers what was on screen BEFORE this transaction, so
     * pressing Back (or popBackStack()) reverts to it.
     *
     * The optional string "second" is a TAG that lets you later jump back to
     * this specific point via popBackStack("second", 0). Call addToBackStack()
     * BEFORE commit().
     */
    private void replaceWithBackStack() {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(DYNAMIC_CONTAINER,
                        SecondFragment.newInstance("Second Fragment (back stack)", Color.GREEN))
                .addToBackStack("second")
                .commit();
    }

    /*
     * NOTE on the fragment life-cycle during a back-stack pop:
     * When you "Back" into a previous transaction, the system does NOT call
     * onDestroy(); it calls onDestroyView() and later re-creates the view.
     * That is why we always inflate the view in onCreateView() instead of
     * holding onto view references across transitions.
     */
}
```

---

## 4. SecondActivity — reusing the same fragment

`SecondActivity.java` — the exact same `ReusableFragment` shown again, in a fresh
activity with its own independent `FragmentManager`.

```java
package com.example.fragmentexample;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

/*
 * SecondActivity — deliberately reuses the EXACT SAME ReusableFragment class
 * that MainActivity already showed. This proves a fragment is a portable,
 * standalone UI unit: one implementation, many hosts.
 *
 * Because each Activity owns its own FragmentManager, the fragment is added
 * independently here with no interference from MainActivity.
 */
public class SecondActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        // Same best practice: guard first-time setup behind savedInstanceState == null.
        if (savedInstanceState == null) {

            // Reuse the shared fragment, passing different text via the factory,
            // proving the same class can display different content.
            getSupportFragmentManager()
                    .beginTransaction()
                    .add(R.id.fragment_container_2,
                            ReusableFragment.newInstance("Reused in SecondActivity!"))
                    .commit();
        }
    }
}
```

---

## 5. Key takeaways for your exam / notes

1. **Always guard `.. if (savedInstanceState == null) { add fragment }`** — rotation
   would otherwise stack up duplicate fragments.
2. **Use a static factory `newInstance(...)` + `setArguments(Bundle)`** to pass
   data — not constructors.
3. **`addToBackStack()`** enables the Back button to undo a transaction.
   - `addToBackStack(null)` → Back undoes one step.
   - `addToBackStack("tag")` → you can later `popBackStack("tag", 0)` to jump
     back to that exact checkpoint.
   - Omit `addToBackStack()` entirely → Back exits the activity (transaction
     not remembered).
4. **Reuse fragments** to keep code DRY — one fragment, many hosts.