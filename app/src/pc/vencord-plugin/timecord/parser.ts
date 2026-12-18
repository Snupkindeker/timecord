import { getDiscordLocale, LocaleCode, t, toIntlLocale } from "./locales";

export interface ParsedDateTime {
    unix: number;
    raw: string;
    start: number;
    end: number;
}

const TZ_ALIASES: Record<string, number> = {
    "МСК": 3,
    "MSK": 3,
    "UTC": 0,
    "GMT": 0,
    "EST": -5,
    "PST": -8,
    "CET": 1,
    "CEST": 2,
    "BST": 0,
    "JST": 9,
    "KST": 9,
    "IST": 5.5,
    "AEST": 10,
    "BRT": -3,
};

const DATE_TIME_RE =
    /(?<!\d)(\d{1,2})\.(\d{1,2})\.(\d{2,4})\s+(\d{1,2}):(\d{2})(?::(\d{2}))?(?:\s*(МСК|MSK|UTC|GMT|EST|PST|CET|CEST|BST|JST|KST|IST|AEST|BRT))?(?!\d)/giu;
const TIME_ONLY_RE =
    /(?<![\d:.])(\d{1,2}):(\d{2})(?::(\d{2}))?(?:\s*(МСК|MSK|UTC|GMT|EST|PST|CET|CEST|BST|JST|KST|IST|AEST|BRT))?(?![\d:])/giu;

function localOffsetHours(): number {
    return -new Date().getTimezoneOffset() / 60;
}

function offsetFromAlias(alias?: string): number {
    if (!alias) return localOffsetHours();
    return TZ_ALIASES[alias.toUpperCase()] ?? localOffsetHours();
}

function parseDatePart(y: number, m: number, d: number): [number, number, number] | null {
    if (m < 1 || m > 12 || d < 1 || d > 31) return null;
    if (y < 100) y += 2000;
    return [y, m, d];
}

export function parseDateTime(text: string): ParsedDateTime | null {
    const matches: ParsedDateTime[] = [];

    for (const m of text.matchAll(DATE_TIME_RE)) {
        const [raw, dd, mm, yyyy, hh, min, ss, tz] = m;
        const date = parseDatePart(Number(yyyy), Number(mm), Number(dd));
        if (!date) continue;

        const hour = Number(hh);
        const minute = Number(min);
        const second = Number(ss ?? "0");
        if (hour > 23 || minute > 59 || second > 59) continue;

        const offset = offsetFromAlias(tz);
        const [y, mo, d] = date;
        const unix = Date.UTC(y, mo - 1, d, hour - offset, minute, second) / 1000;

        matches.push({
            unix,
            raw,
            start: m.index!,
            end: m.index! + raw.length,
        });
    }

    if (matches.length > 0) return matches[matches.length - 1];

    for (const m of text.matchAll(TIME_ONLY_RE)) {
        const [raw, hh, min, ss, tz] = m;
        const hour = Number(hh);
        const minute = Number(min);
        const second = Number(ss ?? "0");
        if (hour > 23 || minute > 59 || second > 59) continue;

        const offset = offsetFromAlias(tz);
        const nowZone = new Date(Date.now() + offset * 3600_000);
        const unix =
            Date.UTC(
                nowZone.getUTCFullYear(),
                nowZone.getUTCMonth(),
                nowZone.getUTCDate(),
                hour - offset,
                minute,
                second
            ) / 1000;

        matches.push({
            unix,
            raw,
            start: m.index!,
            end: m.index! + raw.length,
        });
    }

    return matches.length > 0 ? matches[matches.length - 1] : null;
}

export interface StyleInfo {
    key: string;
    label: string;
}

export function getStyles(locale: LocaleCode = getDiscordLocale()): StyleInfo[] {
    return [
        { key: "t", label: t(locale, "style_t") },
        { key: "T", label: t(locale, "style_T") },
        { key: "d", label: t(locale, "style_d") },
        { key: "D", label: t(locale, "style_D") },
        { key: "f", label: t(locale, "style_f") },
        { key: "F", label: t(locale, "style_F") },
        { key: "R", label: t(locale, "style_R") },
    ];
}

export function makeTimestamp(unix: number, style: string): string {
    return `<t:${Math.floor(unix)}:${style}>`;
}

export function previewTimestamp(
    unix: number,
    style: string,
    locale: LocaleCode = getDiscordLocale()
): string {
    const intlLocale = toIntlLocale(locale);
    const date = new Date(unix * 1000);

    const fmt = (opts: Intl.DateTimeFormatOptions) =>
        new Intl.DateTimeFormat(intlLocale, opts).format(date);

    switch (style) {
        case "t":
            return fmt({ hour: "2-digit", minute: "2-digit" });
        case "T":
            return fmt({ hour: "2-digit", minute: "2-digit", second: "2-digit" });
        case "d":
            return fmt({ day: "2-digit", month: "2-digit", year: "numeric" });
        case "D":
            return fmt({ day: "numeric", month: "long", year: "numeric" });
        case "f":
            return fmt({
                day: "numeric",
                month: "long",
                year: "numeric",
                hour: "2-digit",
                minute: "2-digit",
            });
        case "F":
            return fmt({
                weekday: "long",
                day: "numeric",
                month: "long",
                year: "numeric",
                hour: "2-digit",
                minute: "2-digit",
            });
        case "R": {
            const diffSec = Math.round(unix - Date.now() / 1000);
            const abs = Math.abs(diffSec);

            if (abs < 1) {
                return t(locale, "now");
            }

            const rtf = new Intl.RelativeTimeFormat(intlLocale, {
                numeric: "always",
                style: "long",
            });

            if (abs < 60) {
                return rtf.format(Math.trunc(diffSec), "second");
            }
            if (abs < 3600) {
                return rtf.format(Math.trunc(diffSec / 60), "minute");
            }
            if (abs < 86_400) {
                return rtf.format(Math.trunc(diffSec / 3600), "hour");
            }
            if (abs < 86_400 * 30) {
                return rtf.format(Math.trunc(diffSec / 86_400), "day");
            }
            if (abs < 86_400 * 365) {
                return rtf.format(Math.trunc(diffSec / (86_400 * 30)), "month");
            }
            return rtf.format(Math.trunc(diffSec / (86_400 * 365)), "year");
        }
        default:
            return String(unix);
    }
}