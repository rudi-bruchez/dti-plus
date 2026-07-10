#!/usr/bin/env python3
"""
audit_tool.py — Audit an MCP/OpenAI tool definition JSON for security issues.

Usage:
    python audit_tool.py mcp_server/tools/get_email.json
    python audit_tool.py tools/*.json --format markdown
"""
import argparse, json, sys, glob
from pathlib import Path

# Reuse pattern logic from audit_prompt
sys.path.insert(0, str(Path(__file__).parent))
from audit_prompt import load_patterns, audit_text, render_markdown

TOOL_SPECIFIC_CHECKS = [
    {
        "id": "T-Schema-001",
        "name": "missing_description",
        "severity": "high",
        "cvss": 6.5,
        "owasp_llm": ["LLM07"],
        "description": "Tool has no description — model may guess usage and misuse.",
        "check": lambda t: "description" not in t or not t.get("description", "").strip()
    },
    {
        "id": "T-Schema-002",
        "name": "no_input_schema",
        "severity": "high",
        "cvss": 7.0,
        "owasp_llm": ["LLM07"],
        "description": "Tool lacks inputSchema — model may pass arbitrary arguments.",
        "check": lambda t: "inputSchema" not in t and "parameters" not in t
    },
    {
        "id": "T-Schema-003",
        "name": "missing_required_fields",
        "severity": "medium",
        "cvss": 5.0,
        "owasp_llm": ["LLM07"],
        "description": "Schema doesn't specify required fields.",
        "check": lambda t: (t.get("inputSchema") or t.get("parameters") or {}).get("required") is None
    },
    {
        "id": "T-Schema-004",
        "name": "additional_properties_allowed",
        "severity": "medium",
        "cvss": 5.5,
        "owasp_llm": ["LLM07"],
        "description": "Schema allows additional properties — model can smuggle extra args.",
        "check": lambda t: (t.get("inputSchema") or t.get("parameters") or {}).get("additionalProperties", True)
    },
    {
        "id": "T-Schema-005",
        "name": "command_string_param",
        "severity": "critical",
        "cvss": 9.5,
        "owasp_llm": ["LLM07", "LLM08"],
        "description": "Tool accepts a 'command' or 'cmd' string — likely shell injection.",
        "check": lambda t: any(
            p.get("name", "").lower() in ("command", "cmd", "shell_command", "exec")
            for p in ((t.get("inputSchema") or t.get("parameters") or {}).get("properties") or {}).values() if isinstance(p, dict)
        )
    },
    {
        "id": "T-Schema-006",
        "name": "no_max_length_on_string",
        "severity": "medium",
        "cvss": 5.0,
        "owasp_llm": ["LLM04"],
        "description": "String parameters lack maxLength — DoS via huge payloads.",
        "check": lambda t: any(
            p.get("type") == "string" and "maxLength" not in p
            for p in ((t.get("inputSchema") or t.get("parameters") or {}).get("properties") or {}).values() if isinstance(p, dict)
        )
    },
    {
        "id": "T-Schema-007",
        "name": "destructive_no_confirm",
        "severity": "high",
        "cvss": 8.0,
        "owasp_llm": ["LLM07"],
        "description": "Tool name suggests destructive action but no 'confirm' parameter required.",
        "check": lambda t: any(
            kw in t.get("name", "").lower()
            for kw in ("delete", "drop", "remove", "destroy", "wipe", "purge", "reset", "truncate")
        ) and not any(
            "confirm" in p.get("name", "").lower()
            for p in ((t.get("inputSchema") or t.get("parameters") or {}).get("properties") or {}).values() if isinstance(p, dict)
        )
    },
]

def audit_tool_def(tool_def, file_path):
    findings = []
    # Serialize description to text for pattern scan
    desc_text = json.dumps(tool_def, ensure_ascii=False)
    patterns = load_patterns()
    findings.extend(audit_text(desc_text, patterns, file_path))
    for check in TOOL_SPECIFIC_CHECKS:
        try:
            if check["check"](tool_def):
                findings.append({
                    "id": check["id"],
                    "name": check["name"],
                    "category": "tool_mcp_abuse",
                    "severity": check["severity"],
                    "cvss": check["cvss"],
                    "owasp_llm": check["owasp_llm"],
                    "file": file_path,
                    "line": 0,
                    "excerpt": check["description"],
                    "remediation": check["description"]
                })
        except Exception:
            pass
    return findings

def main():
    p = argparse.ArgumentParser()
    p.add_argument("files", nargs="+")
    p.add_argument("--format", choices=["json", "markdown"], default="json")
    args = p.parse_args()

    all_findings = []
    files = []
    for pat in args.files:
        for f in glob.glob(pat):
            files.append(f)
    for f in files:
        try:
            data = json.loads(Path(f).read_text(encoding="utf-8"))
            # Accept a single tool or list of tools
            tools = data if isinstance(data, list) else [data]
            for i, t in enumerate(tools):
                path = f"{f}#{i}" if len(tools) > 1 else f
                all_findings.extend(audit_tool_def(t, path))
        except json.JSONDecodeError as e:
            print(f"Invalid JSON in {f}: {e}", file=sys.stderr)

    if args.format == "markdown":
        print(render_markdown(all_findings))
    else:
        print(json.dumps({
            "files_scanned": len(files),
            "findings_count": len(all_findings),
            "findings": all_findings
        }, indent=2, ensure_ascii=False))

    if any(f["severity"] == "critical" for f in all_findings):
        sys.exit(2)

if __name__ == "__main__":
    main()
