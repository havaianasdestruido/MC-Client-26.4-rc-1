#!/usr/bin/env python3
"""Repair mechanical artifacts left behind by JADX in the decompiled sources.

The tree in ``sources/`` was produced by running JADX over the 26.4-rc-1 client
jar. JADX emits a few constructs that are not valid Java. This tool fixes the
mechanical ones, so that a re-run is reproducible and reviewable.

Subcommands
-----------
records     Rewrite ``class Foo extends Record`` into a real ``record`` (or, when
            that is not safe, into a plain class with value semantics).
report      Print the remaining artifacts without touching anything.

Usage
-----
    tools/jadx_repair.py records [--dry-run] [--only PATH]
    tools/jadx_repair.py report

Run from the repository root.
"""

from __future__ import annotations

import argparse
import os
import re
import sys
from dataclasses import dataclass, field

SOURCES = "sources"


# ---------------------------------------------------------------------------
# Masking helpers
# ---------------------------------------------------------------------------
def mask_code(text: str) -> str:
    """Return ``text`` with comments and string/char literals blanked out.

    Offsets and newlines are preserved, so the result can be used for regex
    searches while edits are applied to the original text.
    """
    out = list(text)
    i, n = 0, len(text)
    state = None  # 'line', 'block', 'str', 'char'
    while i < n:
        c = text[i]
        nxt = text[i + 1] if i + 1 < n else ""
        if state is None:
            if c == "/" and nxt == "/":
                state = "line"
                out[i] = out[i + 1] = " "
                i += 2
                continue
            if c == "/" and nxt == "*":
                state = "block"
                out[i] = out[i + 1] = " "
                i += 2
                continue
            if c == '"':
                state = "str"
                out[i] = " "
                i += 1
                continue
            if c == "'":
                state = "char"
                out[i] = " "
                i += 1
                continue
            i += 1
            continue
        # inside a comment or literal
        if state == "line":
            if c == "\n":
                state = None
            else:
                out[i] = " "
            i += 1
            continue
        if state == "block":
            if c == "*" and nxt == "/":
                out[i] = out[i + 1] = " "
                i += 2
                state = None
                continue
            if c != "\n":
                out[i] = " "
            i += 1
            continue
        # string / char literal
        if c == "\\":
            out[i] = " "
            if i + 1 < n and text[i + 1] != "\n":
                out[i + 1] = " "
            i += 2
            continue
        if (state == "str" and c == '"') or (state == "char" and c == "'"):
            out[i] = " "
            state = None
            i += 1
            continue
        if c != "\n":
            out[i] = " "
        i += 1
    return "".join(out)


def match_brace(masked: str, open_index: int) -> int:
    """Index of the ``}`` matching the ``{`` at ``open_index`` (or -1)."""
    depth = 0
    for i in range(open_index, len(masked)):
        ch = masked[i]
        if ch == "{":
            depth += 1
        elif ch == "}":
            depth -= 1
            if depth == 0:
                return i
    return -1


# ---------------------------------------------------------------------------
# Model
# ---------------------------------------------------------------------------
CLASS_HEADER = re.compile(
    r"""^(?P<indent>[ \t]*)
        (?P<mods>(?:(?:public|protected|private|static|final|abstract|sealed|non-sealed)\s+)*)
        class\s+
        (?P<name>[\w$]+)
        (?P<gens>\s*<[^{]*?>)?
        (?P<extends>\s*extends\s+Record\b)
        (?P<rest>[^{]*)
        \{
    """,
    re.VERBOSE | re.MULTILINE,
)

RECORD_HEADER = re.compile(
    r"""^(?P<indent>[ \t]*)
        (?P<mods>(?:(?:public|protected|private|static|final)\s+)*)
        record\s+
        (?P<name>[\w$]+)
        [^{]*\{
    """,
    re.VERBOSE | re.MULTILINE,
)

ANY_HEADER = re.compile(
    r"""^(?P<indent>[ \t]*)
        (?P<mods>(?:(?:public|protected|private|static|final|abstract|sealed|non-sealed)\s+)*)
        (?P<kind>class|record|interface|enum)\s+
        (?P<name>[\w$]+)
        [^{]*\{
    """,
    re.VERBOSE | re.MULTILINE,
)

FIELD = re.compile(
    r"""^(?P<indent>[ \t]*)
        (?P<mods>(?:(?:public|protected|private|static|final|transient|volatile)\s+)+)
        (?P<type>[\w$.<>,\[\]\s?]+?)
        \s+(?P<name>[\w$]+)
        (?P<init>\s*=\s*[^;]*)?
        ;
    """,
    re.VERBOSE | re.MULTILINE,
)

CTOR = re.compile(
    r"""^(?P<indent>[ \t]*)
        (?P<mods>(?:(?:public|protected|private)\s+)*)
        (?P<name>[\w$]+)\s*
        \((?P<params>[^)]*)\)\s*\{
    """,
    re.VERBOSE | re.MULTILINE,
)

METHOD_SIG = re.compile(
    r"""^(?P<indent>[ \t]*)
        (?:(?:public|protected|private|static|final|synchronized|native|default|abstract)\s+)*
        (?:<[^>]*>\s*)?
        [\w$.<>,\[\]\s?]+?\s+
        (?P<name>[\w$]+)\s*\(
    """,
    re.VERBOSE | re.MULTILINE,
)


@dataclass
class Component:
    type: str
    name: str


@dataclass
class FieldDecl:
    start: int
    end: int
    indent: str
    mods: str
    type: str
    name: str
    has_init: bool


@dataclass
class RecordClass:
    path: str
    start: int          # start of the class header line
    body_open: int      # index of '{'
    body_close: int     # index of matching '}'
    header_end: int     # index of '{'
    indent: str
    mods: str
    name: str
    generics: str
    rest: str           # everything after `extends Record` up to '{'
    raw_header: str


@dataclass
class Repair:
    path: str
    class_name: str
    mode: str                       # 'record' or 'class'
    components: list = field(default_factory=list)
    reason: str = ""


# ---------------------------------------------------------------------------
# Parsing
# ---------------------------------------------------------------------------
def split_top_level(text: str, sep: str = ",") -> list:
    parts, depth, cur = [], 0, []
    for ch in text:
        if ch in "<([":
            depth += 1
        elif ch in ">)]":
            depth -= 1
        if ch == sep and depth == 0:
            parts.append("".join(cur))
            cur = []
        else:
            cur.append(ch)
    parts.append("".join(cur))
    return [p.strip() for p in parts if p.strip()]


def find_record_classes(path: str) -> list:
    text = open(path, encoding="utf-8", errors="replace").read()
    masked = mask_code(text)
    found = []
    for m in CLASS_HEADER.finditer(masked):
        brace = m.end() - 1
        close = match_brace(masked, brace)
        if close < 0:
            continue
        found.append(
            RecordClass(
                path=path,
                start=m.start(),
                body_open=brace,
                body_close=close,
                header_end=brace,
                indent=m.group("indent"),
                mods=(m.group("mods") or "").strip(),
                name=m.group("name"),
                generics=(m.group("gens") or "").strip(),
                rest=m.group("rest").strip(),
                raw_header=text[m.start():masked.index("{", m.start("extends"))],
            )
        )
    return found


def instance_fields(masked_body: str, base: int) -> list:
    """Instance field declarations that appear before the first method/ctor."""
    fields = []
    for m in FIELD.finditer(masked_body):
        mods = m.group("mods")
        if "static" in mods:
            # static state is allowed in a record; skip it
            continue
        fields.append(
            FieldDecl(
                start=base + m.start(),
                end=base + m.end(),
                indent=m.group("indent"),
                mods=mods.strip(),
                type=m.group("type").strip(),
                name=m.group("name"),
                has_init=m.group("init") is not None,
            )
        )
    return fields


def body_without_nested(masked: str, cls: "RecordClass") -> str:
    """Class body with nested type bodies blanked out, offsets preserved."""
    body = list(masked[cls.body_open + 1:cls.body_close])
    for nested in parse_class_headers(masked):
        if nested.start <= cls.body_open or nested.body_close >= cls.body_close:
            continue
        for i in range(cls.body_open + 1 + (nested.start - cls.body_open - 1), nested.body_close):
            idx = i - cls.body_open - 1
            if 0 <= idx < len(body) and body[idx] != "\n":
                body[idx] = " "
    return "".join(body)


def first_member_offset(masked_body: str) -> int:
    """Offset of the first non-field, non-blank member in a class body."""
    for m in re.finditer(r"^[ \t]*\S", masked_body, re.MULTILINE):
        start = m.start()
        stripped = masked_body[start:].lstrip()
        if not stripped:
            continue
        line_start = start
        # skip comments (already blanked) and find the first line that starts a
        # constructor or method signature
        if CTOR.match(masked_body, line_start) or METHOD_SIG.match(masked_body, line_start):
            return line_start
        if re.match(r"^[ \t]*(?:@|\})", masked_body[line_start:]):
            return line_start
    return len(masked_body)


def canonical_ctor(masked_body: str, name: str) -> tuple:
    """(start, end, params, body) of the canonical constructor inside the body."""
    for m in CTOR.finditer(masked_body):
        if m.group("name") != name:
            continue
        brace = m.end() - 1
        close = match_brace(masked_body, brace)
        if close < 0:
            return None
        body = masked_body[brace + 1:close]
        return (m.start(), close + 1, m.group("params"), body, m.group("mods"))
    return None


ASSIGN = re.compile(r"^\s*this\s*\.\s*(?P<field>[\w$]+)\s*=\s*(?P<value>[\w$.]+)\s*;\s*$")


def ctor_is_plain_assignments(body: str, components: list) -> bool:
    """True when the constructor only assigns its parameters to the components."""
    stmts = [s for s in body.replace("\n", " ").split(";") if s.strip()]
    if len(stmts) != len(components):
        return False
    seen = {}
    for stmt in stmts:
        m = ASSIGN.match(stmt + ";")
        if not m:
            return False
        seen[m.group("field")] = m.group("value")
    return seen == {c.name: c.name for c in components}


def declares_member(masked_body: str, method_name: str) -> bool:
    pattern = re.compile(
        r"""^[ \t]*(?:(?:public|protected|private|static|final)\s+)*
            [\w$.<>,\[\]\s?]+?\s+%s\s*\(""" % re.escape(method_name),
        re.VERBOSE | re.MULTILINE,
    )
    return bool(pattern.search(masked_body))


# ---------------------------------------------------------------------------
# Repair
# ---------------------------------------------------------------------------
def plan_for(path: str) -> list:
    """Work out repair actions for every record class in ``path``."""
    text = open(path, encoding="utf-8", errors="replace").read()
    masked = mask_code(text)
    repairs = []
    # innermost classes first keeps offsets valid when several are nested
    for cls in sorted(find_record_classes(path), key=lambda c: -c.start):
        body = body_without_nested(masked, cls)
        members_end = first_member_offset(body)
        fields = instance_fields(body[:members_end], cls.body_open + 1)
        ctor = canonical_ctor(body, cls.name)

        if not fields:
            repairs.append(Repair(path, cls.name, "class", [], "no instance fields"))
            continue

        components = [Component(f.type, f.name) for f in fields]
        simple = all(not f.has_init for f in fields)
        plain_ctor = bool(ctor) and ctor_is_plain_assignments(ctor[3], components)
        extra_fields = bool(instance_fields(body[members_end:], cls.body_open + 1 + members_end))
        ctor_public = bool(ctor) and ("private" not in (ctor[4] or ""))

        if simple and plain_ctor and not extra_fields and ctor_public:
            repairs.append(Repair(path, cls.name, "record", components, "canonical constructor"))
        else:
            reasons = []
            if not simple:
                reasons.append("field initialisers")
            if not plain_ctor:
                reasons.append("constructor logic")
            if extra_fields:
                reasons.append("extra instance fields")
            if ctor and not ctor_public:
                reasons.append("non-public constructor")
            repairs.append(Repair(path, cls.name, "class", components, ", ".join(reasons) or "fallback"))
    return repairs


def apply_record(text: str, cls: RecordClass, components: list) -> str:
    masked = mask_code(text)
    body = body_without_nested(masked, cls)
    members_end = first_member_offset(body)
    ctor = canonical_ctor(body, cls.name)

    # 1. class header -> record header
    comp_list = ", ".join(f"{c.type} {c.name}" for c in components)
    record_mods = " ".join(
        m for m in (cls.mods or "").split() if m in ("public", "protected", "private")
    )
    header = f"{record_mods} record {cls.name}{cls.generics}({comp_list})".replace("  ", " ")
    # normalise "public  record" -> "public record"
    header = re.sub(r"\b(public|protected|private|static|final)\s+", r"\1 ", header)
    if cls.rest:
        header += " " + cls.rest
    header = re.sub(r"\s+", " ", header).strip() + " "
    text = text[:cls.start] + cls.indent + header + text[cls.header_end:]

    # 2. delete the component field declarations and the canonical constructor.
    #    Recompute offsets, the header changed length.
    masked = mask_code(text)
    cls2 = [c for c in parse_class_headers(masked)
            if c.name == cls.name and c.indent == cls.indent]
    if not cls2:
        raise RuntimeError(f"lost track of {cls.name}")
    cls2 = cls2[0]
    body2 = masked[cls2.body_open + 1:cls2.body_close]
    members_end2 = first_member_offset(body2)
    fields2 = instance_fields(body2[:members_end2], cls2.body_open + 1)
    ctor2 = canonical_ctor(body2, cls2.name)

    spans = [(f.start, f.end) for f in fields2]
    if ctor2:
        spans.append((cls2.body_open + 1 + ctor2[0], cls2.body_open + 1 + ctor2[1]))
    for start, end in sorted(spans, reverse=True):
        # swallow the rest of the line and one following blank line
        line_end = text.find("\n", end)
        if line_end == -1:
            line_end = end
        text = text[:start] + text[line_end + 1:]
    return text


def parse_class_headers(masked: str, record_only: bool = False) -> list:
    """Locate class/record declarations in already-masked source text."""
    pattern = RECORD_HEADER if record_only else ANY_HEADER
    found = []
    for m in pattern.finditer(masked):
        brace = m.end() - 1
        close = match_brace(masked, brace)
        if close < 0:
            continue
        found.append(
            RecordClass(
                path="",
                start=m.start(),
                body_open=brace,
                body_close=close,
                header_end=brace,
                indent=m.group("indent"),
                mods=(m.group("mods") or "").strip(),
                name=m.group("name"),
                generics=(m.group("gens") or "").strip() if "gens" in (m.groupdict() or {}) else "",
                rest="",
                raw_header="",
            )
        )
    return found


VALUE_EQ = """
{indent}@Override
{indent}public boolean equals(final Object o) {{
{indent}    if (this == o) {{
{indent}        return true;
{indent}    }}
{indent}    if (!(o instanceof {name})) {{
{indent}        return false;
{indent}    }}
{indent}    {name} other = ({name}) o;
{indent}    return {eq};
{indent}}}

{indent}@Override
{indent}public int hashCode() {{
{indent}    return Objects.hash({names});
{indent}}}

{indent}@Override
{indent}public String toString() {{
{indent}    return "{name}[" + {tostr} + "]";
{indent}}}
"""


def apply_class_fallback(text: str, cls: RecordClass, components: list) -> str:
    """Drop ``extends Record`` and add value semantics when they are missing."""
    masked = mask_code(text)
    body = masked[cls.body_open + 1:cls.body_close]
    header = text[cls.start:cls.header_end]
    new_header = re.sub(r"\s*extends\s+Record\b", "", header)
    text = text[:cls.start] + new_header + text[cls.header_end:]

    masked = mask_code(text)
    cls2 = [c for c in parse_class_headers(masked)
            if c.name == cls.name and c.indent == cls.indent]
    if not cls2:
        raise RuntimeError(f"lost track of {cls.name}")
    cls2 = cls2[0]
    body2 = masked[cls2.body_open + 1:cls2.body_close]

    need_eq = not declares_member(body2, "equals")
    need_hash = not declares_member(body2, "hashCode")
    need_str = not declares_member(body2, "toString")
    if not (need_eq or need_hash or need_str):
        return text

    indent = cls2.indent + "    "
    names = [c.name for c in components]
    eq = " && ".join(f"Objects.equals(this.{n}, other.{n})" for n in names) or "true"
    tostr = ' + ", " + '.join(f'"{n}=" + this.{n}' for n in names) or '""'
    snippet = []
    snippet.append(f"{indent}@Override")
    if need_eq:
        snippet.append(f"{indent}public boolean equals(final Object o) {{")
        snippet.append(f"{indent}    if (this == o) {{")
        snippet.append(f"{indent}        return true;")
        snippet.append(f"{indent}    }}")
        snippet.append(f"{indent}    if (!(o instanceof {cls.name})) {{")
        snippet.append(f"{indent}        return false;")
        snippet.append(f"{indent}    }}")
        snippet.append(f"{indent}    {cls.name} other = ({cls.name}) o;")
        snippet.append(f"{indent}    return {eq};")
        snippet.append(f"{indent}}}")
        snippet.append("")
    if need_hash:
        snippet.append(f"{indent}@Override")
        snippet.append(f"{indent}public int hashCode() {{")
        snippet.append(f"{indent}    return Objects.hash({', '.join(names)});")
        snippet.append(f"{indent}}}")
        snippet.append("")
    if need_str:
        snippet.append(f"{indent}@Override")
        snippet.append(f"{indent}public String toString() {{")
        snippet.append(f"{indent}    return \"{cls.name}[\" + {tostr} + \"]\";")
        snippet.append(f"{indent}}}")
        snippet.append("")

    # insert before the class' closing brace, keeping it on its own line and
    # separated from the previous member by a blank line
    block = "\n".join(snippet).rstrip("\n")
    close = cls2.body_close
    line_start = text.rfind("\n", 0, close) + 1
    if text[line_start:close].strip() == "":
        text = text[:line_start] + "\n" + block + "\n" + text[line_start:]
    else:
        text = text[:close] + "\n\n" + block + "\n" + text[close:]
    return text


def needs_objects_import(text: str) -> bool:
    masked = mask_code(text)
    return "Objects." in masked and not re.search(r"^import\s+java\.util\.Objects\s*;", masked, re.MULTILINE)


def add_objects_import(text: str) -> str:
    if not needs_objects_import(text):
        return text
    lines = text.split("\n")
    last_import = -1
    for i, line in enumerate(lines):
        if line.startswith("import "):
            last_import = i
    if last_import >= 0:
        lines.insert(last_import + 1, "import java.util.Objects;")
    else:
        # insert after the package declaration
        for i, line in enumerate(lines):
            if line.startswith("package "):
                lines.insert(i + 1, "")
                lines.insert(i + 2, "import java.util.Objects;")
                break
    return "\n".join(lines)


def repair_file(path: str, dry_run: bool) -> list:
    repairs = plan_for(path)
    if not repairs or dry_run:
        return repairs
    text = open(path, encoding="utf-8", errors="replace").read()
    for repair in repairs:
        masked = mask_code(text)
        targets = find_record_classes(path) if repair.mode == "record" else find_record_classes(path)
        # find the specific class by name, innermost-first order already applied
        target = None
        for cls in sorted(targets, key=lambda c: -c.start):
            if cls.name == repair.class_name and (repair.mode == "class" or True):
                target = cls
                break
        if target is None:
            continue
        if repair.mode == "record":
            text = apply_record(text, target, repair.components)
        else:
            text = apply_class_fallback(text, target, repair.components)
    text = re.sub(r"\n{3,}", "\n\n", text)
    text = re.sub(r"(record [^{]*\{)\n\n", r"\1\n", text)
    text = add_objects_import(text)
    open(path, "w", encoding="utf-8").write(text)
    return repairs


# ---------------------------------------------------------------------------
# Report
# ---------------------------------------------------------------------------
MARKERS = [
    ("extends Record", "class extends Record"),
    ("Method not decompiled", "method body not decompiled"),
    ("JADX ERROR", "JADX error block"),
]


def iter_sources():
    for dirpath, _, files in os.walk(SOURCES):
        for name in sorted(files):
            if name.endswith(".java"):
                yield os.path.join(dirpath, name)


def cmd_report(_args) -> int:
    totals = {label: 0 for _, label in MARKERS}
    files_affected = set()
    for path in iter_sources():
        text = open(path, encoding="utf-8", errors="replace").read()
        for marker, label in MARKERS:
            if marker in text:
                totals[label] += text.count(marker)
                files_affected.add(path)
    print(f"java files      : {sum(1 for _ in iter_sources())}")
    print(f"files affected  : {len(files_affected)}")
    for _, label in MARKERS:
        print(f"  {label}: {totals[label]}")
    return 0


def cmd_records(args) -> int:
    targets = [args.only] if args.only else list(iter_sources())
    converted = fallback = failed = 0
    reasons = {}
    for path in targets:
        try:
            repairs = repair_file(path, args.dry_run)
        except Exception as exc:  # noqa: BLE001 - report and continue
            failed += 1
            print(f"FAILED {path}: {exc}", file=sys.stderr)
            continue
        for repair in repairs:
            if repair.mode == "record":
                converted += 1
            else:
                fallback += 1
                reasons[repair.reason] = reasons.get(repair.reason, 0) + 1
    verb = "would convert" if args.dry_run else "converted"
    print(f"{verb} {converted} classes to records, {fallback} to plain classes, {failed} files failed")
    for reason, count in sorted(reasons.items(), key=lambda kv: -kv[1]):
        print(f"  fallback: {reason}: {count}")
    return 1 if failed else 0


def main(argv) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = parser.add_subparsers(dest="command", required=True)

    p_records = sub.add_parser("records", help="rewrite `class X extends Record`")
    p_records.add_argument("--dry-run", action="store_true")
    p_records.add_argument("--only", help="repair just this file")
    p_records.set_defaults(func=cmd_records)

    p_report = sub.add_parser("report", help="summarise remaining artifacts")
    p_report.set_defaults(func=cmd_report)

    args = parser.parse_args(argv)
    return args.func(args)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
