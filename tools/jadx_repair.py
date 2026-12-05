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

# Comments and literals, used to blank out everything that is not code.
BLANK = re.compile(r"[^\n]")
TOKEN = re.compile(
    r"""//[^\n]*|/\*.*?\*/|"(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\\n])*'""",
    re.DOTALL,
)


# ---------------------------------------------------------------------------
# Masking helpers
# ---------------------------------------------------------------------------
def mask_code(text: str) -> str:
    """Blank out comments and string/char literals, preserving offsets."""
    out = []
    last = 0
    for m in TOKEN.finditer(text):
        out.append(text[last:m.start()])
        # keep every offset stable: newlines are preserved, everything else blanks
        out.append(BLANK.sub(" ", m.group(0)))
        last = m.end()
    out.append(text[last:])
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
# Patterns
# ---------------------------------------------------------------------------
MODS = r"(?:(?:public|protected|private|static|final|abstract|sealed|non-sealed|strictfp)\s+)*"

CLASS_HEADER = re.compile(
    r"""^(?P<indent>[ \t]*)
        (?P<mods>""" + MODS + r""")
        class\s+
        (?P<name>[\w$]+)
        (?P<gens>\s*<[^{]*?>)?
        \s*extends\s+Record\b
        (?P<rest>[^{]*)
        \{
    """,
    re.VERBOSE | re.MULTILINE,
)

TYPE_HEADER = re.compile(
    r"""^(?P<indent>[ \t]*)(?P<mods>""" + MODS + r""")
        (?P<kind>class|record|interface|enum|@interface)\s+
        (?P<name>[\w$]+)[^{]*\{
    """,
    re.VERBOSE | re.MULTILINE,
)

FIELD_CHUNK = re.compile(
    r"""^\s*(?P<mods>(?:(?:public|protected|private|static|final|transient|volatile)\s+)*)
        (?P<type>[^=;]+?)\s+
        (?P<name>[\w$]+)\s*
        (?:=[^;]*)?;
    """,
    re.VERBOSE | re.DOTALL,
)

CTOR = re.compile(
    r"""^(?P<indent>[ \t]*)
        (?P<mods>(?:(?:public|protected|private)\s+)*)
        (?P<name>[\w$]+)\s*\((?P<params>[^)]*)\)\s*\{
    """,
    re.VERBOSE | re.MULTILINE,
)

MEMBER_START = re.compile(
    r"""^[ \t]*(?:(?:public|protected|private|static|final|abstract|synchronized|native|default|strictfp)\s+)*
        (?:<[^>]*>\s*)?
        [\w$.<>,\[\]\s?]*?\s*
        (?P<name>[\w$]+)\s*[\(;]
    """,
    re.VERBOSE | re.MULTILINE,
)

ASSIGN = re.compile(r"^\s*this\s*\.\s*(?P<field>[\w$]+)\s*=\s*(?P<value>[\w$.]+)\s*$")


# ---------------------------------------------------------------------------
# Model
# ---------------------------------------------------------------------------
@dataclass
class TypeSpan:
    start: int          # first character of the declaration line
    indent: str
    name: str
    mods: str
    body_open: int
    body_close: int


@dataclass
class RecordClass(TypeSpan):
    path: str = ""
    header_end: int = 0     # index of '{'
    generics: str = ""
    rest: str = ""          # text between `extends Record` and '{'


@dataclass
class Component:
    type: str
    name: str


@dataclass
class Decision:
    path: str
    class_name: str
    mode: str                       # 'record' | 'class'
    components: list = field(default_factory=list)
    reason: str = ""


# ---------------------------------------------------------------------------
# Parsing
# ---------------------------------------------------------------------------
def parse_types(masked: str) -> list:
    spans = []
    for m in TYPE_HEADER.finditer(masked):
        brace = m.end() - 1
        close = match_brace(masked, brace)
        if close < 0:
            continue
        spans.append(
            TypeSpan(
                start=m.start(),
                indent=m.group("indent"),
                name=m.group("name"),
                mods=(m.group("mods") or "").strip(),
                body_open=brace,
                body_close=close,
            )
        )
    return spans


def parse_record_classes(path: str, masked: str) -> list:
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
                indent=m.group("indent"),
                name=m.group("name"),
                mods=(m.group("mods") or "").strip(),
                body_open=brace,
                body_close=close,
                header_end=brace,
                generics=(m.group("gens") or "").strip(),
                rest=m.group("rest").strip(),
            )
        )
    return found


def body_span(cls: TypeSpan) -> tuple:
    return cls.body_open + 1, cls.body_close


def blank_nested(masked: str, cls: TypeSpan, types: list) -> str:
    """Class body with nested type bodies blanked out, offsets preserved."""
    body = list(masked[cls.body_open + 1:cls.body_close])
    for other in types:
        if other is cls:
            continue
        if other.body_open <= cls.body_open or other.body_close >= cls.body_close:
            continue
        lo = max(other.body_open, cls.body_open + 1)
        hi = min(other.body_close, cls.body_close)
        for idx in range(lo - cls.body_open - 1, hi - cls.body_open - 1):
            if body[idx] != "\n":
                body[idx] = " "
    return "".join(body)


def class_level_chunks(body: str) -> list:
    """Linear scan of a class body: (start, end) of every class-level member.

    The body level is depth 0. A member ends at the ';' of a field declaration
    or at the '{' opening a method/constructor/initialiser body; nested bodies
    are skipped, so locals inside methods are never mistaken for fields.
    """
    chunks = []
    depth = 0
    cur = None
    for i, ch in enumerate(body):
        if ch == "{":
            if depth == 0 and cur is not None:
                chunks.append((cur, i + 1))
                cur = None
            depth += 1
        elif ch == "}":
            depth -= 1
            if depth < 0:
                break
            continue
        elif ch == ";" and depth == 0:
            if cur is not None:
                chunks.append((cur, i + 1))
                cur = None
            continue
        if depth == 0 and cur is None and not ch.isspace():
            cur = i
    return chunks


def instance_fields(body: str) -> list:
    """Instance field declarations at class level: (start, end, type, name, init)."""
    fields = []
    for start, end in class_level_chunks(body):
        chunk = body[start:end]
        if not chunk.rstrip().endswith(";"):
            continue
        m = FIELD_CHUNK.match(chunk)
        if not m:
            continue
        if "static" in m.group("mods"):
            continue
        fields.append((start, end, m.group("type").strip(), m.group("name"), "=" in chunk))
    return fields


def canonical_ctor(body: str, name: str) -> tuple | None:
    for m in CTOR.finditer(body):
        if m.group("name") != name:
            continue
        close = match_brace(body, m.end() - 1)
        if close < 0:
            return None
        return m.start(), close + 1, m.group("params"), body[m.end():close], m.group("mods")
    return None


def ctor_is_plain(body: str, components: list) -> bool:
    stmts = [s for s in body.replace("\n", " ").split(";") if s.strip()]
    if len(stmts) != len(components):
        return False
    seen = {}
    for stmt in stmts:
        m = ASSIGN.match(stmt)
        if not m:
            return False
        seen[m.group("field")] = m.group("value")
    return seen == {c.name: c.name for c in components}


METHOD_NAME = re.compile(r"([\w$]+)\s*\(")


def declares_member(body: str, name: str) -> bool:
    """True if the class body declares a method/field called ``name``."""
    for start, _ in class_level_chunks(body):
        chunk = body[start:start + 400]
        head = chunk.split("{", 1)[0].split(";", 1)[0]
        if "(" in head:
            m = METHOD_NAME.search(head)
            if m and m.group(1) == name:
                return True
        else:
            parts = head.split()
            if parts and parts[-1] == name:
                return True
    return False


# ---------------------------------------------------------------------------
# Planning
# ---------------------------------------------------------------------------
def decide(path: str, cls: RecordClass, masked: str, types: list) -> tuple:
    body = blank_nested(masked, cls, types)
    fields = instance_fields(body)
    ctor = canonical_ctor(body, cls.name)
    components = [Component(t, n) for (_, _, t, n, _) in fields]

    if not fields:
        return Decision(path, cls.name, "class", components, "no instance fields"), body

    reasons = []
    if any(init for (_, _, _, _, init) in fields):
        reasons.append("field initialisers")
    if not ctor:
        reasons.append("no canonical constructor")
    elif not ctor_is_plain(ctor[3], components):
        reasons.append("constructor logic")
    elif "private" in (ctor[4] or ""):
        reasons.append("non-public constructor")
    if ctor and len(fields) > len([p for p in ctor[2].split(",") if p.strip()]):
        reasons.append("extra instance fields")

    mode = "record" if not reasons else "class"
    return Decision(path, cls.name, mode, components, ", ".join(reasons)), body


# ---------------------------------------------------------------------------
# Editing
# ---------------------------------------------------------------------------
def line_span(text: str, start: int, end: int) -> tuple:
    """Span covering a whole line, including its indentation and newline."""
    begin = text.rfind("\n", 0, start) + 1
    nl = text.find("\n", end)
    return begin, (len(text) if nl < 0 else nl + 1)


def record_header(cls: RecordClass, components: list) -> str:
    mods = " ".join(m for m in cls.mods.split() if m in ("public", "protected", "private"))
    comps = ", ".join(f"{c.type} {c.name}" for c in components)
    generics = cls.generics
    if generics and not generics.startswith("<"):
        generics = " " + generics
    header = f"{mods + ' ' if mods else ''}record {cls.name}{generics}({comps})"
    if cls.rest:
        header += " " + cls.rest
    return f"{cls.indent}{header} {{"


def value_members(cls: RecordClass, components: list, body: str) -> str:
    indent = cls.indent + "    "
    names = [c.name for c in components]
    lines = []
    if not declares_member(body, "equals"):
        eq = " && ".join(f"Objects.equals(this.{n}, other.{n})" for n in names) or "true"
        lines += [
            f"{indent}@Override",
            f"{indent}public boolean equals(final Object o) {{",
            f"{indent}    if (this == o) {{",
            f"{indent}        return true;",
            f"{indent}    }}",
            f"{indent}    if (!(o instanceof {cls.name})) {{",
            f"{indent}        return false;",
            f"{indent}    }}",
            f"{indent}    {cls.name} other = ({cls.name}) o;",
            f"{indent}    return {eq};",
            f"{indent}}}",
            "",
        ]
    if not declares_member(body, "hashCode"):
        lines += [
            f"{indent}@Override",
            f"{indent}public int hashCode() {{",
            f"{indent}    return Objects.hash({', '.join(names)});",
            f"{indent}}}",
            "",
        ]
    if not declares_member(body, "toString"):
        tostr = ' + ", " + '.join(f'"{n}=" + this.{n}' for n in names) or '""'
        lines += [
            f"{indent}@Override",
            f"{indent}public String toString() {{",
            f'{indent}    return "{cls.name}[" + {tostr} + "]";',
            f"{indent}}}",
            "",
        ]
    return "\n".join(lines).rstrip("\n")


def plan_file(path: str, text: str, masked: str) -> tuple:
    """Return (edits, decisions) for one file. Edits are (start, end, text)."""
    types = parse_types(masked)
    classes = parse_record_classes(path, masked)
    edits, decisions = [], []
    for cls in sorted(classes, key=lambda c: -c.start):
        decision, body = decide(path, cls, masked, types)
        decisions.append(decision)
        body_abs = cls.body_open + 1

        if decision.mode == "record":
            fields = instance_fields(body)
            ctor = canonical_ctor(body, cls.name)
            edits.append((cls.start, cls.header_end + 1, record_header(cls, decision.components)))
            for start, end, _, _, _ in fields:
                edits.append((*line_span(text, body_abs + start, body_abs + end), ""))
            if ctor:
                start, end = line_span(text, body_abs + ctor[0], body_abs + ctor[1])
                edits.append((start, end, ""))
        else:
            header = text[cls.start:cls.header_end]
            edits.append((cls.start, cls.header_end, re.sub(r"\s*extends\s+Record\b", "", header)))
            members = value_members(cls, decision.components, body)
            if members:
                close = cls.body_close
                line_start = text.rfind("\n", 0, close) + 1
                edits.append((line_start, line_start, "\n" + members + "\n"))
    return edits, decisions


def add_objects_import(text: str) -> str:
    if "Objects." not in mask_code(text):
        return text
    if re.search(r"^import\s+java\.util\.Objects\s*;", text, re.MULTILINE):
        return text
    lines = text.split("\n")
    last_import = max((i for i, l in enumerate(lines) if l.startswith("import ")), default=-1)
    if last_import >= 0:
        lines.insert(last_import + 1, "import java.util.Objects;")
    else:
        pkg = next((i for i, l in enumerate(lines) if l.startswith("package ")), None)
        if pkg is None:
            lines.insert(0, "import java.util.Objects;")
            lines.insert(1, "")
        else:
            lines.insert(pkg + 1, "")
            lines.insert(pkg + 2, "import java.util.Objects;")
    return "\n".join(lines)


def repair_file(path: str, dry_run: bool) -> list:
    with open(path, encoding="utf-8", errors="replace", newline="") as fh:
        text = fh.read()
    if "extends Record" not in text:
        return []
    masked = mask_code(text)
    edits, decisions = plan_file(path, text, masked)
    if dry_run or not edits:
        return decisions

    for start, end, replacement in sorted(edits, key=lambda e: -e[0]):
        text = text[:start] + replacement + text[end:]

    text = add_objects_import(text)
    text = re.sub(r"\n{3,}", "\n\n", text)
    text = re.sub(r"(record [^{]*\{)\n\n", r"\1\n", text)
    with open(path, "w", encoding="utf-8", newline="") as fh:
        fh.write(text)
    return decisions


# ---------------------------------------------------------------------------
# Commands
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
    total = 0
    for path in iter_sources():
        total += 1
        with open(path, encoding="utf-8", errors="replace") as fh:
            text = fh.read()
        for marker, label in MARKERS:
            count = text.count(marker)
            if count:
                totals[label] += count
                files_affected.add(path)
    print(f"java files      : {total}")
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
            decisions = repair_file(path, args.dry_run)
        except Exception as exc:  # noqa: BLE001 - report and continue
            failed += 1
            print(f"FAILED {path}: {exc}", file=sys.stderr)
            continue
        for decision in decisions:
            if decision.mode == "record":
                converted += 1
            else:
                fallback += 1
                reasons[decision.reason] = reasons.get(decision.reason, 0) + 1
    verb = "would convert" if args.dry_run else "converted"
    print(f"{verb} {converted} classes to records, {fallback} to plain classes, {failed} files failed")
    for reason, count in sorted(reasons.items(), key=lambda kv: -kv[1]):
        print(f"  fallback: {reason}: {count}")
    return 1 if failed else 0


def main(argv) -> int:
    parser = argparse.ArgumentParser(
        description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter
    )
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
