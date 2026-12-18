import { findByProps } from "@webpack";

export type LocaleCode =
    | "en"
    | "ru"
    | "es"
    | "de"
    | "fr"
    | "it"
    | "ja"
    | "ko"
    | "zh-CN"
    | "zh-TW"
    | "hi"
    | "ar"
    | "pt";

export type LocaleKey =
    | "now"
    | "style_t"
    | "style_T"
    | "style_d"
    | "style_D"
    | "style_f"
    | "style_F"
    | "style_R"
    | "copied"
    | "inserted";

type Dictionary = Record<LocaleKey, string>;

const TRANSLATIONS: Record<LocaleCode, Dictionary> = {
    en: {
        now: "now",
        style_t: "Time",
        style_T: "Time with seconds",
        style_d: "Date",
        style_D: "Long date",
        style_f: "Date + time",
        style_F: "Full date + time",
        style_R: "Relative",
        copied: "Copied: {ts}",
        inserted: "Inserted: {ts}",
    },
    ru: {
        now: "сейчас",
        style_t: "Время",
        style_T: "Время с секундами",
        style_d: "Дата",
        style_D: "Дата полностью",
        style_f: "Дата + время",
        style_F: "Полная дата + время",
        style_R: "Относительно",
        copied: "Скопировано: {ts}",
        inserted: "Вставлено: {ts}",
    },
    es: {
        now: "ahora",
        style_t: "Hora",
        style_T: "Hora con segundos",
        style_d: "Fecha",
        style_D: "Fecha larga",
        style_f: "Fecha y hora",
        style_F: "Fecha y hora completas",
        style_R: "Relativo",
        copied: "Copiado: {ts}",
        inserted: "Insertado: {ts}",
    },
    de: {
        now: "jetzt",
        style_t: "Uhrzeit",
        style_T: "Uhrzeit mit Sekunden",
        style_d: "Datum",
        style_D: "Vollständiges Datum",
        style_f: "Datum + Uhrzeit",
        style_F: "Vollständiges Datum + Uhrzeit",
        style_R: "Relativ",
        copied: "Kopiert: {ts}",
        inserted: "Eingefügt: {ts}",
    },
    fr: {
        now: "maintenant",
        style_t: "Heure",
        style_T: "Heure avec secondes",
        style_d: "Date",
        style_D: "Date complète",
        style_f: "Date + heure",
        style_F: "Date et heure complètes",
        style_R: "Relatif",
        copied: "Copié : {ts}",
        inserted: "Inséré : {ts}",
    },
    it: {
        now: "ora",
        style_t: "Ora",
        style_T: "Ora con secondi",
        style_d: "Data",
        style_D: "Data completa",
        style_f: "Data + ora",
        style_F: "Data e ora complete",
        style_R: "Relativo",
        copied: "Copiato: {ts}",
        inserted: "Inserito: {ts}",
    },
    ja: {
        now: "今",
        style_t: "時刻",
        style_T: "秒付き時刻",
        style_d: "日付",
        style_D: "完全な日付",
        style_f: "日付 + 時刻",
        style_F: "完全な日付 + 時刻",
        style_R: "相対",
        copied: "コピーしました: {ts}",
        inserted: "挿入しました: {ts}",
    },
    ko: {
        now: "지금",
        style_t: "시간",
        style_T: "초 포함 시간",
        style_d: "날짜",
        style_D: "전체 날짜",
        style_f: "날짜 + 시간",
        style_F: "전체 날짜 + 시간",
        style_R: "상대 시간",
        copied: "복사됨: {ts}",
        inserted: "삽입됨: {ts}",
    },
    "zh-CN": {
        now: "现在",
        style_t: "时间",
        style_T: "带秒时间",
        style_d: "日期",
        style_D: "完整日期",
        style_f: "日期 + 时间",
        style_F: "完整日期 + 时间",
        style_R: "相对时间",
        copied: "已复制：{ts}",
        inserted: "已插入：{ts}",
    },
    "zh-TW": {
        now: "現在",
        style_t: "時間",
        style_T: "含秒數時間",
        style_d: "日期",
        style_D: "完整日期",
        style_f: "日期 + 時間",
        style_F: "完整日期 + 時間",
        style_R: "相對時間",
        copied: "已複製：{ts}",
        inserted: "已插入：{ts}",
    },
    hi: {
        now: "अभी",
        style_t: "समय",
        style_T: "सेकंड सहित समय",
        style_d: "तारीख़",
        style_D: "पूरी तारीख़",
        style_f: "तारीख़ + समय",
        style_F: "पूरी तारीख़ + समय",
        style_R: "सापेक्ष",
        copied: "कॉपी किया गया: {ts}",
        inserted: "सम्मिलित किया गया: {ts}",
    },
    ar: {
        now: "الآن",
        style_t: "الوقت",
        style_T: "الوقت مع الثواني",
        style_d: "التاريخ",
        style_D: "التاريخ الكامل",
        style_f: "التاريخ + الوقت",
        style_F: "التاريخ والوقت الكاملان",
        style_R: "نسبي",
        copied: "تم النسخ: {ts}",
        inserted: "تم الإدراج: {ts}",
    },
    pt: {
        now: "agora",
        style_t: "Hora",
        style_T: "Hora com segundos",
        style_d: "Data",
        style_D: "Data completa",
        style_f: "Data + hora",
        style_F: "Data e hora completas",
        style_R: "Relativo",
        copied: "Copiado: {ts}",
        inserted: "Inserido: {ts}",
    },
};

const INTL_LOCALES: Record<LocaleCode, string> = {
    en: "en-US",
    ru: "ru-RU",
    es: "es-ES",
    de: "de-DE",
    fr: "fr-FR",
    it: "it-IT",
    ja: "ja-JP",
    ko: "ko-KR",
    "zh-CN": "zh-CN",
    "zh-TW": "zh-TW",
    hi: "hi-IN",
    ar: "ar",
    pt: "pt-BR",
};

export function normalizeLocale(raw?: string | null): LocaleCode {
    const value = (raw || "").trim();
    if (!value) return "en";

    const lower = value.toLowerCase().replace("_", "-");

    if (lower.startsWith("zh")) {
        if (
            lower.includes("tw") ||
            lower.includes("hk") ||
            lower.includes("mo") ||
            lower.includes("hant")
        ) {
            return "zh-TW";
        }
        return "zh-CN";
    }

    if (lower.startsWith("pt")) return "pt";
    if (lower.startsWith("es")) return "es";
    if (lower.startsWith("de")) return "de";
    if (lower.startsWith("fr")) return "fr";
    if (lower.startsWith("it")) return "it";
    if (lower.startsWith("ja")) return "ja";
    if (lower.startsWith("ko")) return "ko";
    if (lower.startsWith("hi")) return "hi";
    if (lower.startsWith("ar")) return "ar";
    if (lower.startsWith("ru")) return "ru";
    if (lower.startsWith("en")) return "en";

    return "en";
}

export function getDiscordLocale(): LocaleCode {
    try {
        const localeStore =
            findByProps("getLocale", "locale") ??
            findByProps("getLocale");

        const raw =
            localeStore?.locale ??
            localeStore?.getLocale?.() ??
            window.localStorage.getItem("locale") ??
            document.documentElement.lang ??
            navigator.language;

        return normalizeLocale(raw);
    } catch {
        return normalizeLocale(navigator.language);
    }
}

export function toIntlLocale(locale: LocaleCode): string {
    return INTL_LOCALES[locale] ?? "en-US";
}

export function t(
    locale: LocaleCode,
    key: LocaleKey,
    params?: Record<string, string>
): string {
    let text = TRANSLATIONS[locale]?.[key] ?? TRANSLATIONS.en[key] ?? key;
    if (params) {
        for (const [k, v] of Object.entries(params)) {
            text = text.replaceAll(`{${k}}`, v);
        }
    }
    return text;
}