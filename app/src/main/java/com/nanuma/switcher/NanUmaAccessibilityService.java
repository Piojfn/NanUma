package com.nanuma.switcher;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * One-shot, user-armed credential helper. It only inspects the Taiwan Uma Musume
 * package, requires both login fields to be present, fills them, and never submits.
 */
public class NanUmaAccessibilityService extends AccessibilityService {
    public static final String PREFS = "nanuma_accessibility";
    public static final String KEY_ACCOUNT_ID = "pending_account_id";
    public static final String KEY_ARMED_AT = "armed_at";
    private long armWindowMs() {
        try { return getSharedPreferences(MainActivity.SETTINGS_PREFS, MODE_PRIVATE).getLong(MainActivity.KEY_ARM_WINDOW_MS, 120_000L); }
        catch (Exception e) { return 120_000L; }
    }
    private boolean filling = false;

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        if (!MainActivity.GAME_PACKAGE.contentEquals(event.getPackageName())) return;
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                && event.getEventType() != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
                && event.getEventType() != AccessibilityEvent.TYPE_VIEW_FOCUSED) return;
        if (filling) return;

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String accountId = prefs.getString(KEY_ACCOUNT_ID, "");
        long armedAt = prefs.getLong(KEY_ARMED_AT, 0L);
        if (accountId.isEmpty()) return;
        if (armedAt == 0L || System.currentTimeMillis() - armedAt > armWindowMs()) {
            clearPending(prefs);
            return;
        }

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        List<AccessibilityNodeInfo> nodes = new ArrayList<>();
        try {
            if (root.getPackageName() == null || !MainActivity.GAME_PACKAGE.contentEquals(root.getPackageName())) return;
            collect(root, nodes);
            AccessibilityNodeInfo emailNode = null;
            AccessibilityNodeInfo passwordNode = null;
            AccessibilityNodeInfo firstEditable = null;

            for (AccessibilityNodeInfo node : nodes) {
                if (!node.isEditable() || !node.isEnabled()) continue;
                if (firstEditable == null) firstEditable = node;
                if (isPasswordField(node)) {
                    if (passwordNode == null) passwordNode = node;
                } else if (isEmailField(node)) {
                    if (emailNode == null) emailNode = node;
                }
            }
            // Some custom login forms expose no email hint. If a password field is
            // clearly present, use the first preceding editable field as the account field.
            if (emailNode == null && passwordNode != null && firstEditable != passwordNode) {
                emailNode = firstEditable;
            }
            if (emailNode == null || passwordNode == null || emailNode == passwordNode) return;

            Account account = findAccount(accountId);
            if (account == null) {
                clearPending(prefs);
                notifyUser("NanUma 找不到已選帳號，請回 App 重新選擇");
                return;
            }

            filling = true;
            boolean emailOk = setText(emailNode, account.email);
            boolean passwordOk = setText(passwordNode, account.password);
            clearPending(prefs);
            if (emailOk && passwordOk) {
                notifyUser("NanUma 已填入「" + account.name + "」，請檢查後自行按登入");
            } else {
                notifyUser("遊戲欄位拒絕自動填入，請使用 NanUma 的複製功能");
            }
            filling = false;
        } catch (Exception ignored) {
            filling = false;
        } finally {
            for (AccessibilityNodeInfo node : nodes) {
                try { node.recycle(); } catch (Exception ignored) {}
            }
            try { root.recycle(); } catch (Exception ignored) {}
        }
    }

    private void collect(AccessibilityNodeInfo node, List<AccessibilityNodeInfo> out) {
        if (node == null) return;
        out.add(AccessibilityNodeInfo.obtain(node));
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) collect(child, out);
        }
    }

    private boolean isPasswordField(AccessibilityNodeInfo n) {
        String meta = metadata(n);
        return n.isPassword() || meta.contains("password") || meta.contains("passwd")
                || meta.contains("密碼") || meta.contains("密码");
    }

    private boolean isEmailField(AccessibilityNodeInfo n) {
        String meta = metadata(n);
        return meta.contains("email") || meta.contains("e-mail") || meta.contains("account")
                || meta.contains("username") || meta.contains("信箱") || meta.contains("電子郵件")
                || meta.contains("手機號碼") || meta.contains("手機") || meta.contains("帳號")
                || meta.contains("邮箱") || meta.contains("账号");
    }

    private String metadata(AccessibilityNodeInfo n) {
        StringBuilder s = new StringBuilder();
        if (n.getHintText() != null) s.append(n.getHintText()).append(' ');
        if (n.getText() != null) s.append(n.getText()).append(' ');
        if (n.getContentDescription() != null) s.append(n.getContentDescription()).append(' ');
        if (n.getViewIdResourceName() != null) s.append(n.getViewIdResourceName()).append(' ');
        if (n.getClassName() != null) s.append(n.getClassName()).append(' ');
        return s.toString().toLowerCase(Locale.ROOT);
    }

    private boolean setText(AccessibilityNodeInfo node, String value) {
        Bundle args = new Bundle();
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value);
        return node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
    }

    private Account findAccount(String id) throws Exception {
        for (Account a : SecureStore.load(this)) if (id.equals(a.id)) return a;
        return null;
    }

    private void clearPending(SharedPreferences prefs) {
        prefs.edit().remove(KEY_ACCOUNT_ID).remove(KEY_ARMED_AT).apply();
    }

    private void notifyUser(String message) {
        android.os.Handler h = new android.os.Handler(getMainLooper());
        h.post(() -> Toast.makeText(this, message, Toast.LENGTH_LONG).show());
    }

    @Override public void onInterrupt() { filling = false; }
}
