package ir.fourd.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class LessonActivity extends Activity {
    private static final int[] ACCENTS = {
            0xff42d6e8, 0xff45d5c2, 0xff5d9cff, 0xffb77cff, 0xffffbd66
    };
    private static final int[] DARK_SURFACES = {
            0xff10263a, 0xff102d32, 0xff142441, 0xff251a42, 0xff30243a
    };
    private static final int[][] SETS = {
            {0}, {1, 2, 3, 4}, {5, 6, 8, 7}, {9},
            {0, 1, 2, 3, 4, 5, 6, 7, 8, 9}
    };

    private static final String[] TEXT = {
            "بُعد یعنی یک جهت مستقل برای اندازه‌گیری. پاره‌خط ایده‌آل فقط طول دارد (محور X). مثال: فاصلهٔ دو نقطه روی خط‌کش. سر پاره‌خط را بکشید.",
            "سطح دو بُعد دارد: X و Y. طول، اندازهٔ یک خط است (واحد)؛ مساحت، تعداد مربع‌های واحدِ داخل شکل است (واحد مربع). مثال: مستطیل ۴×۳ دوازده مربع دارد.",
            "جسم سه بُعد دارد: X ،Y ،Z. اگر مربع را عمود بر سطحش به اندازهٔ ضلعش بکشیم، مکعب می‌سازد. برای چرخش، روی شکل بکشید.",
            "W جهتی مکانی و عمود بر X و Y و Z است که نمی‌توانیم آن را مستقیماً ببینیم. دو مکعب را رأس‌به‌رأس وصل کنید تا تسراکت ساخته شود. آنچه می‌بینید فرافکنی (سایه) آن روی صفحهٔ دوبعدی است، نه شکل واقعی‌اش. زمان هم گاهی «بُعد چهارم» نامیده می‌شود، اما جهت مکانی نیست. لغزندهٔ «از مکعب به تسراکت» و چرخش‌ها را امتحان کنید.",
            "آزمایشگاه آزاد: شکل، اندازه، رنگ و نمایش را خودتان انتخاب کنید."
    };

    // پرسش | پاسخ درست | گزینهٔ غلط | گزینهٔ غلط | توضیح
    private static final String[][] QUIZ = {
            {
                    "پاره‌خط چند بُعد دارد؟|۱|۲|۳|فقط طول دارد.",
                    "طول از ۲ تا ۷ روی محور؟|۵|۹|۷|۷−۲=۵",
                    "نقطه چند بُعد دارد؟|۰|۱|۲|نقطه طول ندارد."
            },
            {
                    "مساحت مستطیل ۴×۳؟|۱۲|۱۴|۷|۴×۳=۱۲",
                    "محیط مربع با ضلع ۵؟|۲۰|۲۵|۱۰|۴×۵=۲۰",
                    "واحد مساحت؟|واحد مربع|واحد|واحد مکعب|سطح دوبعدی است."
            },
            {
                    "حجم مکعب با ضلع ۳؟|۲۷|۹|۵۴|۳×۳×۳=۲۷",
                    "مکعب چند یال دارد؟|۱۲|۸|۶|۴ بالا، ۴ پایین، ۴ عمودی.",
                    "وجه‌های مکعب چه شکلی‌اند؟|مربع|مثلث|دایره|شش وجه مربعی دارد."
            },
            {
                    "تسراکت چند رأس دارد؟|۱۶|۸|۳۲|دو مکعب: ۸+۸",
                    "چند سلول مکعبی دارد؟|۸|۶|۲۴|مرز آن ۸ مکعب است.",
                    "اندازهٔ چهاربعدی با ضلع ۲؟|۱۶|۸|۶۴|۲⁴=۱۶"
            }
    };

    private static final String[] NAMES = {
            "دنیای یک‌بعدی", "دنیای دوبعدی", "دنیای سه‌بعدی", "دنیای چهاربعدی"
    };

    private ShapeView shapeView;
    private LinearLayout box;
    private TextView info;
    private TextView lessonTitle;
    private SeekBar firstSlider;
    private SharedPreferences preferences;
    private int stage;
    private int target;
    private int accent;
    private boolean reduceMotion;

    @Override
    protected void onCreate(Bundle state) {
        preferences = getSharedPreferences("p", MODE_PRIVATE);
        reduceMotion = preferences.getBoolean("reduceMotion", false);
        setTheme(preferences.getBoolean("dark", true)
                ? R.style.AppTheme : R.style.AppTheme_Light);
        super.onCreate(state);
        setContentView(R.layout.activity_lesson);

        stage = Math.max(0, Math.min(4, getIntent().getIntExtra("stage", 0)));
        accent = ACCENTS[stage];
        shapeView = findViewById(R.id.shape);
        box = findViewById(R.id.box);
        lessonTitle = findViewById(R.id.lessonTitle);

        getWindow().setStatusBarColor(0xff080e20);
        getWindow().setNavigationBarColor(0xff080e20);
        lessonTitle.setText(stage == 4 ? "آزمایشگاه هندسه" : NAMES[stage]);
        TextView back = findViewById(R.id.back);
        back.setOnClickListener(v -> getOnBackPressedDispatcherCompat());
        shapeView.setBackground(gradientBackground(DARK_SURFACES[stage], accent, 24));
        shapeView.color = accent;
        shapeView.shape = SETS[stage][0];
        shapeView.setContentDescription("نمایش تعاملی " +
                (stage == 3 ? "تسراکت" : NAMES[Math.min(stage, 3)]));

        if (stage < 4) preferences.edit().putInt("last", stage).apply();

        TextView eyebrow = text(stage == 4 ? "GEOMETRY LAB" : "DIMENSION " + (stage + 1),
                10, 0xff91a5ce, true);
        addSpaced(eyebrow, 0, 2);
        TextView intro = text(TEXT[stage], 15, 0xffd7deef, false);
        intro.setLineSpacing(dp(5), 1.05f);
        addSpaced(intro, 0, 12);

        info = text("", 14, 0xfff0f4ff, true);
        info.setPadding(dp(16), dp(13), dp(16), dp(13));
        info.setBackground(ripple(0xff151f3b, 0xff35466c, 16));
        addSpaced(info, 0, 13);

        if (SETS[stage].length > 1) {
            button("▦   انتخاب شکل", () -> {
                String[] names = new String[SETS[stage].length];
                for (int i = 0; i < names.length; i++) names[i] = Geo.SHAPES[SETS[stage][i]];
                new AlertDialog.Builder(this).setTitle("یک شکل انتخاب کن")
                        .setItems(names, (dialog, index) -> {
                            shapeView.shape = SETS[stage][index];
                            shapeView.net = false;
                            refresh();
                        }).show();
            });
        }

        firstSlider = slider("طول a", 1, 20, (int) shapeView.a,
                value -> shapeView.a = value);
        shapeView.onDrag = () -> {
            if (firstSlider != null) firstSlider.setProgress((int) shapeView.a - 1);
            refresh();
        };

        if (stage > 0 && stage != 3) {
            slider("عرض / ارتفاع b", 1, 20, (int) shapeView.b,
                    value -> shapeView.b = value);
        }
        if (stage == 2 || stage == 4) {
            slider("عمق c", 1, 20, (int) shapeView.c,
                    value -> shapeView.c = value);
        }
        if (stage >= 3) {
            slider("چرخش XW", 0, 360, 0, value -> shapeView.xw = value);
            slider("چرخش YW", 0, 360, 0, value -> shapeView.yw = value);
            slider("چرخش ZW", 0, 360, 0, value -> shapeView.zw = value);
            slider("از مکعب به تسراکت", 0, 100, 100,
                    value -> shapeView.morph = value / 100f);
        }

        check("نمایش رأس‌ها", value -> shapeView.verts = value);
        check("نمایش یال‌ها / ضلع‌ها", value -> shapeView.edges = value);
        check("نمایش وجه‌ها / رنگ داخل (خاموش = سیمی)", value -> shapeView.faces = value);
        check("نمایش محورها", value -> shapeView.axes = value);

        button("✦   تغییر رنگ شکل", () -> {
            int[] colors = {0xff4da3ff, 0xffb57bff, 0xffffa45c, 0xff42d6c5};
            int index = 0;
            while (index < colors.length - 1 && colors[index] != shapeView.color) index++;
            shapeView.color = colors[(index + 1) % colors.length];
            shapeView.invalidate();
        });

        if (stage == 2 || stage == 4) {
            button("▤   گستردهٔ مکعب / بازگشت", () -> {
                shapeView.shape = 5;
                shapeView.net = !shapeView.net;
                refresh();
            });
        }
        if (stage < 4) {
            button("◎   تمرین تعاملی", this::practice);
            button("✓   شروع آزمون", () -> quiz(0, 0));
        }
        button("↓   ذخیرهٔ تصویر در گالری", this::save);
        refresh();
        animateEntries();
    }

    private void getOnBackPressedDispatcherCompat() {
        finish();
        if (!reduceMotion) {
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }

    private void refresh() {
        if (info != null) {
            info.setText(Geo.SHAPES[shapeView.shape] + "\n" +
                    Geo.info(shapeView.shape, shapeView.a, shapeView.b, shapeView.c));
        }
        shapeView.invalidate();
    }

    private TextView text(String value, int size, int color, boolean bold) {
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

    private void addSpaced(View view, int top, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(top);
        p.bottomMargin = dp(bottom);
        box.addView(view, p);
    }

    private void button(String label, Runnable action) {
        TextView b = text(label, 14, 0xfff4f6ff, true);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(50));
        b.setPadding(dp(14), dp(10), dp(14), dp(10));
        b.setBackground(ripple(0xff202a50, accent, 15));
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.bottomMargin = dp(9);
        box.addView(b, p);
        pressFeedback(b);
    }

    private void check(String label, Consumer<Boolean> callback) {
        CheckBox check = new CheckBox(this);
        check.setText(label);
        check.setTextSize(13);
        check.setTextColor(0xffd6deef);
        check.setButtonTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{accent, 0xff7383a3}));
        check.setPadding(dp(3), dp(5), dp(3), dp(5));
        check.setChecked(true);
        check.setOnCheckedChangeListener((button, checked) -> {
            callback.accept(checked);
            shapeView.invalidate();
        });
        box.addView(check, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private SeekBar slider(String label, int min, int max, int value, IntConsumer callback) {
        TextView caption = text(label + "  ·  " + value, 13, 0xffaebcda, true);
        addSpaced(caption, 7, 0);
        SeekBar seek = new SeekBar(this);
        seek.setMax(max - min);
        seek.setProgress(Math.max(0, Math.min(max - min, value - min)));
        seek.setProgressTintList(ColorStateList.valueOf(accent));
        seek.setThumbTintList(ColorStateList.valueOf(accent));
        seek.setProgressBackgroundTintList(ColorStateList.valueOf(0xff344262));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        p.bottomMargin = dp(5);
        box.addView(seek, p);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int next = progress + min;
                caption.setText(label + "  ·  " + next);
                callback.accept(next);
                refresh();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        return seek;
    }

    private void say(String message) {
        new AlertDialog.Builder(this).setMessage(message)
                .setPositiveButton("باشه", null).show();
    }

    private void practice() {
        if (stage == 3) {
            EditText input = new EditText(this);
            input.setHint("رأس، یال، سلول (با فاصله)");
            new AlertDialog.Builder(this).setTitle("تسراکت را بشمار")
                    .setView(input).setPositiveButton("بررسی", (dialog, which) -> {
                        StringBuilder digits = new StringBuilder();
                        for (char ch : input.getText().toString().trim().toCharArray()) {
                            digits.append(Character.isDigit(ch)
                                    ? String.valueOf(Character.digit(ch, 10)) : " ");
                        }
                        boolean correct = digits.toString().trim().replaceAll(" +", " ")
                                .equals("16 32 8");
                        showFeedback(correct, "۱۶ رأس، ۳۲ یال و ۸ سلول مکعبی.");
                    }).show();
            return;
        }
        if (target == 0) {
            Random random = new Random();
            target = stage == 0 ? 1 + random.nextInt(20)
                    : stage == 1 ? (2 + random.nextInt(6)) * (2 + random.nextInt(6))
                    : 8 * (1 + random.nextInt(8));
            shapeView.shape = stage == 0 ? 0 : stage == 1 ? 2 : 6;
            shapeView.net = false;
            refresh();
            say((stage == 0 ? "طول پاره‌خط را " : stage == 1
                    ? "مستطیلی با مساحت " : "مکعب‌مستطیلی با حجم ")
                    + target + " بساز و دوباره «تمرین تعاملی» را بزن.");
        } else {
            double measure = Geo.measure(shapeView.shape,
                    shapeView.a, shapeView.b, shapeView.c);
            boolean correct = shapeView.shape == (stage == 0 ? 0 : stage == 1 ? 2 : 6)
                    && measure == target;
            showFeedback(correct, correct ? "مقدار موردنظر را دقیق پیدا کردی."
                    : "هدف " + target + " است و مقدار فعلی " + measure + ".");
            if (correct) target = 0;
        }
    }

    private void showFeedback(boolean correct, String detail) {
        new AlertDialog.Builder(this)
                .setTitle(correct ? "درست است! ✦" : "یک بار دیگر امتحان کن")
                .setMessage(detail)
                .setPositiveButton("ادامه", null)
                .show();
    }

    private void quiz(int index, int score) {
        if (index == 3) {
            int previous = preferences.getInt("s" + stage, 0);
            preferences.edit().putInt("s" + stage, Math.max(score, previous)).apply();
            new AlertDialog.Builder(this)
                    .setTitle("نتیجهٔ کاوش")
                    .setMessage("امتیاز تو: " + score + " از ۳\n"
                            + (score == 3 ? "عالی بود! هر سه پرسش را درست پاسخ دادی."
                            : "پاسخ‌های درست را مرور کن و دوباره تلاش کن."))
                    .setPositiveButton("پایان", null).show();
            return;
        }
        String[] parts = QUIZ[stage][index].split("\\|");
        List<String> options = new ArrayList<>(Arrays.asList(parts[1], parts[2], parts[3]));
        Collections.shuffle(options);
        new AlertDialog.Builder(this).setTitle(parts[0]).setCancelable(false)
                .setItems(options.toArray(new String[0]), (dialog, choice) -> {
                    boolean correct = options.get(choice).equals(parts[1]);
                    new AlertDialog.Builder(this)
                            .setTitle(correct ? "پاسخ درست" : "پاسخ درست این بود")
                            .setMessage("پاسخ: " + parts[1] + "\n" + parts[4])
                            .setCancelable(false)
                            .setPositiveButton("پرسش بعد", (nextDialog, which) ->
                                    quiz(index + 1, score + (correct ? 1 : 0)))
                            .show();
                }).show();
    }

    private void save() {
        if (shapeView.getWidth() <= 0 || shapeView.getHeight() <= 0) {
            say("نمای شکل هنوز آماده نیست. دوباره تلاش کن.");
            return;
        }
        Bitmap bitmap = Bitmap.createBitmap(shapeView.getWidth(),
                shapeView.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(0xff0b1227);
        shapeView.draw(canvas);
        String name = "Whats4thD_" + System.currentTimeMillis() + ".png";
        Uri uri = null;
        String location = "Pictures/Whats4thD";

        try {
            OutputStream output;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "image/png");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES + "/Whats4thD");
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                uri = getContentResolver().insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new IllegalStateException("گالری در دسترس نیست");
                output = getContentResolver().openOutputStream(uri);
                if (output == null) throw new IllegalStateException("فایل تصویر باز نشد");
                try (OutputStream stream = output) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                }
                ContentValues ready = new ContentValues();
                ready.put(MediaStore.MediaColumns.IS_PENDING, 0);
                getContentResolver().update(uri, ready, null, null);
            } else {
                File folder = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
                if (folder == null) throw new IllegalStateException("فضای ذخیره‌سازی در دسترس نیست");
                if (!folder.exists() && !folder.mkdirs()) {
                    throw new IllegalStateException("ساخت پوشهٔ تصویر ممکن نشد");
                }
                File file = new File(folder, name);
                try (OutputStream stream = new FileOutputStream(file)) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                }
                location = file.getAbsolutePath();
            }
            Toast.makeText(this, "تصویر ذخیره شد: " + location,
                    Toast.LENGTH_LONG).show();
        } catch (Exception error) {
            if (uri != null) getContentResolver().delete(uri, null, null);
            say("ذخیرهٔ تصویر انجام نشد: " + error.getMessage());
        } finally {
            bitmap.recycle();
        }
    }

    private void animateEntries() {
        if (reduceMotion) return;
        for (int i = 0; i < box.getChildCount(); i++) {
            View child = box.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(dp(7));
            child.animate().alpha(1f).translationY(0f)
                    .setStartDelay(Math.min(i * 24L, 240L)).setDuration(240).start();
        }
    }

    private void pressFeedback(View view) {
        view.setOnTouchListener((targetView, event) -> {
            if (reduceMotion) return false;
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                targetView.animate().scaleX(0.99f).scaleY(0.99f).setDuration(80).start();
            } else if (event.getAction() == android.view.MotionEvent.ACTION_UP
                    || event.getAction() == android.view.MotionEvent.ACTION_CANCEL) {
                targetView.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
            }
            return false;
        });
    }

    private RippleDrawable ripple(int fill, int stroke, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(fill);
        background.setCornerRadius(dp(radius));
        background.setStroke(dp(1), stroke);
        return new RippleDrawable(ColorStateList.valueOf(0x35ffffff), background, null);
    }

    private GradientDrawable gradientBackground(int fill, int stroke, int radius) {
        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{fill, 0xff0c142a});
        background.setCornerRadius(dp(radius));
        background.setStroke(dp(1), stroke);
        return background;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
