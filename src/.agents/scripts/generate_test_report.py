#!/usr/bin/env python3
"""Build an HTML summary from Maven Surefire XML reports and local run history."""

from __future__ import annotations

import argparse
import hashlib
import html
import sys
import xml.etree.ElementTree as ET
from collections import defaultdict
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path


SCRIPT_PATH = Path(__file__).resolve()
WORKSPACE_ROOT = next(
    parent.parent for parent in SCRIPT_PATH.parents if parent.name == ".agents"
)
PROJECT_ROOT = next(
    (parent for parent in WORKSPACE_ROOT.parents if (parent / "pom.xml").is_file()),
    WORKSPACE_ROOT,
)
DEFAULT_REPORTS_DIR = PROJECT_ROOT / "target" / "surefire-reports"
DEFAULT_KNOWN_ISSUES = WORKSPACE_ROOT / "memory" / "KNOWN_ISSUES.json"
DEFAULT_HISTORY = WORKSPACE_ROOT / "memory" / "test-run.md"
DEFAULT_OUTPUT = WORKSPACE_ROOT / "target" / "reports" / "test-outcome-report.html"

HISTORY_START = "<!-- BEGIN GENERATED TEST HISTORY -->"
HISTORY_END = "<!-- END GENERATED TEST HISTORY -->"
HISTORY_LIMIT = 10
FAILURE_REASON_LIMIT = 600


@dataclass(frozen=True)
class TestResult:
    test_id: str
    class_name: str
    display_name: str
    method_name: str
    status: str
    duration: float
    failure_reason: str = ""


@dataclass(frozen=True)
class HistoryEntry:
    run_number: int
    test_id: str
    status: str
    failure_reason: str


def _normalize_method(display_name: str) -> str:
    """Remove parameterized display suffixes while preserving the base method."""
    return display_name.split("(", 1)[0].strip()


def _clean_reason(value: str) -> str:
    value = " ".join(value.split())
    value = value.replace("|", "/")
    return value[:FAILURE_REASON_LIMIT]


def _failure_reason(testcase: ET.Element, failure_node: ET.Element) -> str:
    message = failure_node.attrib.get("message", "").strip()
    if message:
        return _clean_reason(message)
    failure_type = failure_node.attrib.get("type", "").strip()
    if failure_type:
        return _clean_reason(failure_type)
    text = (failure_node.text or "").strip()
    if text:
        return _clean_reason(text.splitlines()[0])
    return f"{testcase.attrib.get('name', 'Test')} failed without a reported reason"


def parse_reports(reports_dir: Path) -> tuple[list[TestResult], str]:
    files = sorted(path for path in reports_dir.glob("TEST-*.xml") if path.is_file())
    if not files:
        raise ValueError(f"No Surefire XML files matching TEST-*.xml found in {reports_dir}")

    digest = hashlib.sha256()
    results: list[TestResult] = []
    for report_path in files:
        payload = report_path.read_bytes()
        digest.update(report_path.name.encode("utf-8"))
        digest.update(b"\0")
        digest.update(payload)
        try:
            root = ET.fromstring(payload)
        except ET.ParseError as exc:
            raise ValueError(f"Could not parse {report_path}: {exc}") from exc

        for testcase in root.iter("testcase"):
            class_name = testcase.attrib.get("classname", "").strip()
            display_name = testcase.attrib.get("name", "").strip()
            if not class_name or not display_name:
                continue

            failure_node = testcase.find("failure")
            error_node = testcase.find("error")
            skipped_node = testcase.find("skipped")
            if failure_node is not None:
                status = "failed"
                reason = _failure_reason(testcase, failure_node)
            elif error_node is not None:
                status = "failed"
                reason = _failure_reason(testcase, error_node)
            elif skipped_node is not None:
                status = "skipped"
                reason = _clean_reason(skipped_node.attrib.get("message", ""))
            else:
                status = "success"
                reason = ""

            try:
                duration = max(0.0, float(testcase.attrib.get("time", "0")))
            except ValueError:
                duration = 0.0

            results.append(
                TestResult(
                    test_id=f"{class_name}#{display_name}",
                    class_name=class_name,
                    display_name=display_name,
                    method_name=_normalize_method(display_name),
                    status=status,
                    duration=duration,
                    failure_reason=reason,
                )
            )

    if not results:
        raise ValueError(f"No test cases found in Surefire XML files under {reports_dir}")
    return results, digest.hexdigest()


def load_known_issues(path: Path) -> dict[tuple[str, str], dict[str, str]]:
    import json

    try:
        raw = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        raise ValueError(f"Could not read known-issue registry {path}: {exc}") from exc
    if not isinstance(raw, list):
        raise ValueError(f"Known-issue registry must contain a JSON array: {path}")

    issues: dict[tuple[str, str], dict[str, str]] = {}
    for item in raw:
        if not isinstance(item, dict):
            continue
        class_name = str(item.get("test_class", "")).strip()
        method_name = str(item.get("test_method", "")).strip()
        issue_id = str(item.get("id", "")).strip()
        if not class_name or not method_name or not issue_id:
            continue
        issues[(class_name, method_name)] = {
            "id": issue_id,
            "title": str(item.get("title", issue_id)).strip(),
            "summary": str(item.get("summary", "")).strip(),
        }
    return issues


def _escape_cell(value: str) -> str:
    return html.escape(value, quote=False).replace("|", "&#124;")


def load_history(path: Path) -> tuple[list[HistoryEntry], list[tuple[int, str]]]:
    if not path.exists():
        return [], []
    content = path.read_text(encoding="utf-8")
    if HISTORY_START not in content or HISTORY_END not in content:
        raise ValueError(
            f"History file is missing its generated data markers: {path}. "
            "Preserve the file and repair its generated section before continuing."
        )

    section = content.split(HISTORY_START, 1)[1].split(HISTORY_END, 1)[0]
    table_name = ""
    entries: list[HistoryEntry] = []
    processed: list[tuple[int, str]] = []
    for raw_line in section.splitlines():
        line = raw_line.strip()
        if line.startswith("## Processed reports"):
            table_name = "reports"
            continue
        if line.startswith("## Test observations"):
            table_name = "observations"
            continue
        if not line.startswith("|") or line.startswith("|---"):
            continue
        cells = [cell.strip() for cell in line.strip("|").split("|")]
        try:
            if table_name == "reports" and len(cells) >= 2 and cells[0] != "Run":
                processed.append((int(cells[0]), cells[1]))
            elif table_name == "observations" and len(cells) >= 4 and cells[0] != "Run":
                run_number = int(cells[0])
                test_id = html.unescape(cells[1])
                status = cells[2].lower()
                reason = html.unescape(cells[3])
                if status in {"success", "failed", "skipped"}:
                    entries.append(HistoryEntry(run_number, test_id, status, reason))
        except ValueError:
            continue
    return entries, processed


def render_history(entries: list[HistoryEntry], processed: list[tuple[int, str]]) -> str:
    processed_rows = "\n".join(
        f"| {run_number} | {fingerprint} |" for run_number, fingerprint in processed
    )
    observation_rows = "\n".join(
        "| {run} | {test} | {status} | {reason} |".format(
            run=entry.run_number,
            test=_escape_cell(entry.test_id),
            status=entry.status,
            reason=_escape_cell(entry.failure_reason),
        )
        for entry in sorted(entries, key=lambda item: (item.run_number, item.test_id))
    )
    return (
        "# Test Run History\n\n"
        "This file is maintained by the test report interpreter. Each test keeps its "
        "latest 10 observations; skipped observations are retained but excluded from "
        "success/failure and flaky calculations.\n\n"
        f"{HISTORY_START}\n"
        "## Processed reports\n\n"
        "| Run | Fingerprint |\n| ---: | --- |\n"
        f"{processed_rows}\n\n"
        "## Test observations (last 10 per test)\n\n"
        "| Run | Test | Status | Failure reason |\n| ---: | --- | --- | --- |\n"
        f"{observation_rows}\n"
        f"{HISTORY_END}\n"
    )


def update_history(
    path: Path,
    current: list[TestResult],
    fingerprint: str,
    entries: list[HistoryEntry],
    processed: list[tuple[int, str]],
) -> tuple[list[HistoryEntry], int, bool]:
    existing_run = next((run for run, digest in processed if digest == fingerprint), None)
    if existing_run is not None:
        return entries, existing_run, False

    run_number = max((run for run, _ in processed), default=0) + 1
    new_entries = list(entries)
    new_entries.extend(
        HistoryEntry(run_number, result.test_id, result.status, result.failure_reason)
        for result in current
    )
    by_test: dict[str, list[HistoryEntry]] = defaultdict(list)
    for entry in new_entries:
        by_test[entry.test_id].append(entry)
    retained = [
        entry
        for test_entries in by_test.values()
        for entry in sorted(test_entries, key=lambda item: item.run_number)[-HISTORY_LIMIT:]
    ]
    processed.append((run_number, fingerprint))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(render_history(retained, processed), encoding="utf-8")
    return retained, run_number, True


def _latest_history_by_test(entries: list[HistoryEntry]) -> dict[str, list[HistoryEntry]]:
    grouped: dict[str, list[HistoryEntry]] = defaultdict(list)
    for entry in entries:
        grouped[entry.test_id].append(entry)
    return {
        test_id: sorted(test_entries, key=lambda item: item.run_number)[-HISTORY_LIMIT:]
        for test_id, test_entries in grouped.items()
    }


def _current_failure_streak(history: list[HistoryEntry]) -> int:
    streak = 0
    for entry in reversed(history):
        if entry.status != "failed":
            break
        streak += 1
    return streak


def _is_flaky(history: list[HistoryEntry], failure_streak: int) -> bool:
    if failure_streak >= 3:
        return False
    observed = {entry.status for entry in history if entry.status in {"success", "failed"}}
    return observed == {"success", "failed"}


def _failure_details(history: list[HistoryEntry]) -> str:
    failed = [entry for entry in history if entry.status == "failed"]
    if not failed:
        return "<p>No failed observations in the retained history.</p>"
    rows = "".join(
        "<li><strong>Run {}</strong>: {}</li>".format(
            entry.run_number,
            html.escape(entry.failure_reason or "No failure reason was recorded."),
        )
        for entry in failed
    )
    return f"<details><summary>Failure reasons for {len(failed)} run(s)</summary><ul>{rows}</ul></details>"


def _history_visual(history: list[HistoryEntry]) -> str:
    successes = sum(entry.status == "success" for entry in history)
    failures = sum(entry.status == "failed" for entry in history)
    total = successes + failures
    success_width = round((successes / total) * 100) if total else 0
    failure_width = 100 - success_width if total else 0
    cells = []
    for entry in history:
        status_label = {"success": "Pass", "failed": "Fail", "skipped": "Skip"}.get(
            entry.status, entry.status
        )
        css_status = {"success": "pass", "failed": "fail", "skipped": "skip"}.get(
            entry.status, "skip"
        )
        cells.append(
            '<span class="run-cell {}" title="Run {}: {}">{}</span>'.format(
                css_status,
                entry.run_number,
                status_label,
                html.escape(f"{entry.run_number}:{status_label}"),
            )
        )
    return (
        '<div class="history-graph" role="img" aria-label="Last {} observations: {} successes, {} failures">'
        '<div class="history-counts"><span>Successes: <strong>{}</strong></span>'
        '<span>Failures: <strong>{}</strong></span></div>'
        '<div class="count-bar" aria-hidden="true"><span class="pass-bar" style="width:{}%"></span>'
        '<span class="fail-bar" style="width:{}%"></span></div>'
        '<div class="run-timeline">{}</div>'
        '<small>Oldest to newest; skipped runs are gray.</small></div>'
    ).format(
        len(history), successes, failures, successes, failures,
        success_width, failure_width, "".join(cells)
    )


def _render_test_card(
    result: TestResult,
    history: list[HistoryEntry],
    label: str,
    badge: str = "",
    include_details: bool = True,
) -> str:
    durations = f"{result.duration:.2f}s" if result.duration else ""
    badge_html = f'<span class="badge">{html.escape(badge)}</span>' if badge else ""
    if badge == "Priority":
        status_class = "persistent"
    elif badge == "Flaky":
        status_class = "flaky"
    elif result.status == "failed" and badge:
        status_class = "known-issues"
    else:
        status_class = {"success": "passed", "failed": "failed", "skipped": "skipped"}.get(
            result.status, "skipped"
        )
    reason_html = (
        f'<p class="current-reason"><strong>Current failure:</strong> '
        f'{html.escape(result.failure_reason)}</p>'
        if result.status == "failed" and result.failure_reason
        else ""
    )
    details = _failure_details(history) if include_details else ""
    return (
        '<article class="test-card"><div class="test-heading"><h3>{}</h3>{} '
        '<span class="status status-{}">{}</span></div>'
        '<p class="meta">{} {}</p>{}{}{}'
        "</article>"
    ).format(
        html.escape(result.test_id),
        badge_html,
        status_class,
        html.escape(label),
        html.escape(result.class_name),
        f"· {durations}" if durations else "",
        reason_html,
        _history_visual(history) if history else "<p>No run history recorded.</p>",
        details,
    )


def render_html(
    current: list[TestResult],
    histories: dict[str, list[HistoryEntry]],
    known_issues: dict[tuple[str, str], dict[str, str]],
    run_number: int,
    output_path: Path,
) -> str:
    sections: dict[str, list[tuple[TestResult, list[HistoryEntry], str, str]]] = {
        "Known issues": [],
        "Persistent failures / investigate first": [],
        "Flaky tests": [],
        "Failed": [],
        "Passed": [],
        "Skipped": [],
    }

    for result in current:
        history = histories.get(result.test_id, [])
        issue = known_issues.get((result.class_name, result.method_name))
        streak = _current_failure_streak(history)
        fail_count = sum(entry.status == "failed" for entry in history)

        if result.status == "failed" and issue:
            sections["Known issues"].append(
                (result, history, f"{issue['id']} · {issue['title']}", issue["id"])
            )
        elif result.status == "failed" and streak >= 3:
            sections["Persistent failures / investigate first"].append(
                (
                    result,
                    history,
                    f"{streak} consecutive failures · {fail_count} failures in last {len(history)} observed runs",
                    "Priority",
                )
            )
        elif issue and result.status == "success":
            sections["Passed"].append(
                (result, history, "Passed · known issue currently passing", issue["id"])
            )
        elif result.status in {"success", "failed"} and _is_flaky(history, streak):
            sections["Flaky tests"].append(
                (
                    result,
                    history,
                    f"Flaky · {fail_count} failures in last {len(history)} observed runs",
                    "Flaky",
                )
            )
        elif result.status == "failed":
            sections["Failed"].append((result, history, "Failed", ""))
        elif result.status == "success":
            sections["Passed"].append((result, history, "Passed", ""))
        else:
            sections["Skipped"].append((result, history, "Skipped", ""))

    sections["Persistent failures / investigate first"].sort(
        key=lambda item: (
            -_current_failure_streak(histories.get(item[0].test_id, [])),
            -sum(entry.status == "failed" for entry in histories.get(item[0].test_id, [])),
            item[0].test_id,
        )
    )

    counts = {name: len(items) for name, items in sections.items()}
    total = len(current)
    generated_at = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC")
    cards = []
    for section_name, items in sections.items():
        cards_html = "".join(
            _render_test_card(result, history, label, badge)
            for result, history, label, badge in items
        )
        empty = '<p class="empty">No tests in this section.</p>' if not items else ""
        count_note = ""
        if section_name == "Persistent failures / investigate first" and items:
            count_note = (
                '<p class="section-note">Ranked by current consecutive failure streak, '
                'then failures in the retained last 10 observations. Known-issue failures '
                'are kept in the Known issues section.</p>'
            )
        cards.append(
            f'<section id="{html.escape(section_name.lower().replace(" ", "-").replace("/", ""))}">'
            f'<h2>{html.escape(section_name)} <span class="count">{counts[section_name]}</span></h2>'
            f'{count_note}{cards_html}{empty}</section>'
        )

    summary_items = "".join(
        f'<li><span>{html.escape(name)}</span><strong>{count}</strong></li>'
        for name, count in counts.items()
    )
    return f"""<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Test outcome report · run {run_number}</title>
<style>
:root {{ color-scheme: light; --ink:#202938; --muted:#667085; --line:#d9dee7; --surface:#fff; --bg:#f4f6f9; --green:#16834b; --red:#c43232; --amber:#9a5b00; --blue:#315ca8; }}
* {{ box-sizing:border-box; }} body {{ margin:0; background:var(--bg); color:var(--ink); font:15px/1.5 system-ui,-apple-system,"Segoe UI",sans-serif; }}
main {{ max-width:1100px; margin:0 auto; padding:32px 22px 56px; }} header {{ padding:24px; background:var(--surface); border:1px solid var(--line); border-radius:14px; }}
h1 {{ margin:0 0 5px; font-size:28px; }} .subtle,.meta,small {{ color:var(--muted); }} .summary {{ display:grid; grid-template-columns:repeat(auto-fit,minmax(150px,1fr)); gap:10px; padding:0; margin:20px 0 0; list-style:none; }}
.summary li {{ display:flex; justify-content:space-between; padding:11px 13px; background:#f7f8fa; border:1px solid var(--line); border-radius:9px; }}
section {{ margin-top:28px; }} h2 {{ display:flex; align-items:center; gap:10px; margin:0 0 12px; font-size:21px; }} .count {{ display:inline-grid; min-width:28px; height:28px; place-items:center; padding:0 7px; border-radius:99px; background:#e7ebf1; font-size:14px; }}
.section-note {{ color:var(--muted); margin-top:-4px; }} .test-card {{ margin:10px 0; padding:16px 18px; border:1px solid var(--line); border-radius:12px; background:var(--surface); }}
.test-heading {{ display:flex; flex-wrap:wrap; align-items:center; gap:9px; }} h3 {{ overflow-wrap:anywhere; margin:0; font-size:16px; }} .badge,.status {{ display:inline-block; border-radius:99px; padding:2px 9px; font-size:12px; font-weight:650; }}
.badge {{ color:#493600; background:#fff0c2; }} .status-passed {{ color:#075f35; background:#d9f3e4; }} .status-failed {{ color:#8e1b1b; background:#fde1e1; }} .status-known-issues {{ color:#785000; background:#fff0c2; }} .status-persistent {{ color:#8e1b1b; background:#fde1e1; }} .status-flaky {{ color:#244a91; background:#e1eaff; }} .status-skipped {{ color:#4f5b6b; background:#e8edf3; }}
.meta {{ margin:5px 0 9px; font-size:12px; overflow-wrap:anywhere; }} .current-reason {{ margin:10px 0; padding:9px 11px; border-left:3px solid var(--red); background:#fff5f5; overflow-wrap:anywhere; }}
.history-graph {{ margin:12px 0 8px; }} .history-counts {{ display:flex; gap:18px; font-size:13px; }} .count-bar {{ display:flex; height:9px; overflow:hidden; margin:6px 0 9px; background:#e8edf3; border-radius:9px; }} .pass-bar {{ background:var(--green); }} .fail-bar {{ background:var(--red); }}
.run-timeline {{ display:flex; flex-wrap:wrap; gap:5px; margin:6px 0; }} .run-cell {{ min-width:48px; padding:3px 6px; text-align:center; border-radius:5px; color:#fff; font-size:11px; font-weight:700; }} .run-cell.pass {{ background:var(--green); }} .run-cell.fail {{ background:var(--red); }} .run-cell.skip {{ background:#7b8796; }}
details {{ margin:8px 0 0; }} summary {{ cursor:pointer; color:var(--blue); font-weight:600; }} details ul {{ margin:7px 0 0; padding-left:22px; }} details li {{ margin:5px 0; overflow-wrap:anywhere; }} .empty {{ padding:12px 15px; border:1px dashed var(--line); border-radius:9px; color:var(--muted); }}
@media (max-width:600px) {{ main {{ padding:18px 12px 40px; }} header {{ padding:18px; }} h1 {{ font-size:23px; }} }}
</style>
</head>
<body><main>
<header><h1>Test outcome report</h1>
<div class="subtle">Run {run_number} · {total} test case(s) · generated {generated_at}</div>
<ul class="summary">{summary_items}</ul>
</header>
{''.join(cards)}
<p class="subtle">Source: Surefire XML reports. History is limited to the latest 10 observations per test. A repeated report fingerprint is not recorded as a new run.</p>
</main></body></html>
"""


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--reports-dir", type=Path, default=DEFAULT_REPORTS_DIR)
    parser.add_argument("--known-issues", type=Path, default=DEFAULT_KNOWN_ISSUES)
    parser.add_argument("--history", type=Path, default=DEFAULT_HISTORY)
    parser.add_argument("--output", type=Path, default=DEFAULT_OUTPUT)
    return parser


def main() -> int:
    args = build_parser().parse_args()
    try:
        current, fingerprint = parse_reports(args.reports_dir)
        known_issues = load_known_issues(args.known_issues)
        entries, processed = load_history(args.history)
        entries, run_number, was_new = update_history(
            args.history, current, fingerprint, entries, processed
        )
        histories = _latest_history_by_test(entries)
        report = render_html(current, histories, known_issues, run_number, args.output)
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(report, encoding="utf-8")
    except (OSError, ValueError) as exc:
        print(f"Test report generation failed: {exc}", file=sys.stderr)
        return 2

    action = "recorded" if was_new else "already recorded"
    print(f"Run {run_number} {action}; HTML report written to {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
