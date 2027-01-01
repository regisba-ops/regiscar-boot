package com.regiscar.boot;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.provider.Settings;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Detects the Android head-unit platform (NWD/K4811, FYT/SYU, Topway TS10/TS18,
 * XYAuto/AC8227L, MTC/PX5/PX6, Allwinner T3/T5/K2501, or Generic Android) and provides
 * platform-specific instructions and direct intents for switching the default launcher / theme.
 */
public class HeadUnitPlatformDetector {

    public static final String ID_NWD = "NWD";
    public static final String ID_FYT = "FYT";
    public static final String ID_TOPWAY = "TOPWAY";
    public static final String ID_XYAUTO = "XYAUTO";
    public static final String ID_MTC = "MTC";
    public static final String ID_ALLWINNER = "ALLWINNER";
    public static final String ID_GENERIC = "GENERIC";

    public static class PlatformInfo {
        public final String id;
        public final String displayName;
        public final String shortName;
        public final String detectedSignature;
        public final String summaryHeadline;
        public final String[] stepsToSetRegisCar;
        public final String[] stepsToRestoreOem;
        public final String[] oemSettingsPackages;

        public PlatformInfo(String id, String displayName, String shortName,
                            String detectedSignature, String summaryHeadline,
                            String[] stepsToSetRegisCar, String[] stepsToRestoreOem,
                            String[] oemSettingsPackages) {
            this.id = id;
            this.displayName = displayName;
            this.shortName = shortName;
            this.detectedSignature = detectedSignature;
            this.summaryHeadline = summaryHeadline;
            this.stepsToSetRegisCar = stepsToSetRegisCar;
            this.stepsToRestoreOem = stepsToRestoreOem;
            this.oemSettingsPackages = oemSettingsPackages;
        }
    }

    public static class LauncherEntry {
        public String label;
        public String packageName;
        public String activityName;
        public boolean isCurrentDefault;
        public boolean isRegisCar;
        public boolean isLikelyOem;
    }

    public static PlatformInfo detect(Context ctx) {
        PackageManager pm = ctx.getPackageManager();
        String manu = safeLower(Build.MANUFACTURER);
        String model = safeLower(Build.MODEL);
        String board = safeLower(Build.BOARD);
        String hw = safeLower(Build.HARDWARE);
        String dev = safeLower(Build.DEVICE);
        String brand = safeLower(Build.BRAND);
        String allBuild = manu + " " + model + " " + board + " " + hw + " " + dev + " " + brand;

        // 1. NWD / K4811 / Lelong / Multi / Kronos
        String nwdPkg = firstInstalled(pm,
                "com.nwd.settings", "com.nwd.android.settings", "com.nwd.carsettings",
                "com.nwd.radio", "com.nwd.launcher", "com.ivicar.avm", "com.nwd.mcu");
        String nwdProp = getSysProp("ro.nwd.version");
        if (nwdPkg != null || !nwdProp.isEmpty() || allBuild.contains("k4811") || allBuild.contains("nwd") || allBuild.contains("lelong")) {
            String sig = nwdPkg != null ? nwdPkg : (!nwdProp.isEmpty() ? "ro.nwd=" + nwdProp : Build.MODEL);
            return new PlatformInfo(
                    ID_NWD,
                    "NWD / K4811 (Lelong / Multi / Kronos)",
                    "NWD",
                    sig,
                    "Sua central é NWD: em Config. Padrão > Tema padrão, escolha o tema desejado",
                    new String[]{
                            "1. Toque em \"Abrir configurações da central\" abaixo.",
                            "2. Entre em Configs. gerais (ou Configuração do veículo) > Config. Padrão.",
                            "3. Toque em \"Tema padrão\" (normalmente \"Tema do sistema\") e escolha \"RegisCar Launcher\".",
                            "4. Desligue e ligue a central para conferir se abre sozinha."
                    },
                    new String[]{
                            "1. Toque em \"Abrir configurações da central\" abaixo.",
                            "2. Entre em Configs. gerais > Config. Padrão > Tema padrão.",
                            "3. Selecione \"Tema do sistema\" (ou o Launcher original de fábrica).",
                            "4. Você também pode abrir o Launcher original imediatamente na lista abaixo."
                    },
                    new String[]{"com.nwd.settings", "com.nwd.android.settings", "com.nwd.carsettings"}
            );
        }

        // 2. FYT / SYU / UIS7862 / UIS8581 / UIS7870 / Mekede / Teyes / Navifly / Joying
        String fytPkg = firstInstalled(pm,
                "com.syu.ms", "com.syu.settings", "com.syu.car", "com.syu.radio", "com.fyt.launcher");
        String fytProp = getSysProp("ro.build.fytmanufacturer");
        if (fytPkg != null || !fytProp.isEmpty()
                || allBuild.contains("uis7862") || allBuild.contains("uis8581")
                || allBuild.contains("uis7870") || allBuild.contains("ums512") || allBuild.contains("fyt")) {
            String sig = fytPkg != null ? fytPkg : (!fytProp.isEmpty() ? "fyt=" + fytProp : Build.HARDWARE);
            return new PlatformInfo(
                    ID_FYT,
                    "FYT / SYU (UIS7862 / UIS8581 / Teyes / Mekede / Joying)",
                    "FYT / SYU",
                    sig,
                    "Sua central é FYT/SYU: defina o App de Início no Seletor do Android ou Config. do Carro",
                    new String[]{
                            "1. Toque em \"Seletor do Android\" abaixo e escolha \"RegisCar Launcher\" > Definir como padrão.",
                            "2. Se voltar ao tema original após reiniciar, toque em \"Abrir configurações da central\".",
                            "3. Vá em Configurações > Geral / Aplicativos padrão > App de início e selecione \"RegisCar Launcher\"."
                    },
                    new String[]{
                            "1. Toque em \"Seletor do Android\" e escolha o Launcher original (ex.: Launcher3 / SYU Launcher).",
                            "2. Se necessário, abra \"Configurações da central\" > Aplicativos padrão > App de início."
                    },
                    new String[]{"com.syu.settings", "com.syu.car", "com.syu.carset"}
            );
        }

        // 3. Topway / TS10 / TS18 / TS7 / TS9
        String twPkg = firstInstalled(pm,
                "com.ts.MainUI", "com.forfan.carsetting", "com.ts.carsetting", "com.tw.carinf", "com.topway.settings");
        if (twPkg != null || allBuild.contains("ts10") || allBuild.contains("ts18") || allBuild.contains("topway")) {
            String sig = twPkg != null ? twPkg : Build.MODEL;
            return new PlatformInfo(
                    ID_TOPWAY,
                    "Topway (TS10 / TS18 / TS7 / TS9)",
                    "Topway TS",
                    sig,
                    "Sua central é Topway (TS10/TS18): escolha a tela inicial em Car Settings ou Seletor do Android",
                    new String[]{
                            "1. Toque em \"Seletor do Android\" abaixo e escolha \"RegisCar Launcher\".",
                            "2. Se a Topway resetar no boot, abra \"Configurações da central\" (Car Settings).",
                            "3. Entre em Geral / Tema / Aplicativos Padrão > Launcher e selecione \"RegisCar Launcher\"."
                    },
                    new String[]{
                            "1. Toque em \"Seletor do Android\" e escolha o Launcher de fábrica Topway.",
                            "2. Ou abra \"Configurações da central\" > Geral > Tema / Launcher padrão."
                    },
                    new String[]{"com.forfan.carsetting", "com.ts.carsetting", "com.tw.carinf", "com.topway.settings"}
            );
        }

        // 4. XYAuto / AC8227L / YT9216 / 8259 / Jancar / Podofo
        String xyPkg = firstInstalled(pm,
                "com.xyauto.carsetting", "com.xyauto.settings", "com.xyauto.radio", "com.jancar.settings", "com.atc.carsetting");
        if (xyPkg != null || allBuild.contains("ac8227") || allBuild.contains("ac8257")
                || allBuild.contains("yt9216") || allBuild.contains("yt9213") || allBuild.contains("xyauto")) {
            String sig = xyPkg != null ? xyPkg : Build.HARDWARE;
            return new PlatformInfo(
                    ID_XYAUTO,
                    "XYAuto / AutoChips (AC8227L / YT9216 / 8259)",
                    "XYAuto",
                    sig,
                    "Sua central é XYAuto: escolha o App de Início no Seletor do Android ou Config. do Carro",
                    new String[]{
                            "1. Toque em \"Seletor do Android\" abaixo e selecione \"RegisCar Launcher\" > Sempre.",
                            "2. Caso volte ao original ao religar, toque em \"Abrir configurações da central\".",
                            "3. Procure por Configurações do Carro > Aplicativos Padrão > App de Início."
                    },
                    new String[]{
                            "1. Toque em \"Seletor do Android\" e selecione o Launcher original XYAuto.",
                            "2. Ou toque no Launcher original na lista abaixo para abrir imediatamente."
                    },
                    new String[]{"com.xyauto.carsetting", "com.xyauto.settings", "com.jancar.settings", "com.atc.carsetting"}
            );
        }

        // 5. MTC / Microntek / HCT / PX5 / PX6 / PX30
        String mtcPkg = firstInstalled(pm,
                "com.microntek.radio", "com.microntek.carsettings", "android.microntek.service", "com.hct.carsettings");
        if (mtcPkg != null || allBuild.contains("px5") || allBuild.contains("px6") || allBuild.contains("px30") || allBuild.contains("mtc")) {
            String sig = mtcPkg != null ? mtcPkg : Build.MODEL;
            return new PlatformInfo(
                    ID_MTC,
                    "MTC / Microntek / HCT (PX5 / PX6 / PX30)",
                    "MTC / PX",
                    sig,
                    "Sua central é MTC/Microntek: use o Seletor do Android para definir o App de Início",
                    new String[]{
                            "1. Toque em \"Seletor do Android\" abaixo e escolha \"RegisCar Launcher\".",
                            "2. Confirme em \"Definir como padrão\" (ou \"Sempre\").",
                            "3. Desligue e ligue a chave para confirmar que abre direto."
                    },
                    new String[]{
                            "1. Toque em \"Seletor do Android\" e escolha o Launcher de fábrica (HCT / Launcher).",
                            "2. Ou abra o Launcher de fábrica na lista abaixo."
                    },
                    new String[]{"com.microntek.carsettings", "com.hct.carsettings"}
            );
        }

        // 6. Allwinner T3 / T5 / K2501 / K2001 / Junsun
        String awPkg = firstInstalled(pm,
                "com.tw.settings", "com.junsun.settings", "com.allwinner.settings", "com.carletter.car");
        if (awPkg != null || allBuild.contains("sun8i") || allBuild.contains("sun50i")
                || allBuild.contains("k2501") || allBuild.contains("k2001") || allBuild.contains("t3l")) {
            String sig = awPkg != null ? awPkg : Build.BOARD;
            return new PlatformInfo(
                    ID_ALLWINNER,
                    "Allwinner / Junsun (T3 / T5 / K2501 / K2001)",
                    "Allwinner",
                    sig,
                    "Sua central é Allwinner/Junsun: defina em Seletor do Android ou Config. da Central",
                    new String[]{
                            "1. Toque em \"Seletor do Android\" abaixo e selecione \"RegisCar Launcher\".",
                            "2. Se necessário, abra \"Configurações da central\" > Apps padrão > Tela inicial."
                    },
                    new String[]{
                            "1. Toque em \"Seletor do Android\" e selecione o tema de fábrica.",
                            "2. Ou abra o Launcher original na lista abaixo."
                    },
                    new String[]{"com.tw.settings", "com.junsun.settings", "com.allwinner.settings"}
            );
        }

        // 7. Generic Android / AOSP
        return new PlatformInfo(
                ID_GENERIC,
                "Android / AOSP Padrão (" + Build.MANUFACTURER + " " + Build.MODEL + ")",
                "Android Padrão",
                Build.MANUFACTURER + " " + Build.MODEL,
                "Central Android padrão: use o Seletor do Android abaixo para trocar a tela inicial",
                new String[]{
                        "1. Toque em \"Seletor do Android\" abaixo.",
                        "2. Escolha \"RegisCar Launcher\" e confirme em \"Definir como padrão\"."
                },
                new String[]{
                        "1. Toque em \"Seletor do Android\" abaixo.",
                        "2. Escolha o Launcher original do sistema e confirme em \"Definir como padrão\"."
                },
                new String[]{}
        );
    }

    public static String getCurrentDefaultHomePackage(Context ctx) {
        try {
            Intent i = new Intent(Intent.ACTION_MAIN);
            i.addCategory(Intent.CATEGORY_HOME);
            ResolveInfo ri = ctx.getPackageManager().resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY);
            if (ri != null && ri.activityInfo != null && ri.activityInfo.packageName != null) {
                return ri.activityInfo.packageName;
            }
        } catch (Throwable ignored) {}
        return "";
    }

    public static List<LauncherEntry> listInstalledLaunchers(Context ctx) {
        List<LauncherEntry> out = new ArrayList<>();
        try {
            PackageManager pm = ctx.getPackageManager();
            String curDef = getCurrentDefaultHomePackage(ctx);
            Intent i = new Intent(Intent.ACTION_MAIN);
            i.addCategory(Intent.CATEGORY_HOME);
            List<ResolveInfo> list = pm.queryIntentActivities(i, PackageManager.MATCH_ALL);
            if (list == null) return out;
            for (ResolveInfo ri : list) {
                if (ri == null || ri.activityInfo == null) continue;
                String pkg = ri.activityInfo.packageName;
                if (pkg == null || pkg.equals("com.android.settings") || pkg.equals("android")) continue;
                LauncherEntry e = new LauncherEntry();
                e.packageName = pkg;
                e.activityName = ri.activityInfo.name;
                CharSequence lbl = ri.loadLabel(pm);
                e.label = (lbl != null && lbl.length() > 0) ? lbl.toString() : pkg;
                e.isCurrentDefault = pkg.equals(curDef);
                e.isRegisCar = pkg.equals("com.regiscar.launcher");
                String pl = pkg.toLowerCase(Locale.US);
                e.isLikelyOem = !e.isRegisCar && (
                        pl.contains("nwd") || pl.contains("syu") || pl.contains("fyt")
                        || pl.contains("topway") || pl.contains("xyauto") || pl.contains("microntek")
                        || pl.contains("launcher3") || pl.contains("carlauncher") || pl.contains("ts.")
                        || pl.contains("forfan") || pl.contains("android.launcher") || pl.contains("quickstep")
                );
                out.add(e);
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static boolean launchHomeActivity(Context ctx, LauncherEntry entry) {
        if (entry == null || entry.packageName == null) return false;
        try {
            Intent i = new Intent(Intent.ACTION_MAIN);
            i.addCategory(Intent.CATEGORY_HOME);
            if (entry.activityName != null && !entry.activityName.isEmpty()) {
                i.setComponent(new ComponentName(entry.packageName, entry.activityName));
            } else {
                i.setPackage(entry.packageName);
            }
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            ctx.startActivity(i);
            return true;
        } catch (Throwable ignored) {}
        try {
            Intent li = ctx.getPackageManager().getLaunchIntentForPackage(entry.packageName);
            if (li != null) {
                li.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(li);
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    /**
     * Opens the native Android Home App Chooser (RoleManager.ROLE_HOME on API 29+ or ACTION_HOME_SETTINGS).
     */
    public static boolean openAndroidHomeChooser(Activity act, int requestCode) {
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                RoleManager rm = (RoleManager) act.getSystemService(Context.ROLE_SERVICE);
                if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME)) {
                    Intent intent = rm.createRequestRoleIntent(RoleManager.ROLE_HOME);
                    act.startActivityForResult(intent, requestCode);
                    return true;
                }
            } catch (Throwable ignored) {}
        }
        try {
            Intent i = new Intent(Settings.ACTION_HOME_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            act.startActivity(i);
            return true;
        } catch (Throwable ignored) {}
        try {
            Intent i = new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            act.startActivity(i);
            return true;
        } catch (Throwable ignored) {}
        try {
            Intent i = new Intent(Settings.ACTION_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            act.startActivity(i);
            return true;
        } catch (Throwable ignored) {}
        return false;
    }

    /**
     * Opens the detected head unit's OEM Car Settings app (where NWD "Tema padrão", FYT, Topway, etc. live).
     * Falls back to Android Home Settings / System Settings if no OEM settings app is installed.
     */
    public static boolean openHeadUnitCarSettings(Context ctx, PlatformInfo info) {
        PackageManager pm = ctx.getPackageManager();
        if (info != null && info.oemSettingsPackages != null) {
            for (String pkg : info.oemSettingsPackages) {
                try {
                    Intent li = pm.getLaunchIntentForPackage(pkg);
                    if (li != null) {
                        li.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        ctx.startActivity(li);
                        return true;
                    }
                } catch (Throwable ignored) {}
            }
        }
        // Fallback: try common head-unit settings packages even if platform was generic
        String[] extraFallbacks = new String[]{
                "com.nwd.settings", "com.nwd.android.settings", "com.syu.settings",
                "com.forfan.carsetting", "com.xyauto.carsetting", "com.tw.settings"
        };
        for (String pkg : extraFallbacks) {
            try {
                Intent li = pm.getLaunchIntentForPackage(pkg);
                if (li != null) {
                    li.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    ctx.startActivity(li);
                    return true;
                }
            } catch (Throwable ignored) {}
        }
        // Final fallback: Android Home Settings / System Settings
        try {
            Intent i = new Intent(Settings.ACTION_HOME_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
            return true;
        } catch (Throwable ignored) {}
        try {
            Intent i = new Intent(Settings.ACTION_SETTINGS);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
            return true;
        } catch (Throwable ignored) {}
        return false;
    }

    private static String firstInstalled(PackageManager pm, String... pkgs) {
        for (String p : pkgs) {
            try {
                pm.getPackageInfo(p, 0);
                return p;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    public static final String NWD_LAUNCHER_PROP = "persist.nwd.launcher.default";
    public static final String NWD_FACTORY_LAUNCHER_PKG = "com.android.launcher";
    public static final String REGISCAR_LAUNCHER_PKG = "com.regiscar.launcher";

    public static class SetPropResult {
        public boolean success;
        public String currentValue;
        public String detail;
    }

    public static String getNwdDefaultLauncherProp() {
        String v = getSysProp(NWD_LAUNCHER_PROP);
        if (!v.isEmpty()) return v;
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"getprop", NWD_LAUNCHER_PROP});
            java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()));
            String line = br.readLine();
            br.close();
            p.waitFor();
            return line != null ? line.trim() : "";
        } catch (Throwable ignored) {}
        return "";
    }

    public static SetPropResult applyNwdDefaultLauncherProp(String targetPkg) {
        SetPropResult res = new SetPropResult();
        String safePkg = targetPkg == null ? "" : targetPkg.trim();
        if (safePkg.isEmpty() || safePkg.contains(" ") || safePkg.contains(";")) {
            res.success = false;
            res.detail = "Package name inválido.";
            res.currentValue = getNwdDefaultLauncherProp();
            return res;
        }
        StringBuilder errLog = new StringBuilder();
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"setprop", NWD_LAUNCHER_PROP, safePkg});
            java.io.BufferedReader eb = new java.io.BufferedReader(new java.io.InputStreamReader(p.getErrorStream()));
            String ln;
            while ((ln = eb.readLine()) != null) {
                if (errLog.length() > 0) errLog.append(" ");
                errLog.append(ln);
            }
            eb.close();
            p.waitFor();
        } catch (Throwable t) {
            errLog.append(t.getMessage());
        }
        String after = getNwdDefaultLauncherProp();
        if (!safePkg.equals(after)) {
            try {
                Class<?> sp = Class.forName("android.os.SystemProperties");
                Method m = sp.getMethod("set", String.class, String.class);
                m.invoke(null, NWD_LAUNCHER_PROP, safePkg);
                after = getNwdDefaultLauncherProp();
            } catch (Throwable ignored) {}
        }
        res.currentValue = after;
        res.success = safePkg.equals(after);
        res.detail = res.success
                ? "Propriedade " + NWD_LAUNCHER_PROP + " definida para " + safePkg + "!"
                : ("Não foi possível gravar diretamente (" + (errLog.length() > 0 ? errLog.toString() : "restrição SELinux/firmware") + ").");
        return res;
    }

    private static String getSysProp(String key) {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            Method m = sp.getMethod("get", String.class, String.class);
            Object v = m.invoke(null, key, "");
            return v != null ? v.toString().trim() : "";
        } catch (Throwable ignored) {}
        return "";
    }

    private static String safeLower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.US);
    }
}
