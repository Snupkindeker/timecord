import definePlugin from "@utils/types";
import { getStyles, makeTimestamp, parseDateTime, previewTimestamp } from "./parser";
import { getDiscordLocale, t } from "./locales";

const HOST_ID = "timecord-overlay-host";

let observer: MutationObserver | null = null;
let host: HTMLDivElement | null = null;
let root: ShadowRoot | null = null;
let checkTimer: number | null = null;
let lastRaw = "";
let lastPos = { x: 0, y: 0 };
let overlayHovered = false;

function getEditor(): HTMLElement | null {
    const active = document.activeElement as HTMLElement | null;
    if (active && active.isContentEditable) {
        return (active.closest('[contenteditable="true"]') as HTMLElement) ?? active;
    }

    return document.querySelector<HTMLElement>(
        '[data-slate-editor="true"], ' +
        '[data-lexical-editor="true"], ' +
        'div[role="textbox"][contenteditable="true"], ' +
        'div[contenteditable="true"].markdown-editor'
    );
}

function isZeroWidth(ch: string): boolean {
    return (
        ch === "\uFEFF" ||
        ch === "\u200B" ||
        ch === "\u200C" ||
        ch === "\u200D" ||
        ch === "\u2060"
    );
}

function buildCleanText(editor: HTMLElement) {
    const walker = document.createTreeWalker(editor, NodeFilter.SHOW_TEXT);
    let clean = "";
    const map: { node: Text; offset: number }[] = [];
    let node: Node | null;

    while ((node = walker.nextNode())) {
        const textNode = node as Text;
        const data = textNode.data;

        for (let i = 0; i < data.length; i++) {
            const ch = data[i];
            if (isZeroWidth(ch)) continue;

            clean += ch;
            map.push({ node: textNode, offset: i });
        }
    }

    return { clean, map };
}

function findSlateEditor(dom: HTMLElement): any | null {
    const fiberKey = Object.keys(dom).find(k => k.startsWith("__reactFiber"));
    let fiber = fiberKey ? (dom as any)[fiberKey] : null;

    for (let i = 0; i < 40 && fiber; i++) {
        const props = fiber.memoizedProps;
        if (props?.editor?.children) return props.editor;
        if (fiber.stateNode?.editor?.children) return fiber.stateNode.editor;
        fiber = fiber.return;
    }

    return null;
}

function getSlatePointsForCleanRange(editor: any, start: number, end: number) {
    let cleanIndex = 0;
    let startPoint: { path: number[]; offset: number } | null = null;
    let endPoint: { path: number[]; offset: number } | null = null;
    let lastPoint: { path: number[]; offset: number } = { path: [0, 0], offset: 0 };

    const visit = (node: any, path: number[]) => {
        if (startPoint && endPoint) return;

        if (typeof node.text === "string") {
            const text = node.text;
            lastPoint = { path, offset: text.length };

            for (let i = 0; i < text.length; i++) {
                const ch = text[i];
                if (isZeroWidth(ch)) continue;

                if (startPoint === null && cleanIndex === start) {
                    startPoint = { path, offset: i };
                }
                if (endPoint === null && cleanIndex === end) {
                    endPoint = { path, offset: i };
                }

                cleanIndex++;
            }
            return;
        }

        if (Array.isArray(node.children)) {
            for (let i = 0; i < node.children.length; i++) {
                visit(node.children[i], [...path, i]);
                if (startPoint && endPoint) return;
            }
        }
    };

    if (Array.isArray(editor.children)) {
        for (let i = 0; i < editor.children.length; i++) {
            visit(editor.children[i], [i]);
            if (startPoint && endPoint) break;
        }
    }

    if (!startPoint && cleanIndex === start) startPoint = lastPoint;
    if (!endPoint && cleanIndex === end) endPoint = lastPoint;

    return { startPoint, endPoint };
}

function replaceViaSlate(
    editorDom: HTMLElement,
    start: number,
    end: number,
    replacement: string
): boolean {
    const slateEditor = findSlateEditor(editorDom);
    if (!slateEditor || typeof slateEditor.insertText !== "function") {
        return false;
    }

    const { startPoint, endPoint } = getSlatePointsForCleanRange(slateEditor, start, end);
    if (!startPoint || !endPoint) return false;

    try {
        slateEditor.selection = { anchor: startPoint, focus: endPoint };
        slateEditor.insertText(replacement);
        return true;
    } catch (e) {
        console.error("[Timecord] Slate replace failed:", e);
        return false;
    }
}

function replaceInDom(
    editor: HTMLElement,
    start: number,
    end: number,
    replacement: string
): boolean {
    try {
        const { map } = buildCleanText(editor);
        if (start < 0 || end > map.length || start >= end) return false;

        const startPos = map[start];
        const endPos = map[end - 1];

        const range = document.createRange();
        range.setStart(startPos.node, startPos.offset);
        range.setEnd(endPos.node, endPos.offset + 1);

        const selection = window.getSelection();
        if (!selection) return false;

        selection.removeAllRanges();
        selection.addRange(range);
        editor.focus();

        return document.execCommand("insertText", false, replacement);
    } catch {
        return false;
    }
}

function replaceText(
    editor: HTMLElement,
    start: number,
    end: number,
    replacement: string
): boolean {
    if (replaceViaSlate(editor, start, end, replacement)) {
        return true;
    }
    return replaceInDom(editor, start, end, replacement);
}

function removeOverlay() {
    if (host) {
        host.remove();
        host = null;
        root = null;
    }
    lastRaw = "";
}

function scheduleCheck() {
    if (checkTimer !== null) window.clearTimeout(checkTimer);
    checkTimer = window.setTimeout(checkNow, 120);
}

function checkNow() {
    const editor = getEditor();
    const active = document.activeElement as HTMLElement | null;
    const focused =
        !!editor &&
        !!active &&
        (active === editor || editor.contains(active) || active.contains(editor));

    if (!editor || !focused) {
        if (!overlayHovered) removeOverlay();
        return;
    }

    const { clean } = buildCleanText(editor);
    const parsed = parseDateTime(clean);

    if (!parsed) {
        if (!overlayHovered) removeOverlay();
        return;
    }

    const locale = getDiscordLocale();
    const styles = getStyles(locale);

    const rect = editor.getBoundingClientRect();
    const x = Math.max(8, Math.min(rect.left, window.innerWidth - 420));
    const y = Math.max(8, rect.top - 72);

    if (host && lastRaw === parsed.raw && lastPos.x === x && lastPos.y === y) {
        return;
    }

    lastRaw = parsed.raw;
    lastPos = { x, y };

    if (!host) {
        host = document.createElement("div");
        host.id = HOST_ID;
        host.style.cssText = `
            position: fixed;
            z-index: 2147483647;
            pointer-events: none;
        `;
        root = host.attachShadow({ mode: "open" });
        document.documentElement.appendChild(host);
    }

    host.style.left = `${x}px`;
    host.style.top = `${y}px`;

    if (!root) return;

    const styleButtons = styles
        .map(s => {
            const tag = makeTimestamp(parsed.unix, s.key);
            const preview = previewTimestamp(parsed.unix, s.key, locale);

            return `
            <button data-style="${s.key}" data-tag="${tag}" title="${s.label}">
                <span class="label">${s.label}</span>
                <span class="preview">${preview}</span>
                <span class="tag">&lt;t:${Math.floor(parsed.unix)}:${s.key}&gt;</span>
            </button>
        `;
        })
        .join("");

    root.innerHTML = `
        <style>
            .panel {
                pointer-events: auto;
                background: #2b2d31;
                border: 1px solid #5865f2;
                border-radius: 8px;
                padding: 6px;
                display: flex;
                gap: 4px;
                box-shadow: 0 4px 16px rgba(0,0,0,0.45);
                font-family: "gg sans", "Noto Sans", Arial, sans-serif;
                color: #dbdee1;
                max-width: 90vw;
                overflow-x: auto;
            }

            button {
                display: flex;
                flex-direction: column;
                align-items: flex-start;
                gap: 2px;
                background: #313338;
                border: 1px solid #3f4147;
                border-radius: 6px;
                padding: 4px 8px;
                cursor: pointer;
                color: #dbdee1;
                white-space: nowrap;
            }

            button:hover {
                border-color: #5865f2;
                background: #383a40;
            }

            .label {
                font-size: 10px;
                color: #949ba4;
                text-transform: uppercase;
                letter-spacing: 0.03em;
            }

            .preview {
                font-size: 12px;
                font-weight: 600;
            }

            .tag {
                font-family: Consolas, monospace;
                font-size: 10px;
                color: #949ba4;
            }
        </style>
        <div class="panel">${styleButtons}</div>
    `;

    const panel = root.querySelector(".panel") as HTMLElement | null;
    panel?.addEventListener("mouseenter", () => {
        overlayHovered = true;
    });
    panel?.addEventListener("mouseleave", () => {
        overlayHovered = false;
        scheduleCheck();
    });

    root.querySelectorAll("button").forEach(btn => {
        btn.addEventListener("mousedown", e => e.preventDefault());

        btn.addEventListener("click", () => {
            const tag = btn.getAttribute("data-tag")!;
            const replaced = replaceText(editor, parsed.start, parsed.end, tag);

            if (!replaced) {
                navigator.clipboard.writeText(tag).catch(() => {});
                console.log("[Timecord]", t(locale, "copied", { ts: tag }));
            } else {
                console.log("[Timecord]", t(locale, "inserted", { ts: tag }));
            }

            removeOverlay();
        });
    });
}

export default definePlugin({
    name: "Timecord",
    description: "Detects date/time in Discord input and suggests timestamp",

    start() {
        console.log("[Timecord] plugin started");

        document.addEventListener("input", scheduleCheck, true);
        document.addEventListener("keyup", scheduleCheck, true);
        document.addEventListener("focusin", scheduleCheck, true);
        document.addEventListener("selectionchange", scheduleCheck, true);

        observer = new MutationObserver(scheduleCheck);
        observer.observe(document.documentElement, {
            childList: true,
            subtree: true,
            characterData: true,
        });
    },

    stop() {
        console.log("[Timecord] plugin stopped");

        document.removeEventListener("input", scheduleCheck, true);
        document.removeEventListener("keyup", scheduleCheck, true);
        document.removeEventListener("focusin", scheduleCheck, true);
        document.removeEventListener("selectionchange", scheduleCheck, true);

        observer?.disconnect();
        observer = null;
        removeOverlay();
    },
});