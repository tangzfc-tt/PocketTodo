package com.opensource.pockettodo;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private final List<Task> tasks = new ArrayList<>();
    private LinearLayout root;
    private LinearLayout listContainer;
    private TextView activeCountView;
    private TextView completedCountView;
    private TextView themeButton;
    private String filter = "all";
    private boolean darkMode = false;

    private Palette colors;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tasks.addAll(TaskStorage.load(this));
        colors = Palette.light();
        buildUi();
        render();
    }

    private void buildUi() {
        Window window = getWindow();
        window.setStatusBarColor(colors.background);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(18));
        root.setBackgroundColor(colors.background);
        setContentView(root);
    }

    private void render() {
        colors = darkMode ? Palette.dark() : Palette.light();
        root.removeAllViews();
        root.setBackgroundColor(colors.background);
        getWindow().setStatusBarColor(colors.background);
        getWindow().getDecorView().setSystemUiVisibility(darkMode ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        root.addView(header());
        root.addView(inputRow());
        root.addView(listArea(), new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1
        ));
        root.addView(filterTabs());
        renderTasks();
    }

    private View header() {
        LinearLayout section = vertical(0);
        section.setPadding(0, 0, 0, dp(16));

        LinearLayout topRow = horizontal(0);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titleGroup = vertical(0);
        TextView kicker = label("今天", 14, colors.textMuted, Typeface.BOLD);
        TextView title = label("PocketTodo", 34, colors.text, Typeface.BOLD);
        TextView date = label(DateFormat.getDateInstance(DateFormat.FULL, Locale.CHINA).format(new Date()), 15, colors.textMuted, Typeface.NORMAL);
        titleGroup.addView(kicker);
        titleGroup.addView(title);
        titleGroup.addView(date);

        topRow.addView(titleGroup, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        themeButton = button(darkMode ? "日" : "夜", colors.surface, colors.text);
        themeButton.setOnClickListener(view -> {
            darkMode = !darkMode;
            render();
        });
        topRow.addView(themeButton, squareParams(44));
        section.addView(topRow);

        LinearLayout stats = horizontal(dp(18));
        stats.setGravity(Gravity.CENTER);
        stats.setPadding(dp(20), dp(14), dp(20), dp(14));
        stats.setBackground(round(colors.surface, colors.border, 18));

        LinearLayout active = vertical(0);
        active.setGravity(Gravity.CENTER);
        activeCountView = label("0", 24, colors.accent, Typeface.BOLD);
        active.addView(activeCountView);
        active.addView(label("待完成", 13, colors.textMuted, Typeface.NORMAL));

        LinearLayout done = vertical(0);
        done.setGravity(Gravity.CENTER);
        completedCountView = label("0", 24, colors.text, Typeface.BOLD);
        done.addView(completedCountView);
        done.addView(label("已完成", 13, colors.textMuted, Typeface.NORMAL));

        stats.addView(active, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        stats.addView(done, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        LinearLayout.LayoutParams statsParams = matchWrap();
        statsParams.topMargin = dp(18);
        section.addView(stats, statsParams);
        return section;
    }

    private View inputRow() {
        LinearLayout row = horizontal(dp(12));
        row.setPadding(dp(8), dp(8), dp(8), dp(8));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(round(colors.surface, colors.border, 20));

        EditText input = new EditText(this);
        input.setHint("添加一个新任务");
        input.setHintTextColor(colors.textMuted);
        input.setTextColor(colors.text);
        input.setTextSize(16);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setPadding(dp(16), 0, dp(16), 0);
        input.setBackground(round(colors.input, Color.TRANSPARENT, 16));
        input.setOnEditorActionListener((view, actionId, event) -> {
            addTask(input);
            return true;
        });

        TextView add = button("+", colors.accent, Color.WHITE);
        add.setTextSize(28);
        add.setOnClickListener(view -> addTask(input));

        row.addView(input, new LinearLayout.LayoutParams(0, dp(52), 1));
        row.addView(add, squareParams(52));
        return withBottomMargin(row, 16);
    }

    private View listArea() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        listContainer = vertical(dp(12));
        scrollView.addView(listContainer, matchWrap());
        return scrollView;
    }

    private View filterTabs() {
        LinearLayout tabs = horizontal(dp(6));
        tabs.setPadding(dp(6), dp(6), dp(6), dp(6));
        tabs.setBackground(round(colors.surface, colors.border, 18));
        tabs.addView(tab("全部", "all"), tabParams());
        tabs.addView(tab("进行中", "active"), tabParams());
        tabs.addView(tab("已完成", "completed"), tabParams());
        return tabs;
    }

    private TextView tab(String text, String value) {
        boolean selected = filter.equals(value);
        TextView tab = button(text, selected ? colors.accent : Color.TRANSPARENT, selected ? Color.WHITE : colors.textMuted);
        tab.setTextSize(14);
        tab.setOnClickListener(view -> {
            filter = value;
            render();
        });
        return tab;
    }

    private void renderTasks() {
        listContainer.removeAllViews();
        int active = 0;
        int completed = 0;

        for (Task task : tasks) {
            if (task.completed) {
                completed++;
            } else {
                active++;
            }
        }

        activeCountView.setText(String.valueOf(active));
        completedCountView.setText(String.valueOf(completed));

        List<Task> visibleTasks = filteredTasks();
        if (visibleTasks.isEmpty()) {
            listContainer.setGravity(Gravity.CENTER);
            listContainer.addView(emptyState());
            return;
        }

        listContainer.setGravity(Gravity.NO_GRAVITY);
        for (Task task : visibleTasks) {
            listContainer.addView(taskRow(task), matchWrap());
        }
    }

    private View taskRow(Task task) {
        LinearLayout row = horizontal(dp(12));
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(14), dp(14), dp(14));
        row.setMinimumHeight(dp(72));
        row.setBackground(round(task.completed ? colors.surfaceMuted : colors.surface, colors.border, 18));

        TextView check = button(task.completed ? "✓" : "", task.completed ? colors.accent : Color.TRANSPARENT, Color.WHITE);
        check.setBackground(round(task.completed ? colors.accent : Color.TRANSPARENT, task.completed ? colors.accent : colors.border, 13));
        check.setOnClickListener(view -> {
            task.completed = !task.completed;
            task.updatedAt = System.currentTimeMillis();
            persistAndRender();
        });
        row.addView(check, squareParams(28));

        TextView title = label(task.title, 16, task.completed ? colors.textMuted : colors.text, Typeface.BOLD);
        title.setPaintFlags(task.completed ? title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG : title.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        title.setOnClickListener(view -> editTask(task));
        row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView delete = button("×", colors.input, colors.danger);
        delete.setTextSize(24);
        delete.setOnClickListener(view -> {
            tasks.remove(task);
            persistAndRender();
        });
        row.addView(delete, squareParams(36));

        LinearLayout.LayoutParams params = matchWrap();
        params.bottomMargin = dp(12);
        row.setLayoutParams(params);
        return row;
    }

    private View emptyState() {
        LinearLayout empty = vertical(0);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(28), dp(48), dp(28), dp(48));
        empty.addView(label("✓", 46, colors.accent, Typeface.BOLD));
        empty.addView(label("暂时没有任务", 21, colors.text, Typeface.BOLD));
        TextView helper = label("添加一条待办，把今天安排清楚。", 15, colors.textMuted, Typeface.NORMAL);
        helper.setGravity(Gravity.CENTER);
        empty.addView(helper);
        return empty;
    }

    private void addTask(EditText input) {
        String title = input.getText().toString().trim();
        if (title.isEmpty()) {
            return;
        }

        tasks.add(0, Task.create(title));
        input.setText("");
        InputMethodManager manager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (manager != null) {
            manager.hideSoftInputFromWindow(input.getWindowToken(), 0);
        }
        persistAndRender();
    }

    private void editTask(Task task) {
        EditText input = new EditText(this);
        input.setText(task.title);
        input.setSelection(task.title.length());
        input.setSingleLine(false);
        input.setTextColor(colors.text);
        input.setHintTextColor(colors.textMuted);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("编辑任务")
            .setView(input)
            .setNegativeButton("取消", null)
            .setPositiveButton("保存", null)
            .create();

        dialog.setOnShowListener(dialogInterface -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String nextTitle = input.getText().toString().trim();
            if (nextTitle.isEmpty()) {
                Toast.makeText(this, "任务名称不能为空", Toast.LENGTH_SHORT).show();
                return;
            }
            task.title = nextTitle;
            task.updatedAt = System.currentTimeMillis();
            dialog.dismiss();
            persistAndRender();
        }));

        dialog.show();
    }

    private List<Task> filteredTasks() {
        List<Task> visible = new ArrayList<>();
        for (Task task : tasks) {
            if ("active".equals(filter) && task.completed) {
                continue;
            }
            if ("completed".equals(filter) && !task.completed) {
                continue;
            }
            visible.add(task);
        }
        return visible;
    }

    private void persistAndRender() {
        TaskStorage.save(this, tasks);
        render();
    }

    private TextView label(String text, int sp, int color, int style) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setTypeface(Typeface.DEFAULT, style);
        view.setIncludeFontPadding(true);
        return view;
    }

    private TextView button(String text, int background, int color) {
        TextView view = label(text, 15, color, Typeface.BOLD);
        view.setGravity(Gravity.CENTER);
        view.setBackground(round(background, colors.border, 14));
        view.setClickable(true);
        view.setFocusable(true);
        return view;
    }

    private GradientDrawable round(int fillColor, int strokeColor, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fillColor);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeColor != Color.TRANSPARENT) {
            drawable.setStroke(dp(1), strokeColor);
        }
        return drawable;
    }

    private LinearLayout vertical(int gapDp) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        if (gapDp > 0) {
            layout.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
            layout.setDividerDrawable(new SpacerDrawable(dp(gapDp), false));
        }
        return layout;
    }

    private LinearLayout horizontal(int gapDp) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        if (gapDp > 0) {
            layout.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
            layout.setDividerDrawable(new SpacerDrawable(dp(gapDp), true));
        }
        return layout;
    }

    private View withBottomMargin(View view, int marginDp) {
        LinearLayout.LayoutParams params = matchWrap();
        params.bottomMargin = dp(marginDp);
        view.setLayoutParams(params);
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams squareParams(int sizeDp) {
        return new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp));
    }

    private LinearLayout.LayoutParams tabParams() {
        return new LinearLayout.LayoutParams(0, dp(42), 1);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static final class Palette {
        final int background;
        final int surface;
        final int surfaceMuted;
        final int text;
        final int textMuted;
        final int border;
        final int accent;
        final int danger;
        final int input;

        Palette(int background, int surface, int surfaceMuted, int text, int textMuted, int border, int accent, int danger, int input) {
            this.background = background;
            this.surface = surface;
            this.surfaceMuted = surfaceMuted;
            this.text = text;
            this.textMuted = textMuted;
            this.border = border;
            this.accent = accent;
            this.danger = danger;
            this.input = input;
        }

        static Palette light() {
            return new Palette(
                Color.rgb(247, 243, 236),
                Color.WHITE,
                Color.rgb(239, 232, 221),
                Color.rgb(36, 33, 29),
                Color.rgb(123, 113, 101),
                Color.rgb(229, 218, 203),
                Color.rgb(37, 111, 104),
                Color.rgb(185, 75, 75),
                Color.rgb(251, 250, 247)
            );
        }

        static Palette dark() {
            return new Palette(
                Color.rgb(21, 23, 25),
                Color.rgb(32, 35, 38),
                Color.rgb(43, 48, 52),
                Color.rgb(243, 239, 232),
                Color.rgb(170, 163, 154),
                Color.rgb(55, 60, 65),
                Color.rgb(97, 184, 169),
                Color.rgb(255, 138, 128),
                Color.rgb(24, 27, 30)
            );
        }
    }
}
