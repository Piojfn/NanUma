package com.nanuma.switcher;

import android.app.assist.AssistStructure;
import android.os.CancellationSignal;
import android.service.autofill.AutofillService;
import android.service.autofill.Dataset;
import android.service.autofill.FillCallback;
import android.service.autofill.FillContext;
import android.service.autofill.FillRequest;
import android.service.autofill.FillResponse;
import android.service.autofill.SaveCallback;
import android.service.autofill.SaveRequest;
import android.view.View;
import android.view.autofill.AutofillId;
import android.view.autofill.AutofillValue;
import android.text.InputType;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Uses Android's official Autofill API. The target app must expose compatible
 * autofill fields; NanUma cannot force-fill private/custom game login widgets.
 */
public class NanUmaAutofillService extends AutofillService {
    @Override
    public void onFillRequest(FillRequest request, CancellationSignal cancellationSignal, FillCallback callback) {
        try {
            List<FillContext> contexts = request.getFillContexts();
            if (contexts == null || contexts.isEmpty()) { callback.onSuccess(null); return; }
            AssistStructure structure = contexts.get(contexts.size() - 1).getStructure();
            List<AutofillId> userIds = new ArrayList<>();
            List<AutofillId> passwordIds = new ArrayList<>();
            for (int i = 0; i < structure.getWindowNodeCount(); i++) {
                findFields(structure.getWindowNodeAt(i).getRootViewNode(), userIds, passwordIds);
            }
            if (userIds.isEmpty() && passwordIds.isEmpty()) { callback.onSuccess(null); return; }

            List<Account> accounts = SecureStore.load(this);
            if (accounts.isEmpty()) { callback.onSuccess(null); return; }
            FillResponse.Builder response = new FillResponse.Builder();
            for (Account account : accounts) {
                RemoteViews presentation = new RemoteViews(getPackageName(), R.layout.autofill_item);
                presentation.setTextViewText(R.id.autofill_title, "🐎 " + account.name + " · " + account.email);
                Dataset.Builder dataset = new Dataset.Builder(presentation);
                for (AutofillId id : userIds) {
                    dataset.setValue(id, AutofillValue.forText(account.email), presentation);
                }
                for (AutofillId id : passwordIds) {
                    dataset.setValue(id, AutofillValue.forText(account.password), presentation);
                }
                response.addDataset(dataset.build());
            }
            callback.onSuccess(response.build());
        } catch (Exception e) {
            callback.onFailure("NanUma 無法讀取加密帳號庫");
        }
    }

    private void findFields(AssistStructure.ViewNode node, List<AutofillId> users, List<AutofillId> passwords) {
        if (node == null) return;
        AutofillId id = node.getAutofillId();
        if (id != null) {
            String hints = join(node.getAutofillHints());
            String hint = lower(node.getHint());
            String idName = lower(node.getIdEntry());
            String className = lower(node.getClassName());
            int inputType = node.getInputType();

            boolean password = hints.contains("password") || hint.contains("password") || hint.contains("密碼")
                    || idName.contains("password") || idName.contains("passwd")
                    || isPasswordInput(inputType);
            boolean username = hints.contains("username") || hints.contains("email")
                    || hint.contains("username") || hint.contains("email") || hint.contains("帳號")
                    || hint.contains("信箱") || hint.contains("電子郵件")
                    || idName.contains("username") || idName.contains("email") || idName.contains("account")
                    || isEmailInput(inputType);

            // Only classify text-editable nodes to avoid filling labels/buttons.
            boolean editable = className.contains("edittext") || node.getAutofillType() == View.AUTOFILL_TYPE_TEXT;
            if (editable && password && !passwords.contains(id)) passwords.add(id);
            else if (editable && username && !users.contains(id)) users.add(id);
        }
        for (int i = 0; i < node.getChildCount(); i++) findFields(node.getChildAt(i), users, passwords);
    }

    private boolean isPasswordInput(int type) {
        int variation = type & InputType.TYPE_MASK_VARIATION;
        return (type & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT
                && (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)
                || (type & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER
                && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
    }

    private boolean isEmailInput(int type) {
        return (type & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT
                && (type & InputType.TYPE_MASK_VARIATION) == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS;
    }

    private String join(String[] values) {
        if (values == null) return "";
        StringBuilder out = new StringBuilder();
        for (String value : values) out.append(value).append(' ');
        return out.toString().toLowerCase(Locale.ROOT);
    }

    private String lower(CharSequence value) {
        return value == null ? "" : value.toString().toLowerCase(Locale.ROOT);
    }

    @Override public void onSaveRequest(SaveRequest request, SaveCallback callback) {
        callback.onSuccess();
    }
}
