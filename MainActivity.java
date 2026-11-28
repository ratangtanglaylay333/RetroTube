package com.retro.youtube;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.browser.customtabs.CustomTabsIntent;

/** Classic-styled launcher for current YouTube pages. */
public final class MainActivity extends Activity {
    private static final int INK = Color.rgb(39, 41, 43);
    private static final int RED = Color.rgb(181, 18, 27);
    private static final int MUTED = Color.rgb(85, 87, 89);
    private EditText searchInput;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(48, 50, 52));
        getWindow().setNavigationBarColor(Color.rgb(31, 32, 33));
        setContentView(createScreen());
    }

    private View createScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(metalBackground());
        root.addView(createTopBar(), new LinearLayout.LayoutParams(-1, dp(66)));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setPadding(dp(12), dp(12), dp(12), dp(18));
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(2), dp(2), dp(2), dp(8));
        content.addView(createWelcomePanel());
        content.addView(space(12));
        content.addView(createSearchPanel());
        content.addView(space(12));
        content.addView(createShortcutsPanel());
        content.addView(space(12));
        content.addView(createAccountPanel());
        content.addView(space(12));
        content.addView(createFooter());
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        return root;
    }

    private View createTopBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(14), dp(8), dp(14), dp(8));
        bar.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.rgb(75,77,79), Color.rgb(35,37,39)}));
        bar.setElevation(dp(4));
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.youtube_retro_logo);
        logo.setAdjustViewBounds(true);
        logo.setScaleType(ImageView.ScaleType.FIT_START);
        bar.addView(logo, new LinearLayout.LayoutParams(dp(92), dp(36)));
        View spacer = new View(this);
        bar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
        TextView version = text("CLASSIC EDITION  •  1.0", 10, Color.rgb(228,229,230), true);
        version.setLetterSpacing(.06f);
        version.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        bar.addView(version);
        return bar;
    }

    private View createWelcomePanel() {
        LinearLayout panel = createPanel();
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView eyebrow = text("THE VIDEO EXPERIENCE", 10, MUTED, true);
        eyebrow.setLetterSpacing(.16f); eyebrow.setGravity(Gravity.CENTER);
        panel.addView(eyebrow, matchWrap());
        TextView title = text("Welcome back", 25, INK, true);
        title.setGravity(Gravity.CENTER); title.setPadding(0, dp(4), 0, dp(2));
        panel.addView(title, matchWrap());
        TextView intro = text("A familiar classic look, connected to today's YouTube.", 13, MUTED, false);
        intro.setGravity(Gravity.CENTER); intro.setPadding(dp(8), 0, dp(8), dp(12));
        panel.addView(intro, matchWrap());
        Button watch = retroButton("WATCH YOUTUBE", true);
        watch.setOnClickListener(v -> openYouTube("https://www.youtube.com/"));
        panel.addView(watch, new LinearLayout.LayoutParams(-1, dp(50)));
        return panel;
    }

    private View createSearchPanel() {
        LinearLayout panel = createPanel();
        addSectionHeading(panel, "SEARCH VIDEOS", "Find videos and channels on YouTube");
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
        searchInput = new EditText(this);
        searchInput.setSingleLine(true); searchInput.setTextSize(14);
        searchInput.setTextColor(INK); searchInput.setHintTextColor(Color.rgb(125,127,129));
        searchInput.setHint("Search videos, music, channels...");
        searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchInput.setInputType(EditorInfo.TYPE_CLASS_TEXT | EditorInfo.TYPE_TEXT_FLAG_CAP_SENTENCES);
        searchInput.setPadding(dp(12), 0, dp(10), 0);
        searchInput.setBackground(insetFieldBackground());
        row.addView(searchInput, new LinearLayout.LayoutParams(0, dp(50), 1f));
        Button go = retroButton("GO", true);
        LinearLayout.LayoutParams goParams = new LinearLayout.LayoutParams(dp(72), dp(50));
        goParams.setMargins(dp(8), 0, 0, 0); row.addView(go, goParams);
        go.setOnClickListener(v -> performSearch());
        searchInput.setOnEditorActionListener((view, action, event) -> {
            boolean enter = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (action == EditorInfo.IME_ACTION_SEARCH || action == EditorInfo.IME_ACTION_GO || enter) {
                performSearch(); return true;
            }
            return false;
        });
        panel.addView(row, matchWrap());
        return panel;
    }

    private View createShortcutsPanel() {
        LinearLayout panel = createPanel();
        addSectionHeading(panel, "QUICK ACCESS", "Your favourite YouTube destinations");
        addShortcutRow(panel, "SUBSCRIPTIONS", "EXPLORE",
                "https://www.youtube.com/feed/subscriptions", "https://www.youtube.com/feed/explore");
        addShortcutRow(panel, "SHORTS", "MUSIC",
                "https://www.youtube.com/shorts", "https://music.youtube.com/");
        addShortcutRow(panel, "YOUR LIBRARY", "HISTORY",
                "https://www.youtube.com/feed/you", "https://www.youtube.com/feed/history");
        return panel;
    }

    private View createAccountPanel() {
        LinearLayout panel = createPanel();
        addSectionHeading(panel, "YOUR ACCOUNT", "Sign in to use your YouTube account");
        TextView note = text("Sign-in opens in your browser. Your Google password and account session stay with Google and the browser — RetroTube never asks for or stores them.", 12, MUTED, false);
        note.setLineSpacing(dp(2), 1f); note.setPadding(0, 0, 0, dp(10));
        panel.addView(note, matchWrap());
        Button signIn = retroButton("SIGN IN WITH GOOGLE", true);
        signIn.setOnClickListener(v -> openYouTube("https://www.youtube.com/signin?next=%2F"));
        panel.addView(signIn, new LinearLayout.LayoutParams(-1, dp(48)));
        return panel;
    }

    private View createFooter() {
        TextView footer = text("RETROTUBE IS UNOFFICIAL. YOUTUBE CONTENT, PLAYBACK AND SIGN-IN ARE PROVIDED BY YOUTUBE IN YOUR BROWSER.", 9, Color.rgb(83,85,87), true);
        footer.setGravity(Gravity.CENTER); footer.setLetterSpacing(.04f);
        footer.setPadding(dp(14), dp(8), dp(14), dp(8));
        return footer;
    }

    private void addSectionHeading(LinearLayout panel, String heading, String subtitle) {
        TextView title = text(heading, 13, INK, true); title.setLetterSpacing(.10f);
        panel.addView(title, matchWrap());
        TextView sub = text(subtitle, 11, MUTED, false); sub.setPadding(0, dp(2), 0, dp(10));
        panel.addView(sub, matchWrap());
    }

    private void addShortcutRow(LinearLayout parent, String left, String right, String leftUrl, String rightUrl) {
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        Button a = retroButton(left, false); a.setOnClickListener(v -> openYouTube(leftUrl));
        Button b = retroButton(right, false); b.setOnClickListener(v -> openYouTube(rightUrl));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(46), 1f);
        lp.setMargins(0, 0, dp(6), dp(7)); row.addView(a, lp);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, dp(46), 1f);
        rp.setMargins(dp(6), 0, 0, dp(7)); row.addView(b, rp);
        parent.addView(row, matchWrap());
    }

    private void performSearch() {
        String query = searchInput == null ? "" : searchInput.getText().toString().trim();
        if (query.isEmpty()) { searchInput.setError("Enter something to search for"); searchInput.requestFocus(); return; }
        ((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
        openYouTube("https://www.youtube.com/results?search_query=" + Uri.encode(query));
    }

    private void openYouTube(String url) {
        Uri uri = Uri.parse(url);
        try {
            CustomTabsIntent tab = new CustomTabsIntent.Builder()
                    .setShowTitle(true)
                    .setToolbarColor(Color.rgb(42,44,46))
                    .setShareState(CustomTabsIntent.SHARE_STATE_ON)
                    .build();
            tab.launchUrl(this, uri);
        } catch (RuntimeException customTabError) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
            catch (RuntimeException noBrowserError) {
                Toast.makeText(this, "No browser is available to open YouTube.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private LinearLayout createPanel() {
        LinearLayout p = new LinearLayout(this); p.setOrientation(LinearLayout.VERTICAL);
        p.setPadding(dp(14), dp(14), dp(14), dp(12)); p.setBackground(panelBackground()); p.setElevation(dp(2));
        return p;
    }

    private Button retroButton(String label, boolean prominent) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(true); b.setTextSize(12);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD); b.setTextColor(prominent ? Color.WHITE : INK);
        b.setLetterSpacing(.035f); b.setGravity(Gravity.CENTER); b.setPadding(dp(8), 0, dp(8), 0);
        b.setMinHeight(dp(44)); b.setBackground(buttonStates(prominent)); b.setElevation(dp(2));
        b.setStateListAnimator(null); return b;
    }

    private StateListDrawable buttonStates(boolean prominent) {
        StateListDrawable s = new StateListDrawable();
        int[] normal = prominent ? new int[]{Color.rgb(224,55,61), RED, Color.rgb(119,8,14)}
                : new int[]{Color.WHITE, Color.rgb(220,221,222), Color.rgb(170,172,174)};
        int[] pressed = prominent ? new int[]{Color.rgb(145,12,19), Color.rgb(166,14,22), Color.rgb(94,5,10)}
                : new int[]{Color.rgb(171,173,175), Color.rgb(190,192,194), Color.rgb(215,216,217)};
        s.addState(new int[]{android.R.attr.state_pressed}, roundedGradient(pressed, Color.rgb(70,71,72), 5));
        s.addState(new int[]{}, roundedGradient(normal, prominent ? Color.rgb(91,8,13) : Color.rgb(117,119,121), 5));
        return s;
    }

    private GradientDrawable roundedGradient(int[] colors, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
        d.setCornerRadius(dp(radius)); d.setStroke(dp(1), stroke); return d;
    }
    private GradientDrawable panelBackground() {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.rgb(250,250,250), Color.rgb(222,224,225), Color.rgb(201,203,205)});
        d.setCornerRadius(dp(7)); d.setStroke(dp(1), Color.rgb(112,114,116)); return d;
    }
    private GradientDrawable insetFieldBackground() {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.rgb(228,230,231), Color.WHITE, Color.rgb(248,248,248)});
        d.setCornerRadius(dp(4)); d.setStroke(dp(1), Color.rgb(119,121,123)); return d;
    }
    private GradientDrawable metalBackground() {
        return new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(216,218,220), Color.rgb(181,184,187), Color.rgb(207,209,211)});
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL); return t;
    }
    private View space(int h) { View v = new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(h))); return v; }
    private LinearLayout.LayoutParams matchWrap() { return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT); }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
