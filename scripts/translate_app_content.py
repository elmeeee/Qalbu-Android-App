#!/usr/bin/env python3
"""
Batch-translate QalbuAndroid strings.xml and JSON content assets into
German (de), Turkish (tr), French (fr), Japanese (ja), Korean (ko), and Portuguese (pt).

Usage:
  export GEMINI_API_KEY="..."   # or OPENAI_API_KEY="..."
  python3 scripts/translate_app_content.py --dry-run
  python3 scripts/translate_app_content.py --strings-only
  python3 scripts/translate_app_content.py --all
"""

import argparse
import json
import os
import pathlib
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES_DIR = ROOT / "app" / "src" / "main" / "res"
ASSETS_DIR = ROOT / "app" / "src" / "main" / "assets"
CACHE_FILE = ROOT / "scripts" / ".translation_cache.json"

TARGET_LANGUAGES = {
    "de": "German",
    "tr": "Turkish",
    "fr": "French",
    "ja": "Japanese",
    "ko": "Korean",
    "pt": "Portuguese",
}

PLACEHOLDER_RE = re.compile(r"(%\d+\$[sdfox]|%[sdfox]|\\n|\\'|\\\")")


def load_cache() -> dict:
    if CACHE_FILE.exists():
        return json.loads(CACHE_FILE.read_text(encoding="utf-8"))
    return {}


def save_cache(cache: dict) -> None:
    CACHE_FILE.write_text(json.dumps(cache, ensure_ascii=False, indent=2), encoding="utf-8")


def load_local_properties() -> dict[str, str]:
    props = {}
    lp = ROOT / "local.properties"
    if lp.exists():
        for line in lp.read_text(encoding="utf-8").splitlines():
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            k, v = line.split("=", 1)
            props[k.strip()] = v.strip().strip('"').strip("'")
    return props


def call_llm_translate(texts: list[str], target_lang_name: str) -> list[str]:
    """Translate a batch of strings to target_lang_name using Gemini, OpenAI, or Groq."""
    props = load_local_properties()
    gemini_key = os.environ.get("GEMINI_API_KEY") or props.get("GEMINI_API_KEY")
    openai_key = os.environ.get("OPENAI_API_KEY") or props.get("OPENAI_API_KEY")
    groq_key = os.environ.get("GROQ_API_KEY") or os.environ.get("API_KEY_GROQ") or props.get("API_KEY_GROQ")
    groq_model = os.environ.get("AI_MODEL") or props.get("AI_MODEL") or "llama-3.3-70b-versatile"

    prompt = (
        f"Translate the following JSON array of Islamic mobile app UI/content strings from English to {target_lang_name}. "
        "Preserve all format placeholders (%s, %1$s, %1$d, \\n), HTML/XML entities, and Islamic proper nouns (Allah, Surah names, Hadith collections). "
        'Return ONLY a JSON object with a single key "translations" containing the array of translated strings in the exact same length and order.\n\n'
        + json.dumps(texts, ensure_ascii=False)
    )

    def post_json(url: str, payload: dict, headers: dict) -> dict:
        cmd = ["curl", "-sS", "--max-time", "90", "-w", "\n%{http_code}", "-X", "POST", url,
               "-H", "Content-Type: application/json", "-H", "User-Agent: QalbuTranslator/1.0"]
        for k, v in headers.items():
            cmd.extend(["-H", f"{k}: {v}"])
        data_bytes = json.dumps(payload).encode("utf-8")
        cmd.extend(["--data-binary", "@-"])
        for attempt in range(6):
            res = subprocess.run(cmd, input=data_bytes, capture_output=True)
            if res.returncode != 0:
                if attempt < 5:
                    wait = 4 * (attempt + 1)
                    print(f"    curl error {res.returncode}, retrying in {wait}s...", flush=True)
                    time.sleep(wait)
                    continue
                raise RuntimeError(f"curl failed: {res.stderr.decode('utf-8', errors='replace')}")
            out = res.stdout.decode("utf-8")
            body_text, _, code_str = out.rpartition("\n")
            code = int(code_str.strip()) if code_str.strip().isdigit() else 0
            if code in (429, 500, 502, 503) and attempt < 5:
                wait = 5 * (attempt + 1)
                print(f"    HTTP {code}, retrying in {wait}s...", flush=True)
                time.sleep(wait)
                continue
            if code == 400 and "json_validate_failed" in body_text and attempt < 3:
                payload.pop("response_format", None)
                time.sleep(2)
                continue
            if code >= 400:
                raise RuntimeError(f"HTTP {code}: {body_text[:400]}")
            return json.loads(body_text)
        raise RuntimeError("Exceeded max retries")

    if gemini_key:
        url = f"https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key={gemini_key}"
        payload = {
            "contents": [{"parts": [{"text": prompt}]}],
            "generationConfig": {"responseMimeType": "application/json", "temperature": 0.2},
        }
        body = post_json(url, payload, {})
        parsed = json.loads(body["candidates"][0]["content"]["parts"][0]["text"])
        return parsed["translations"] if isinstance(parsed, dict) else parsed

    if openai_key or groq_key:
        url = "https://api.openai.com/v1/chat/completions" if openai_key else "https://api.groq.com/openai/v1/chat/completions"
        key = openai_key or groq_key
        model = "gpt-4o-mini" if openai_key else groq_model
        payload = {
            "model": model,
            "temperature": 0.2,
            "max_tokens": 4096,
            "messages": [{"role": "user", "content": prompt}],
        }
        body = post_json(url, payload, {"Authorization": f"Bearer {key}"})
        raw = body["choices"][0]["message"]["content"].strip()
        if raw.startswith("```"):
            raw = re.sub(r"^```(?:json)?\s*|\s*```$", "", raw, flags=re.S)
        parsed = json.loads(raw)
        return parsed["translations"] if isinstance(parsed, dict) else parsed

    raise RuntimeError("Set GEMINI_API_KEY, OPENAI_API_KEY, or API_KEY_GROQ before running without --dry-run.")


def translate_chunk_resilient(chunk: list[str], lang_name: str) -> list[str]:
    try:
        translated = call_llm_translate(chunk, lang_name)
        if isinstance(translated, list) and len(translated) == len(chunk):
            return [str(x) for x in translated]
    except Exception as e:
        if len(chunk) == 1:
            print(f"    [warn] single item fallback to EN: {e}", flush=True)
            return chunk
        print(f"    [split] batch of {len(chunk)} failed ({e}), splitting...", flush=True)
    if len(chunk) <= 1:
        return chunk
    mid = len(chunk) // 2
    return translate_chunk_resilient(chunk[:mid], lang_name) + translate_chunk_resilient(chunk[mid:], lang_name)


def translate_batch(texts: list[str], lang_code: str, cache: dict, dry_run: bool) -> list[str]:
    lang_cache = cache.setdefault(lang_code, {})
    missing = [t for t in dict.fromkeys(texts) if t and t not in lang_cache]
    if missing and not dry_run:
        lang_name = TARGET_LANGUAGES[lang_code]
        batch_size = 20
        for i in range(0, len(missing), batch_size):
            chunk = missing[i : i + batch_size]
            print(f"  [{lang_code}] translating {i + 1}..{min(i + batch_size, len(missing))} / {len(missing)}", flush=True)
            translated = translate_chunk_resilient(chunk, lang_name)
            for src, dst in zip(chunk, translated):
                lang_cache[src] = dst
            save_cache(cache)
            time.sleep(0.3)
    return [lang_cache.get(t, t) for t in texts]


def escape_android_xml(text: str) -> str:
    text = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
    # Escape unescaped apostrophes for Android strings.xml
    text = re.sub(r"(?<!\\)'", r"\\'", text)
    return text


def process_strings_xml(cache: dict, dry_run: bool) -> None:
    src_xml = RES_DIR / "values" / "strings.xml"
    tree = ET.parse(src_xml)
    root = tree.getroot()
    entries = []
    for elem in root.findall("string"):
        if elem.attrib.get("translatable") == "false":
            continue
        name = elem.attrib["name"]
        raw_text = "".join(elem.itertext())
        entries.append((name, raw_text))

    print(f"[strings.xml] {len(entries)} translatable string entries found.")
    if dry_run:
        return

    texts = [t for _, t in entries]
    for code in TARGET_LANGUAGES:
        translated = translate_batch(texts, code, cache, dry_run)
        out_dir = RES_DIR / f"values-{code}"
        out_dir.mkdir(parents=True, exist_ok=True)
        lines = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>"]
        for (name, _), tr in zip(entries, translated):
            lines.append(f'    <string name="{name}">{escape_android_xml(tr)}</string>')
        lines.append("</resources>")
        (out_dir / "strings.xml").write_text("\n".join(lines) + "\n", encoding="utf-8")
        print(f"  -> Wrote {out_dir / 'strings.xml'}")


def collect_lang_maps(obj, found: list[dict]) -> None:
    """Recursively find {"en": "...", ...} locale maps in JSON objects."""
    if isinstance(obj, dict):
        if "en" in obj and isinstance(obj["en"], str) and ("id" in obj or "ms" in obj):
            found.append(obj)
        for v in obj.values():
            collect_lang_maps(v, found)
    elif isinstance(obj, list):
        for item in obj:
            collect_lang_maps(item, found)


def process_json_assets(cache: dict, dry_run: bool) -> None:
    json_files = sorted(ASSETS_DIR.rglob("*.json"))
    total_maps = 0
    for jf in json_files:
        data = json.loads(jf.read_text(encoding="utf-8"))
        maps: list[dict] = []
        collect_lang_maps(data, maps)
        if not maps:
            continue
        total_maps += len(maps)
        if dry_run:
            print(f"[json] {jf.relative_to(ASSETS_DIR)}: {len(maps)} locale maps")
            continue
        texts = [m["en"] for m in maps]
        for code in TARGET_LANGUAGES:
            translated = translate_batch(texts, code, cache, dry_run)
            for m, tr in zip(maps, translated):
                if code not in m or not m[code]:
                    m[code] = tr
        jf.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        print(f"  -> Updated {jf.relative_to(ASSETS_DIR)} ({len(maps)} maps)")
    print(f"[json] Total locale maps discovered: {total_maps}")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dry-run", action="store_true", help="Inspect files without calling API")
    parser.add_argument("--strings-only", action="store_true", help="Only generate values-*/strings.xml")
    parser.add_argument("--all", action="store_true", help="Translate strings.xml and JSON assets")
    args = parser.parse_args()

    if not (args.dry_run or args.strings_only or args.all):
        parser.print_help()
        return 1

    cache = load_cache()
    process_strings_xml(cache, args.dry_run)
    if args.all or args.dry_run:
        process_json_assets(cache, args.dry_run)
    return 0


if __name__ == "__main__":
    sys.exit(main())
