package com.nanuma.switcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.content.ComponentName;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class MainActivity extends Activity {
    public static final String GAME_PACKAGE = "com.komoe.kmumamusumegp";
    private static final int PURPLE = Color.rgb(111, 83, 153);
    public static final String SETTINGS_PREFS = "nanuma_settings";
    public static final String KEY_THEME_MODE = "theme_mode";
    public static final String KEY_ARM_WINDOW_MS = "arm_window_ms";
    public static final String KEY_AUTO_CLEAR_CLIP = "auto_clear_clipboard";
    private int BG, INK, MUTED, SURFACE, STROKE, SOFT, INPUT_BG, SELECTED_BG;
    private boolean darkMode;
    private final android.os.Handler clipHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private static final int GOLD = Color.rgb(211, 164, 82);
    private final List<Account> accounts = new ArrayList<>();
    private LinearLayout accountList;
    private EditText searchBox;
    private TextView countLabel, filterAll, filterFav;
    private String selectedId = "";
    private boolean favoritesOnly = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        initTheme();
        loadAccounts();
        buildScreen();
    }

    private SharedPreferences settings() { return getSharedPreferences(SETTINGS_PREFS, MODE_PRIVATE); }

    private void initTheme() {
        String mode = settings().getString(KEY_THEME_MODE, "system");
        if ("dark".equals(mode)) darkMode = true;
        else if ("light".equals(mode)) darkMode = false;
        else darkMode = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        if (darkMode) {
            BG = Color.rgb(22, 19, 28); INK = Color.rgb(240, 236, 246); MUTED = Color.rgb(168, 159, 184);
            SURFACE = Color.rgb(38, 33, 48); STROKE = Color.rgb(62, 54, 78); SOFT = Color.rgb(52, 44, 68);
            INPUT_BG = Color.rgb(44, 39, 56); SELECTED_BG = Color.rgb(58, 46, 80);
        } else {
            BG = Color.rgb(248, 246, 250); INK = Color.rgb(43, 36, 57); MUTED = Color.rgb(126, 117, 139);
            SURFACE = Color.WHITE; STROKE = 0xFFE8E2ED; SOFT = 0xFFF1ECF6;
            INPUT_BG = 0xFFF9F7FA; SELECTED_BG = 0xFFF0EAF8;
        }
    }

    private long armWindowMs() { return settings().getLong(KEY_ARM_WINDOW_MS, 120_000L); }

    private void loadAccounts() {
        try { accounts.clear(); accounts.addAll(SecureStore.load(this)); }
        catch (Exception e) { toast("讀取加密帳號庫失敗：" + e.getMessage()); }
    }

    private void saveAccounts() {
        try { SecureStore.save(this, accounts); }
        catch (Exception e) { toast("保存失敗：" + e.getMessage()); }
    }

    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + .5f); }

    private GradientDrawable shape(int color, int radiusDp, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) d.setStroke(dp(1), strokeColor);
        return d;
    }

    private TextView label(String value, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }

    private void buildScreen() {
        LinearLayout page = column();
        page.setBackgroundColor(BG);
        page.setPadding(dp(18), dp(18), dp(18), dp(12));

        LinearLayout hero = column();
        hero.setPadding(dp(18), dp(18), dp(18), dp(18));
        hero.setBackground(shape(Color.rgb(54, 43, 72), 24, 0));
        LinearLayout brand = row();
        android.widget.ImageView horse = new android.widget.ImageView(this);
        horse.setImageResource(R.mipmap.ic_launcher);
        horse.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        brand.addView(horse, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout brandText = column();
        brandText.addView(label("NanUma", 27, Color.WHITE, true));
        brandText.addView(label("TRAINER ACCOUNT SELECTOR", 10, 0xFFD8CDE7, true));
        brand.addView(brandText, new LinearLayout.LayoutParams(0, -2, 1));
        TextView server = label("台服", 12, Color.WHITE, true);
        server.setGravity(Gravity.CENTER); server.setPadding(dp(12), dp(7), dp(12), dp(7));
        server.setBackground(shape(0xFF78618F, 30, 0)); brand.addView(server);
        TextView settingsBtn = label("⚙ 設定", 12, Color.WHITE, true);
        settingsBtn.setGravity(Gravity.CENTER); settingsBtn.setPadding(dp(12), dp(7), dp(12), dp(7));
        settingsBtn.setBackground(shape(0xFF78618F, 30, 0));
        LinearLayout.LayoutParams setp = new LinearLayout.LayoutParams(-2, -2); setp.leftMargin = dp(8);
        settingsBtn.setOnClickListener(v -> showSettings());
        brand.addView(settingsBtn, setp);
        hero.addView(brand);
        TextView heading = label("選擇你的訓練員帳號", 20, Color.WHITE, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2); hp.topMargin = dp(20); hero.addView(heading, hp);
        TextView desc = label("保存多組登入資料，快速找到下一個出走的訓練員。", 12, 0xFFE1D9EA, false);
        LinearLayout.LayoutParams dpv = new LinearLayout.LayoutParams(-1, -2); dpv.topMargin = dp(5); hero.addView(desc, dpv);
        LinearLayout stats = row();
        countLabel = label("0 個帳號", 13, Color.WHITE, true);
        countLabel.setIncludeFontPadding(true);
        TextView encrypted = label("◆ 本機加密保管", 11, 0xFFE7D9B9, true);
        encrypted.setIncludeFontPadding(true);
        stats.addView(countLabel, new LinearLayout.LayoutParams(0, -2, 1));
        stats.addView(encrypted, new LinearLayout.LayoutParams(-2, -2));
        LinearLayout.LayoutParams statp = new LinearLayout.LayoutParams(-1, -2); statp.topMargin = dp(16);
        hero.addView(stats, statp);
        page.addView(hero);

        searchBox = new EditText(this);
        searchBox.setSingleLine(true); searchBox.setTextSize(14); searchBox.setTextColor(INK);
        searchBox.setHintTextColor(0xFF9B93A6); searchBox.setHint("⌕  搜尋帳號名稱或電子郵件");
        searchBox.setPadding(dp(15), 0, dp(15), 0); searchBox.setBackground(shape(SURFACE, 15, STROKE));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, dp(50)); sp.topMargin = dp(16); page.addView(searchBox, sp);
        searchBox.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            public void onTextChanged(CharSequence s, int st, int before, int count) { renderAccounts(); }
            public void afterTextChanged(android.text.Editable e) {}
        });

        LinearLayout controls = row();
        filterAll = label("全部帳號", 13, Color.WHITE, true);
        filterAll.setGravity(Gravity.CENTER); filterAll.setPadding(dp(15), dp(9), dp(15), dp(9));
        filterFav = label("★ 收藏", 13, MUTED, true);
        filterFav.setGravity(Gravity.CENTER); filterFav.setPadding(dp(15), dp(9), dp(15), dp(9));
        filterAll.setOnClickListener(v -> { favoritesOnly = false; updateFilters(); renderAccounts(); });
        filterFav.setOnClickListener(v -> { favoritesOnly = true; updateFilters(); renderAccounts(); });
        controls.addView(filterAll); controls.addView(filterFav);
        View spacer = new View(this); controls.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));
        TextView add = label("＋ 新增帳號", 13, Color.WHITE, true);
        add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(10), dp(14), dp(10)); add.setBackground(shape(PURPLE, 14, 0));
        add.setOnClickListener(v -> editAccount(null)); controls.addView(add);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2); cp.topMargin = dp(12); page.addView(controls, cp);

        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(false);
        accountList = column();
        scroll.addView(accountList, new ScrollView.LayoutParams(-1, -2));
        LinearLayout.LayoutParams scp = new LinearLayout.LayoutParams(-1, 0, 1); scp.topMargin = dp(8); page.addView(scroll, scp);

        LinearLayout assist = row();
        assist.setPadding(dp(12), dp(10), dp(12), dp(10));
        assist.setBackground(shape(SURFACE, 14, STROKE));
        LinearLayout assistText = column();
        assistText.addView(label("登入輔助", 13, INK, true));
        assistText.addView(label(isAccessibilityEnabled() ? "已啟用：只在台服賽馬娘填入所選帳號" : "尚未啟用：需要你在系統設定授權", 11, MUTED, false));
        assist.addView(assistText, new LinearLayout.LayoutParams(0, -2, 1));
        TextView setupAssist = label(isAccessibilityEnabled() ? "管理" : "設定", 12, Color.WHITE, true);
        setupAssist.setGravity(Gravity.CENTER); setupAssist.setPadding(dp(14), dp(9), dp(14), dp(9));
        setupAssist.setBackground(shape(PURPLE, 12, 0));
        setupAssist.setOnClickListener(v -> openAccessibilitySettings());
        assist.addView(setupAssist);
        LinearLayout.LayoutParams assistParams = new LinearLayout.LayoutParams(-1, -2);
        assistParams.topMargin = dp(12); page.addView(assist, assistParams);

        TextView footer = label("自動填入只會在你選擇帳號後觸發，限台服賽馬娘且有效 " + (armWindowMs() / 60000) + " 分鐘；不會自動按登入。若遊戲欄位不允許無障礙輸入，請使用複製密碼備援。", 11, MUTED, false);
        footer.setPadding(dp(3), dp(10), dp(3), 0); page.addView(footer);
        setContentView(page);
        updateFilters(); renderAccounts();
    }

    private void updateFilters() {
        filterAll.setBackground(shape(favoritesOnly ? 0x00000000 : PURPLE, 14, favoritesOnly ? 0 : PURPLE));
        filterFav.setBackground(shape(favoritesOnly ? PURPLE : 0x00000000, 14, favoritesOnly ? 0 : 0x00000000));
        filterAll.setTextColor(favoritesOnly ? MUTED : Color.WHITE);
        filterFav.setTextColor(favoritesOnly ? Color.WHITE : MUTED);
    }

    private void renderAccounts() {
        if (accountList == null) return;
        accountList.removeAllViews();
        String query = searchBox == null ? "" : searchBox.getText().toString().trim().toLowerCase(Locale.ROOT);
        countLabel.setText(accounts.size() + " 個帳號");
        List<Account> shown = new ArrayList<>();
        for (Account a : accounts) {
            String haystack = (a.name + " " + a.email + " " + a.note).toLowerCase(Locale.ROOT);
            if ((!favoritesOnly || a.favorite) && haystack.contains(query)) shown.add(a);
        }
        Collections.sort(shown, (a, b) -> Boolean.compare(b.favorite, a.favorite));
        if (shown.isEmpty()) {
            LinearLayout empty = column(); empty.setGravity(Gravity.CENTER); empty.setPadding(dp(20), dp(38), dp(20), dp(38));
            empty.setBackground(shape(SURFACE, 18, STROKE));
            empty.addView(label("🐎", 32, PURPLE, true));
            TextView msg = label(query.isEmpty() ? (favoritesOnly ? "還沒有收藏帳號" : "你的第一個訓練員帳號，從這裡開始") : "找不到符合的帳號", 15, INK, true);
            msg.setGravity(Gravity.CENTER); LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1, -2); mp.topMargin = dp(8); empty.addView(msg, mp);
            TextView hint = label("點擊上方「新增帳號」建立登入資料", 12, MUTED, false); hint.setGravity(Gravity.CENTER); empty.addView(hint);
            accountList.addView(empty); return;
        }
        for (Account account : shown) accountList.addView(accountCard(account));
    }

    private View accountCard(Account a) {
        LinearLayout card = column(); card.setPadding(dp(15), dp(13), dp(13), dp(12));
        boolean selected = a.id.equals(selectedId);
        card.setBackground(shape(selected ? SELECTED_BG : SURFACE, 18, selected ? 0xFFB9A5D2 : STROKE));
        LinearLayout top = row();
        TextView avatar = label(a.favorite ? "★" : "♞", 20, a.favorite ? GOLD : PURPLE, true);
        avatar.setGravity(Gravity.CENTER); avatar.setBackground(shape(SOFT, 14, 0));
        top.addView(avatar, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout names = column(); names.setPadding(dp(11), 0, dp(5), 0);
        names.addView(label(a.name, 16, INK, true));
        TextView email = label(a.email, 11, MUTED, false); email.setSingleLine(true); email.setEllipsize(android.text.TextUtils.TruncateAt.END); names.addView(email);
        top.addView(names, new LinearLayout.LayoutParams(0, -2, 1));
        TextView pick = label(selected ? "已選擇" : "選擇帳號", 12, selected ? Color.WHITE : PURPLE, true);
        pick.setGravity(Gravity.CENTER); pick.setPadding(dp(12), dp(9), dp(12), dp(9)); pick.setBackground(shape(selected ? PURPLE : SOFT, 12, 0));
        pick.setOnClickListener(v -> selectAndLaunch(a)); top.addView(pick);
        card.addView(top);
        if (a.note != null && !a.note.trim().isEmpty()) {
            TextView note = label(a.note, 11, MUTED, false); note.setPadding(dp(53), dp(5), 0, 0); card.addView(note);
        }
        LinearLayout tools = row(); tools.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        TextView edit = smallAction("編輯", v -> editAccount(a));
        TextView copy = smallAction("複製密碼", v -> copyPassword(a));
        TextView fav = smallAction(a.favorite ? "取消收藏" : "收藏", v -> { a.favorite = !a.favorite; saveAccounts(); renderAccounts(); });
        TextView del = smallAction("刪除", v -> confirmDelete(a));
        tools.addView(edit); tools.addView(copy); tools.addView(fav); tools.addView(del);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2); tp.topMargin = dp(8); card.addView(tools, tp);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2); cp.bottomMargin = dp(9); return wrapCard(card, cp);
    }

    private View wrapCard(View card, LinearLayout.LayoutParams params) { card.setLayoutParams(params); return card; }

    private TextView smallAction(String title, View.OnClickListener click) {
        TextView t = label(title, 11, PURPLE, true); t.setGravity(Gravity.CENTER); t.setPadding(dp(9), dp(7), dp(9), dp(7));
        t.setBackground(shape(SOFT, 10, 0)); t.setOnClickListener(click);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2); p.leftMargin = dp(5); t.setLayoutParams(p); return t;
    }

    private void selectAndLaunch(Account a) {
        selectedId = a.id; renderAccounts();
        new AlertDialog.Builder(this).setTitle("已選擇「" + a.name + "」")
            .setMessage("NanUma 將在你啟動台服賽馬娘後，嘗試填入這組帳號與密碼。只會處理賽馬娘登入畫面，不會自動按下登入。")
            .setNegativeButton("稍後", null)
            .setPositiveButton(isAccessibilityEnabled() ? "啟動並填入" : "設定自動輸入", (d, w) -> {
                if (!isAccessibilityEnabled()) {
                    toast("請在系統設定中啟用「NanUma 登入輔助」，再回來選擇帳號");
                    openAccessibilitySettings();
                    return;
                }
                getSharedPreferences(NanUmaAccessibilityService.PREFS, MODE_PRIVATE).edit()
                    .putString(NanUmaAccessibilityService.KEY_ACCOUNT_ID, a.id)
                    .putLong(NanUmaAccessibilityService.KEY_ARMED_AT, System.currentTimeMillis()).apply();
                launchGame();
            }).show();
    }

    private boolean isAccessibilityEnabled() {
        String enabled = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (TextUtils.isEmpty(enabled)) return false;
        String target = new ComponentName(this, NanUmaAccessibilityService.class).flattenToString();
        TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
        splitter.setString(enabled);
        while (splitter.hasNext()) if (target.equalsIgnoreCase(splitter.next())) return true;
        return false;
    }

    private void openAccessibilitySettings() {
        try { startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }
        catch (Exception e) { toast("無法開啟無障礙設定，請從 Android 設定手動進入"); }
    }

    private void editAccount(Account old) {
        LinearLayout form = column(); form.setPadding(dp(18), dp(5), dp(18), 0);
        EditText name = input("帳號暱稱", false), email = input("小萌帳號／電子郵件", false), pass = input("密碼", true), note = input("備註（選填，例如主帳／活動帳）", false);
        if (old != null) { name.setText(old.name); email.setText(old.email); pass.setText(old.password); note.setText(old.note); }
        form.addView(name); form.addView(email); form.addView(pass); form.addView(note);
        TextView secure = label("密碼會使用 Android Keystore 金鑰在本機加密保存。", 11, MUTED, false);
        secure.setPadding(dp(3), dp(8), dp(3), 0); form.addView(secure);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(old == null ? "新增訓練員帳號" : "編輯訓練員帳號")
            .setView(form).setNegativeButton("取消", null).setPositiveButton("保存", null).create();
        dialog.setOnShowListener(x -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String n = name.getText().toString().trim(), e = email.getText().toString().trim(), p = pass.getText().toString();
            if (n.isEmpty() || e.isEmpty() || p.isEmpty()) { toast("暱稱、帳號及密碼不可留空"); return; }
            if (old == null) accounts.add(new Account(UUID.randomUUID().toString(), n, e, p, note.getText().toString().trim(), false));
            else { old.name = n; old.email = e; old.password = p; old.note = note.getText().toString().trim(); }
            saveAccounts(); renderAccounts(); dialog.dismiss();
        }));
        dialog.show();
    }

    private EditText input(String hint, boolean password) {
        EditText e = new EditText(this); e.setHint(hint); e.setSingleLine(true); e.setTextSize(14); e.setPadding(dp(12), dp(7), dp(12), dp(7));
        e.setBackground(shape(INPUT_BG, 12, STROKE)); e.setTextColor(INK); e.setHintTextColor(MUTED);
        e.setInputType(password ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD : InputType.TYPE_CLASS_TEXT);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(48)); p.topMargin = dp(7); e.setLayoutParams(p); return e;
    }

    private void copyPassword(Account a) {
        ClipboardManager cm = (ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("NanUma password", a.password));
        boolean autoClear = settings().getBoolean(KEY_AUTO_CLEAR_CLIP, true);
        clipHandler.removeCallbacksAndMessages(null);
        if (autoClear) {
            clipHandler.postDelayed(() -> {
                try { cm.setPrimaryClip(ClipData.newPlainText("", "")); } catch (Exception ignored) {}
            }, 30_000L);
        }
        toast("已複製「" + a.name + "」的密碼。請切回遊戲密碼欄位貼上" + (autoClear ? "；30 秒後會自動清除剪貼簿。" : "；使用後請避免讓剪貼簿長時間保留密碼。"));
    }

    private void confirmDelete(Account a) {
        new AlertDialog.Builder(this).setTitle("刪除帳號？").setMessage("確定刪除「" + a.name + "」及其本機保存的登入資料？")
            .setNegativeButton("取消", null).setPositiveButton("刪除", (d, w) -> {
                accounts.remove(a); if (selectedId.equals(a.id)) selectedId = ""; saveAccounts(); renderAccounts();
            }).show();
    }

    private void launchGame() {
        Intent intent = getPackageManager().getLaunchIntentForPackage(GAME_PACKAGE);
        if (intent == null) { toast("找不到台服賽馬娘。請確認遊戲已安裝。套件名稱可能因版本而異。"); return; }
        try { startActivity(intent); } catch (Exception e) { toast("無法啟動遊戲：" + e.getMessage()); }
    }

    private void showSettings() {
        LinearLayout form = column(); form.setPadding(dp(18), dp(8), dp(18), 0);
        form.addView(label("外觀主題", 13, PURPLE, true));
        RadioGroup themeGroup = new RadioGroup(this);
        final String[] themeValues = {"system", "light", "dark"};
        String[] themeLabels = {"跟隨系統", "淺色", "深色"};
        final String currentTheme = settings().getString(KEY_THEME_MODE, "system");
        for (int i = 0; i < themeLabels.length; i++) {
            RadioButton rb = new RadioButton(this); rb.setText(themeLabels[i]); rb.setTextSize(14);
            rb.setId(100 + i); rb.setPadding(dp(4), dp(6), dp(4), dp(6));
            themeGroup.addView(rb);
            if (themeValues[i].equals(currentTheme)) themeGroup.check(rb.getId());
        }
        form.addView(themeGroup);
        TextView armTitle = label("自動填入有效時間", 13, PURPLE, true);
        LinearLayout.LayoutParams atp = new LinearLayout.LayoutParams(-1, -2); atp.topMargin = dp(14); form.addView(armTitle, atp);
        RadioGroup armGroup = new RadioGroup(this);
        final long[] armValues = {60_000L, 120_000L, 300_000L};
        String[] armLabels = {"1 分鐘", "2 分鐘", "5 分鐘"};
        long currentArm = armWindowMs();
        for (int i = 0; i < armLabels.length; i++) {
            RadioButton rb = new RadioButton(this); rb.setText(armLabels[i]); rb.setTextSize(14);
            rb.setId(200 + i); rb.setPadding(dp(4), dp(6), dp(4), dp(6));
            armGroup.addView(rb);
            if (armValues[i] == currentArm) armGroup.check(rb.getId());
        }
        form.addView(armGroup);
        CheckBox clearBox = new CheckBox(this);
        clearBox.setText("複製密碼後 30 秒自動清除剪貼簿"); clearBox.setTextSize(14);
        clearBox.setChecked(settings().getBoolean(KEY_AUTO_CLEAR_CLIP, true));
        LinearLayout.LayoutParams cbp = new LinearLayout.LayoutParams(-1, -2); cbp.topMargin = dp(14); form.addView(clearBox, cbp);
        new AlertDialog.Builder(this).setTitle("設定").setView(form)
            .setNegativeButton("取消", null)
            .setPositiveButton("保存", (d, w) -> {
                int tIdx = themeGroup.getCheckedRadioButtonId() - 100;
                int aIdx = armGroup.getCheckedRadioButtonId() - 200;
                SharedPreferences.Editor ed = settings().edit();
                boolean themeChanged = false;
                if (tIdx >= 0 && tIdx < themeValues.length) { ed.putString(KEY_THEME_MODE, themeValues[tIdx]); themeChanged = !themeValues[tIdx].equals(currentTheme); }
                if (aIdx >= 0 && aIdx < armValues.length) ed.putLong(KEY_ARM_WINDOW_MS, armValues[aIdx]);
                ed.putBoolean(KEY_AUTO_CLEAR_CLIP, clearBox.isChecked());
                ed.apply();
                toast("設定已保存");
                if (themeChanged) recreate(); else buildScreen();
            }).show();
    }

    private void toast(String message) { Toast.makeText(this, message, Toast.LENGTH_LONG).show(); }
}
