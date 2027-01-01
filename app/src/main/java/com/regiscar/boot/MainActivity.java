package com.regiscar.boot;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * RegisCar Boot — Utilitário Independente de Resgate e Troca de Tema Padrão da Central.
 * Projetado para ser ultraleve e à prova de falhas: mesmo se alguma launcher travar,
 * basta abrir o RegisCar Boot para voltar ao tema original de fábrica ou escolher outro app de início.
 */
public class MainActivity extends Activity {

    private static final int REQ_HOME_ROLE = 4041;

    private static final int BG_DARK = Color.parseColor("#090E17");
    private static final int CARD_BG = Color.parseColor("#111A2B");
    private static final int CARD_STROKE = Color.parseColor("#243656");
    private static final int ACCENT_CYAN = Color.parseColor("#00D2FF");
    private static final int ACCENT_GREEN = Color.parseColor("#2EE59D");
    private static final int ACCENT_AMBER = Color.parseColor("#F59E0B");
    private static final int TEXT_PRIMARY = Color.parseColor("#F1F5F9");
    private static final int TEXT_SECONDARY = Color.parseColor("#94A3B8");
    private static final int BTN_DARK = Color.parseColor("#1B2840");

    private HeadUnitPlatformDetector.PlatformInfo platform;
    private LinearLayout contentRoot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        try {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN);
        } catch (Throwable ignored) {}

        platform = HeadUnitPlatformDetector.detect(this);
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        platform = HeadUnitPlatformDetector.detect(this);
        buildUi();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_HOME_ROLE) {
            buildUi();
        }
    }

    private void buildUi() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG_DARK);
        sv.setFillViewport(true);

        contentRoot = new LinearLayout(this);
        contentRoot.setOrientation(LinearLayout.VERTICAL);
        contentRoot.setPadding(dp(20), dp(18), dp(20), dp(24));
        sv.addView(contentRoot);

        // 1. HEADER BAR
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(14), dp(16), dp(14));
        header.setBackground(makeRounded(CARD_BG, ACCENT_GREEN, 16, 2));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.bottomMargin = dp(14);
        header.setLayoutParams(hlp);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(this);
        tvTitle.setText("🛡 REGISCAR BOOT  v" + getAppVersion());
        tvTitle.setTextColor(TEXT_PRIMARY);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        tvTitle.setTypeface(null, Typeface.BOLD);
        titleCol.addView(tvTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText("Resgate de Emergência & Seletor de Tema Padrão da Central Multimídia");
        tvSub.setTextColor(ACCENT_GREEN);
        tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvSub.setPadding(0, dp(3), 0, 0);
        titleCol.addView(tvSub);
        header.addView(titleCol);

        Button btnRefresh = makeBtn("↻ Atualizar", BTN_DARK, TEXT_PRIMARY, 12);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
        rlp.leftMargin = dp(10);
        btnRefresh.setLayoutParams(rlp);
        btnRefresh.setPadding(dp(14), 0, dp(14), 0);
        btnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                platform = HeadUnitPlatformDetector.detect(MainActivity.this);
                buildUi();
                Toast.makeText(MainActivity.this, "Lista de temas atualizada!", Toast.LENGTH_SHORT).show();
            }
        });
        header.addView(btnRefresh);
        contentRoot.addView(header);

        // 2. DETECTED PLATFORM + CURRENT DEFAULT LAUNCHER CARD
        String curDefPkg = HeadUnitPlatformDetector.getCurrentDefaultHomePackage(this);
        String curDefLabel = curDefPkg.isEmpty() ? "Nenhum fixo (Android pergunta)" : curDefPkg;
        List<HeadUnitPlatformDetector.LauncherEntry> launchers = HeadUnitPlatformDetector.listInstalledLaunchers(this);
        for (HeadUnitPlatformDetector.LauncherEntry le : launchers) {
            if (le.packageName.equals(curDefPkg)) {
                curDefLabel = le.label + " (" + le.packageName + ")";
                break;
            }
        }

        LinearLayout infoCard = makeCard();
        TextView tvPlatTitle = new TextView(this);
        tvPlatTitle.setText("⚙ PLATAFORMA DETECTADA: " + platform.displayName);
        tvPlatTitle.setTextColor(ACCENT_CYAN);
        tvPlatTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvPlatTitle.setTypeface(null, Typeface.BOLD);
        infoCard.addView(tvPlatTitle);

        TextView tvCurDef = new TextView(this);
        tvCurDef.setText("Tela inicial padrão atual: " + curDefLabel
                + "\nAndroid " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ") • Assinatura: " + platform.detectedSignature);
        tvCurDef.setTextColor(TEXT_PRIMARY);
        tvCurDef.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvCurDef.setPadding(0, dp(6), 0, dp(10));
        infoCard.addView(tvCurDef);

        // PRIMARY ACTION BUTTONS (BIG DRIVE-SAFE TOUCH TARGETS)
        boolean isWide = getResources().getDisplayMetrics().widthPixels >= dp(640);
        LinearLayout actionsRow = new LinearLayout(this);
        actionsRow.setOrientation(isWide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        LinearLayout.LayoutParams arlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        arlp.bottomMargin = dp(8);
        actionsRow.setLayoutParams(arlp);

        Button btnAndroidChooser = makeBtn("🏠 Seletor do Android\n(Trocar App de Início Padrão)",
                ACCENT_GREEN, Color.parseColor("#06131A"), 14);
        LinearLayout.LayoutParams b1lp = isWide
                ? new LinearLayout.LayoutParams(0, dp(62), 1f)
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(58));
        btnAndroidChooser.setLayoutParams(b1lp);
        btnAndroidChooser.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean ok = HeadUnitPlatformDetector.openAndroidHomeChooser(MainActivity.this, REQ_HOME_ROLE);
                if (!ok) {
                    Toast.makeText(MainActivity.this, "Use o botão Configurações da Central ao lado.", Toast.LENGTH_LONG).show();
                }
            }
        });
        actionsRow.addView(btnAndroidChooser);

        Button btnOemSettings = makeBtn("⚙ Configurações da Central\n(Tema Padrão — " + platform.shortName + ")",
                ACCENT_CYAN, Color.parseColor("#06131A"), 14);
        LinearLayout.LayoutParams b2lp = isWide
                ? new LinearLayout.LayoutParams(0, dp(62), 1f)
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(58));
        if (isWide) b2lp.leftMargin = dp(10); else b2lp.topMargin = dp(10);
        btnOemSettings.setLayoutParams(b2lp);
        btnOemSettings.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                HeadUnitPlatformDetector.openHeadUnitCarSettings(MainActivity.this, platform);
            }
        });
        actionsRow.addView(btnOemSettings);
        infoCard.addView(actionsRow);

        // EXTRA RESCUE ROW: Android Settings + Apps Padrão
        LinearLayout extraRow = new LinearLayout(this);
        extraRow.setOrientation(LinearLayout.HORIZONTAL);
        extraRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button btnAndroidSettings = makeBtn("🔧 Config. Android (Apps Padrão)", BTN_DARK, TEXT_PRIMARY, 12);
        LinearLayout.LayoutParams b3lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        btnAndroidSettings.setLayoutParams(b3lp);
        btnAndroidSettings.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    Intent i = new Intent(Settings.ACTION_HOME_SETTINGS);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Throwable t) {
                    try {
                        Intent i = new Intent(Settings.ACTION_SETTINGS);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                    } catch (Throwable ignored) {}
                }
            }
        });
        extraRow.addView(btnAndroidSettings);

        Button btnManageApps = makeBtn("📦 Gerenciar Apps da Central", BTN_DARK, TEXT_PRIMARY, 12);
        LinearLayout.LayoutParams b4lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        b4lp.leftMargin = dp(10);
        btnManageApps.setLayoutParams(b4lp);
        btnManageApps.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    Intent i = new Intent(Settings.ACTION_APPLICATION_SETTINGS);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Throwable ignored) {}
            }
        });
        extraRow.addView(btnManageApps);
        infoCard.addView(extraRow);

        contentRoot.addView(infoCard);

        // 3. PLATFORM-SPECIFIC STEP-BY-STEP INSTRUCTIONS CARD
        LinearLayout stepsCard = makeCard();
        TextView tvStepsHead = new TextView(this);
        tvStepsHead.setText("📋 COMO VOLTAR PARA O TEMA ORIGINAL NA CENTRAL " + platform.shortName);
        tvStepsHead.setTextColor(ACCENT_AMBER);
        tvStepsHead.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvStepsHead.setTypeface(null, Typeface.BOLD);
        stepsCard.addView(tvStepsHead);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < platform.stepsToRestoreOem.length; i++) {
            if (i > 0) sb.append("\n");
            sb.append(platform.stepsToRestoreOem[i]);
        }
        TextView tvStepsBody = new TextView(this);
        tvStepsBody.setText(sb.toString());
        tvStepsBody.setTextColor(TEXT_SECONDARY);
        tvStepsBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvStepsBody.setPadding(0, dp(6), 0, 0);
        tvStepsBody.setLineSpacing(dp(3), 1f);
        stepsCard.addView(tvStepsBody);
        contentRoot.addView(stepsCard);

        // 3B. NWD DIRECT SYSTEM PROPERTY CARD (setprop persist.nwd.launcher.default — NO ROOT NEEDED!)
        LinearLayout nwdPropCard = makeCard();
        TextView tvNwdHead = new TextView(this);
        tvNwdHead.setText("⚡ MODO DIRETO NWD / K4811 (setprop persist.nwd.launcher.default)");
        tvNwdHead.setTextColor(ACCENT_CYAN);
        tvNwdHead.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvNwdHead.setTypeface(null, Typeface.BOLD);
        nwdPropCard.addView(tvNwdHead);

        String curPropVal = HeadUnitPlatformDetector.getNwdDefaultLauncherProp();
        TextView tvNwdInfo = new TextView(this);
        tvNwdInfo.setText("Valor atual na central: " + (curPropVal.isEmpty() ? "(não definido)" : curPropVal)
                + "\nPara centrais NWD que não exibem a RegisCar na lista de temas: aplica o comando oficial sem root (ou copia para colar no Termux).");
        tvNwdInfo.setTextColor(TEXT_SECONDARY);
        tvNwdInfo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvNwdInfo.setPadding(0, dp(5), 0, dp(10));
        nwdPropCard.addView(tvNwdInfo);

        LinearLayout nwdRow = new LinearLayout(this);
        nwdRow.setOrientation(isWide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        nwdRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button bSetRegisProp = makeBtn("⚡ Definir REGISCAR (setprop)", ACCENT_GREEN, Color.parseColor("#06131A"), 12);
        LinearLayout.LayoutParams np1 = isWide
                ? new LinearLayout.LayoutParams(0, dp(48), 1f)
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        bSetRegisProp.setLayoutParams(np1);
        bSetRegisProp.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                confirmAndRunNwdSetProp(HeadUnitPlatformDetector.REGISCAR_LAUNCHER_PKG, "Definir REGISCAR Launcher no boot NWD");
            }
        });
        nwdRow.addView(bSetRegisProp);

        Button bRestoreProp = makeBtn("🛡 Restaurar Original (com.android.launcher)", ACCENT_AMBER, Color.parseColor("#06131A"), 12);
        LinearLayout.LayoutParams np2 = isWide
                ? new LinearLayout.LayoutParams(0, dp(48), 1f)
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        if (isWide) np2.leftMargin = dp(8); else np2.topMargin = dp(8);
        bRestoreProp.setLayoutParams(np2);
        bRestoreProp.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                confirmAndRunNwdSetProp(HeadUnitPlatformDetector.NWD_FACTORY_LAUNCHER_PKG, "Restaurar Tema Original NWD");
            }
        });
        nwdRow.addView(bRestoreProp);
        nwdPropCard.addView(nwdRow);
        contentRoot.addView(nwdPropCard);

        // 4. INSTALLED LAUNCHERS LIST (1-TAP IMMEDIATE LAUNCH!)
        LinearLayout listCard = makeCard();
        TextView tvListTitle = new TextView(this);
        tvListTitle.setText("🚀 TEMAS / LAUNCHERS INSTALADOS NESTA CENTRAL (" + launchers.size() + ")");
        tvListTitle.setTextColor(ACCENT_GREEN);
        tvListTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvListTitle.setTypeface(null, Typeface.BOLD);
        tvListTitle.setPadding(0, 0, 0, dp(4));
        listCard.addView(tvListTitle);

        TextView tvListHint = new TextView(this);
        tvListHint.setText("Toque em \"Abrir agora\" em qualquer launcher abaixo para sair imediatamente de um tema travado:");
        tvListHint.setTextColor(TEXT_SECONDARY);
        tvListHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvListHint.setPadding(0, 0, 0, dp(10));
        listCard.addView(tvListHint);

        if (launchers.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("Nenhuma tela inicial encontrada.");
            tvEmpty.setTextColor(TEXT_SECONDARY);
            tvEmpty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            listCard.addView(tvEmpty);
        } else {
            for (final HeadUnitPlatformDetector.LauncherEntry le : launchers) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12), dp(10), dp(12), dp(10));
                int stroke = le.isCurrentDefault ? ACCENT_GREEN : (le.isLikelyOem ? ACCENT_AMBER : CARD_STROKE);
                row.setBackground(makeRounded(BG_DARK, stroke, 12, le.isCurrentDefault ? 2 : 1));
                LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp2.bottomMargin = dp(8);
                row.setLayoutParams(rlp2);

                LinearLayout col = new LinearLayout(this);
                col.setOrientation(LinearLayout.VERTICAL);
                col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                String badge = "";
                if (le.isCurrentDefault) badge += "  [PADRÃO ATUAL]";
                if (le.isLikelyOem) badge += "  [TEMA ORIGINAL]";
                if (le.isRegisCar) badge += "  [REGISCAR]";

                TextView tName = new TextView(this);
                tName.setText(le.label + badge);
                tName.setTextColor(le.isCurrentDefault ? ACCENT_GREEN : (le.isLikelyOem ? ACCENT_AMBER : TEXT_PRIMARY));
                tName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                tName.setTypeface(null, Typeface.BOLD);
                col.addView(tName);

                TextView tPkg = new TextView(this);
                tPkg.setText(le.packageName);
                tPkg.setTextColor(TEXT_SECONDARY);
                tPkg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                col.addView(tPkg);
                row.addView(col);

                Button btnOpen = makeBtn("Abrir agora",
                        le.isLikelyOem ? ACCENT_AMBER : (le.isRegisCar ? ACCENT_CYAN : BTN_DARK),
                        (le.isLikelyOem || le.isRegisCar) ? Color.parseColor("#06131A") : TEXT_PRIMARY,
                        12);
                btnOpen.setPadding(dp(14), 0, dp(14), 0);
                LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
                olp.leftMargin = dp(10);
                btnOpen.setLayoutParams(olp);
                btnOpen.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        boolean ok = HeadUnitPlatformDetector.launchHomeActivity(MainActivity.this, le);
                        if (!ok) {
                            Toast.makeText(MainActivity.this, "Não foi possível abrir " + le.label, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                row.addView(btnOpen);
                listCard.addView(row);
            }
        }
        contentRoot.addView(listCard);

        setContentView(sv);
    }

    private void confirmAndRunNwdSetProp(final String targetPkg, String title) {
        final String cmd = "setprop " + HeadUnitPlatformDetector.NWD_LAUNCHER_PROP + " " + targetPkg;
        new android.app.AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage("Comando a executar:\n" + cmd
                        + "\n\nAviso: altera a propriedade padrão de inicialização em centrais NWD/K4811 (sem root). Use por sua conta e risco. Após aplicar, reinicie a central.")
                .setPositiveButton("⚡ Executar Agora", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        HeadUnitPlatformDetector.SetPropResult r = HeadUnitPlatformDetector.applyNwdDefaultLauncherProp(targetPkg);
                        buildUi();
                        if (r.success) {
                            Toast.makeText(MainActivity.this, "✅ " + r.detail + " Reinicie a central!", Toast.LENGTH_LONG).show();
                        } else {
                            copyToClipboard(cmd);
                            new android.app.AlertDialog.Builder(MainActivity.this)
                                    .setTitle("Execução bloqueada pelo firmware")
                                    .setMessage(r.detail + "\n\nO comando exato foi COPIADO para a área de transferência! Abra o Termux e cole:\n\n" + cmd)
                                    .setPositiveButton("OK", null)
                                    .show();
                        }
                    }
                })
                .setNeutralButton("📋 Copiar p/ Termux", new android.content.DialogInterface.OnClickListener() {
                    @Override public void onClick(android.content.DialogInterface d, int w) {
                        copyToClipboard(cmd);
                        Toast.makeText(MainActivity.this, "Comando copiado! Cole no Termux.", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void copyToClipboard(String text) {
        try {
            android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(android.content.ClipData.newPlainText("setprop_nwd", text));
            }
        } catch (Throwable ignored) {}
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(makeRounded(CARD_BG, CARD_STROKE, 14, 1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14);
        card.setLayoutParams(lp);
        return card;
    }

    private Button makeBtn(String text, int bgColor, int txtColor, int sp) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(txtColor);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        b.setTypeface(null, Typeface.BOLD);
        b.setGravity(Gravity.CENTER);
        b.setBackground(makeRounded(bgColor, Color.TRANSPARENT, 12, 0));
        return b;
    }

    private GradientDrawable makeRounded(int fill, int stroke, int radiusDp, int strokeDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0 && stroke != Color.TRANSPARENT) {
            gd.setStroke(dp(strokeDp), stroke);
        }
        return gd;
    }

    private String getAppVersion() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            if (pi != null && pi.versionName != null) return pi.versionName;
        } catch (Throwable ignored) {}
        return "1.0.0";
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
