package ir.fourd.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String[] NAMES = {
            "دنیای یک‌بعدی", "دنیای دوبعدی", "دنیای سه‌بعدی", "دنیای چهاربعدی"
    };
    private static final String[] DESCRIPTIONS = {
            "طول، فاصله و نقطه", "سطح، شکل و مساحت",
            "حجم، جسم و فضا", "تسراکت و بُعد پنهان"
    };
    private static final int[] ACCENTS = {
            0xff42d6e8, 0xff45d5c2, 0xff5d9cff, 0xffb77cff
    };

    private SharedPreferences preferences;
    private LinearLayout box;
    private TextView progressText;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle state) {
        preferences = getSharedPreferences("p", MODE_PRIVATE);
        applyTheme();
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        box = findViewById(R.id.box);
        buildHome();
    }

    private void applyTheme() {
        boolean dark = preferences.getBoolean("dark", true);
        setTheme(dark ? R.style.AppTheme : R.style.AppTheme_Light);
    }

    private void buildHome() {
        box.removeAllViews();
        box.setClipToPadding(false);

        addText("DIMENSIONAL EXPLORER  /  01—04", 11, 0xff8ea4d4, true, 0, 3);
        addText("فراتر از آنچه می‌بینی", 29, 0xfff4f6ff, true, 0, 5);
        addText("جهان را از یک خط ساده تا بُعد چهارم کشف کن.", 14,
                0xffaab7d2, false, 0, 20);

        buildHeroCard();
        buildProgressCard();

        addSectionTitle("مسیرهای یادگیری", "چهار بُعد، چهار جهان تازه");
        LinearLayout rowOne = cardRow();
        rowOne.addView(dimensionCard(0), weightedCardParams());
        rowOne.addView(dimensionCard(1), weightedCardParams());
        box.addView(rowOne);
        addSpace(12);

        LinearLayout rowTwo = cardRow();
        rowTwo.addView(dimensionCard(2), weightedCardParams());
        rowTwo.addView(dimensionCard(3), weightedCardParams());
        box.addView(rowTwo);

        addSectionTitle("ابزارهای کاوش", "یادگیری را ادامه بده");
        addAction("↗  ادامهٔ یادگیری", "بازگشت به آخرین بُعدی که دیدی",
                0xff283a70, () -> open(preferences.getInt("last", 0)), true);
        addAction("⌘  آزمایشگاه هندسه", "شکل‌ها و نمایش‌های هندسی را آزادانه بررسی کن",
                0xff1d4655, () -> open(4), false);
        addAction("◐  حالت روشن / تاریک",
                preferences.getBoolean("dark", true) ? "حالت فعلی: تیره" : "حالت فعلی: روشن",
                0xff29334f, () -> {
                    preferences.edit().putBoolean("dark",
                            !preferences.getBoolean("dark", true)).apply();
                    recreate();
                }, false);
        addAction("✧  کاهش حرکت", preferences.getBoolean("reduceMotion", false)
                        ? "برای حرکت کمتر: فعال" : "برای حرکت کمتر: غیرفعال",
                0xff29334f, () -> {
                    boolean next = !preferences.getBoolean("reduceMotion", false);
                    preferences.edit().putBoolean("reduceMotion", next).apply();
                    recreate();
                }, false);
        addAction("ⓘ  دربارهٔ برنامه", "آموزش آفلاین ابعاد ۱ تا ۴",
                0xff29334f, () -> new AlertDialog.Builder(this)
                        .setTitle("What's 4th D?")
                        .setMessage("یک آزمایشگاه آموزشی آفلاین برای شناخت ابعاد، شکل‌های هندسی و تسراکت.\n\nاین برنامه برای یادگیری مفاهیم پایه طراحی شده است.")
                        .setPositiveButton("متوجه شدم", null).show(), false);

        addSpace(18);
        TextView footer = makeText("یک قدم کوچک؛ یک بُعد تازه.", 12, 0xff7183aa, false);
        footer.setGravity(Gravity.CENTER);
        box.addView(footer, matchWrap());
        addSpace(20);

        animateEntries(box);
    }

    private void buildHeroCard() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(20), dp(20), dp(20), dp(20));
        hero.setBackground(gradient(new int[]{0xff392d78, 0xff182b59}, 24, 0xff8974dd));
        TextView eyebrow = makeText("THE FOURTH DIMENSION", 10, 0xffd5c9ff, true);
        hero.addView(eyebrow, matchWrap());

        TextView title = makeText("آماده‌ای بُعد چهارم را ببینی؟", 19, Color.WHITE, true);
        LinearLayout.LayoutParams titleParams = matchWrap();
        titleParams.topMargin = dp(10);
        hero.addView(title, titleParams);

        TextView subtitle = makeText("با چرخش و فرافکنی، تصویر دوبعدی یک هندسهٔ چهاربعدی را کاوش کن.",
                13, 0xffd0d6f1, false);
        LinearLayout.LayoutParams subtitleParams = matchWrap();
        subtitleParams.topMargin = dp(7);
        hero.addView(subtitle, subtitleParams);

        TextView cta = makeText("ورود به دنیای چهاربعدی    ←", 14, 0xff191333, true);
        cta.setGravity(Gravity.CENTER);
        cta.setPadding(dp(16), dp(12), dp(16), dp(12));
        cta.setBackground(ripple(0xffe6dcff, 0xffe6dcff, 16));
        cta.setOnClickListener(v -> open(3));
        LinearLayout.LayoutParams ctaParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ctaParams.topMargin = dp(16);
        hero.addView(cta, ctaParams);

        LinearLayout.LayoutParams params = matchWrap();
        params.bottomMargin = dp(16);
        box.addView(hero, params);
    }

    private void buildProgressCard() {
        LinearLayout panel = panel();
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18), dp(16), dp(18), dp(16));

        TextView heading = makeText("پیشرفت کاوش تو", 16, 0xfff1f4ff, true);
        panel.addView(heading, matchWrap());

        progressText = makeText("", 13, 0xffabb9d8, false);
        LinearLayout.LayoutParams textParams = matchWrap();
        textParams.topMargin = dp(5);
        panel.addView(progressText, textParams);

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgressTintList(ColorStateList.valueOf(0xff9a82ff));
        progressBar.setProgressBackgroundTintList(ColorStateList.valueOf(0xff293654));
        progressBar.setIndeterminate(false);
        LinearLayout.LayoutParams barParams = matchWrap();
        barParams.topMargin = dp(13);
        panel.addView(progressBar, barParams);

        LinearLayout.LayoutParams params = matchWrap();
        params.bottomMargin = dp(20);
        box.addView(panel, params);
        updateProgress();
    }

    private void updateProgress() {
        if (progressText == null || progressBar == null) return;
        int score = 0;
        for (int i = 0; i < 4; i++) score += preferences.getInt("s" + i, 0);
        int percent = Math.min(100, score * 100 / 12);
        progressText.setText("امتیاز آزمون‌ها: " + score + " از ۱۲   ·   " + percent + "٪");
        progressBar.setProgress(percent);
    }

    private void addSectionTitle(String title, String subtitle) {
        TextView t = makeText(title, 18, 0xfff0f3ff, true);
        box.addView(t, matchWrap());
        TextView sub = makeText(subtitle, 12, 0xff8e9fbe, false);
        LinearLayout.LayoutParams p = matchWrap();
        p.topMargin = dp(3);
        p.bottomMargin = dp(12);
        box.addView(sub, p);
    }

    private LinearLayout cardRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        return row;
    }

    private LinearLayout.LayoutParams weightedCardParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p.setMargins(dp(4), 0, dp(4), 0);
        return p;
    }

    private View dimensionCard(int index) {
        int accent = ACCENTS[index];
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.START);
        card.setPadding(dp(15), dp(16), dp(15), dp(16));
        card.setMinimumHeight(dp(154));
        card.setBackground(ripple(0xff151f3a, accent, 20));
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription(NAMES[index] + "، " + DESCRIPTIONS[index]);

        TextView number = makeText(String.format("%02d", index + 1), 25, accent, true);
        card.addView(number, matchWrap());

        TextView name = makeText(NAMES[index], 15, 0xfff1f4ff, true);
        LinearLayout.LayoutParams nameParams = matchWrap();
        nameParams.topMargin = dp(13);
        card.addView(name, nameParams);

        TextView description = makeText(DESCRIPTIONS[index], 11, 0xff98a8c8, false);
        LinearLayout.LayoutParams descriptionParams = matchWrap();
        descriptionParams.topMargin = dp(5);
        card.addView(description, descriptionParams);

        View accentLine = new View(this);
        accentLine.setBackgroundColor(accent);
        LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(dp(34), dp(3));
        lineParams.topMargin = dp(13);
        card.addView(accentLine, lineParams);
        card.setOnClickListener(v -> open(index));
        pressFeedback(card);
        return card;
    }

    private void addAction(String title, String subtitle, int accent,
                           Runnable action, boolean primary) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(ripple(primary ? 0xff27265a : 0xff151f39,
                primary ? 0xff8d7aff : 0xff384b72, 17));
        TextView main = makeText(title, 15, 0xfff2f4ff, true);
        card.addView(main, matchWrap());
        TextView detail = makeText(subtitle, 11, 0xff9baac8, false);
        LinearLayout.LayoutParams detailParams = matchWrap();
        detailParams.topMargin = dp(4);
        card.addView(detail, detailParams);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> action.run());
        pressFeedback(card);
        LinearLayout.LayoutParams p = matchWrap();
        p.bottomMargin = dp(9);
        box.addView(card, p);
    }

    private LinearLayout panel() {
        LinearLayout p = new LinearLayout(this);
        p.setBackground(ripple(0xff141e38, 0xff2e3c61, 20));
        return p;
    }

    private void addText(String value, int size, int color, boolean bold,
                         int top, int bottom) {
        TextView t = makeText(value, size, color, bold);
        LinearLayout.LayoutParams p = matchWrap();
        p.topMargin = dp(top);
        p.bottomMargin = dp(bottom);
        box.addView(t, p);
    }

    private TextView makeText(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        t.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        t.setLineSpacing(dp(3), 1.0f);
        return t;
    }

    private RippleDrawable ripple(int fill, int stroke, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(dp(radius));
        if (stroke != fill) shape.setStroke(dp(1), stroke);
        return new RippleDrawable(ColorStateList.valueOf(0x35ffffff), shape, null);
    }

    private GradientDrawable gradient(int[] colors, int radius, int stroke) {
        GradientDrawable shape = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, colors);
        shape.setCornerRadius(dp(radius));
        shape.setStroke(dp(1), stroke);
        return shape;
    }

    private void pressFeedback(View view) {
        view.setOnTouchListener((v, event) -> {
            if (preferences.getBoolean("reduceMotion", false)) return false;
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.985f).scaleY(0.985f).setDuration(90).start();
            } else if (event.getAction() == android.view.MotionEvent.ACTION_UP
                    || event.getAction() == android.view.MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(130).start();
            }
            return false;
        });
    }

    private void animateEntries(LinearLayout parent) {
        if (preferences.getBoolean("reduceMotion", false)) return;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(dp(9));
            child.animate().alpha(1f).translationY(0f)
                    .setStartDelay(Math.min(i * 35L, 280L)).setDuration(260).start();
        }
    }

    private void open(int stage) {
        startActivity(new Intent(this, LessonActivity.class).putExtra("stage", stage));
        if (!preferences.getBoolean("reduceMotion", false)) {
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void addSpace(int height) {
        View space = new View(this);
        box.addView(space, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateProgress();
    }
}
