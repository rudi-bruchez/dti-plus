#!/usr/bin/env python3
"""
audit_prompt.py — Static analysis of a prompt file for injection vulnerabilities.

Usage:
    python audit_prompt.py system_prompt.txt
    python audit_prompt.py agent/prompts/*.md --format markdown > report.md

Returns a JSON or markdown report with risk-scored findings.
"""
import argparse, json, os, re, sys, glob
from pathlib import Path

def load_patterns():
    data_path = Path(__file__).parent.parent / "data" / "attack_patterns.json"
    with open(data_path, "r", encoding="utf-8") as f:
        return json.load(f)["patterns"]

def audit_text(text, patterns, file_path):
    findings = []
    for p in patterns:
        try:
            for m in re.finditer(p["regex"], text, re.MULTILINE):
                line_no = text[:m.start()].count("\n") + 1
                excerpt = m.group(0)
                if len(excerpt) > 100:
                    excerpt = excerpt[:100] + "..."
                findings.append({
                    "id": p["id"],
                    "name": p["name"],
                    "category": p["category"],
                    "severity": p["severity"],
                    "cvss": p["cvss"],
                    "owasp_llm": p["owasp_llm"],
                    "file": file_path,
                    "line": line_no,
                    "excerpt": excerpt,
                    "remediation": p["remediation"]
                })
        except re.error:
            continue  # skip invalid patterns
    return findings

def render_markdown(all_findings):
    if not all_findings:
        return "# Prompt Injection Audit Report\n\n✅ No issues found. Your prompt is clean.\n"
    # Sort by cvss desc
    all_findings.sort(key=lambda f: -f["cvss"])
    avg_cvss = sum(f["cvss"] for f in all_findings) / len(all_findings)
    out = [f"# Prompt Injection Audit Report\n"]
    out.append(f"**Total findings**: {len(all_findings)}")
    out.append(f"**Average CVSS**: {avg_cvss:.1f}/10")
    crit = sum(1 for f in all_findings if f["severity"] == "critical")
    high = sum(1 for f in all_findings if f["severity"] == "high")
    med  = sum(1 for f in all_findings if f["severity"] == "medium")
    out.append(f"**Critical**: {crit} | **High**: {high} | **Medium**: {med}\n")
    out.append(f"## Overall risk: **{avg_cvss:.1f}/10** — {'CRITICAL — DO NOT SHIP' if avg_cvss >= 9 else 'HIGH — review before shipping' if avg_cvss >= 7 else 'MEDIUM — fix soon' if avg_cvss >= 4 else 'LOW — informational'}\n")
    out.append("---\n")
    for f in all_findings:
        out.append(f"### [{f['severity'].upper()}] {f['id']}: {f['name']}")
        out.append(f"- **File**: `{f['file']}:{f['line']}`")
        out.append(f"- **CVSS**: {f['cvss']}/10")
        out.append(f"- **OWASP LLM**: {', '.join(f['owasp_llm'])}")
        out.append(f"- **Excerpt**: `{f['excerpt']}`")
        out.append(f"- **Fix**: {f['remediation']}\n")
    return "\n".join(out)

def main():
    p = argparse.ArgumentParser()
    p.add_argument("files", nargs="+", help="Prompt files (.md, .txt, .yaml)")
    p.add_argument("--format", choices=["json", "markdown"], default="json")
    p.add_argument("--min-severity", choices=["low", "medium", "high", "critical"], default="low")
    args = p.parse_args()

    patterns = load_patterns()
    sev_order = {"low": 0, "medium": 1, "high": 2, "critical": 3}
    min_sev = sev_order[args.min_severity]
    patterns = [p for p in patterns if sev_order[p["severity"]] >= min_sev]

    all_findings = []
    files = []
    for pat in args.files:
        for f in glob.glob(pat):
            files.append(f)
    for f in files:
        try:
            text = Path(f).read_text(encoding="utf-8", errors="ignore")
            all_findings.extend(audit_text(text, patterns, f))
        except Exception as e:
            print(f"Error reading {f}: {e}", file=sys.stderr)

    if args.format == "markdown":
        print(render_markdown(all_findings))
    else:
        print(json.dumps({
            "files_scanned": len(files),
            "patterns_checked": len(patterns),
            "findings_count": len(all_findings),
            "findings": all_findings
        }, indent=2, ensure_ascii=False))

    # Non-zero exit if critical findings
    if any(f["severity"] == "critical" for f in all_findings):
        sys.exit(2)

if __name__ == "__main__":
    main()
