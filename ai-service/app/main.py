from fastapi import FastAPI
from pydantic import BaseModel
from typing import Any, Dict, List
import time
import re

app = FastAPI(title="DocPulse AI Service")

class DocPulseRequest(BaseModel):
    service_name: str = ""
    version_from: str = ""
    version_to: str = ""
    openapi_text: str = ""
    commit_messages: str = ""

STOPWORDS = set([
    "the","a","an","and","or","to","of","in","on","for","with","from","by","is","are","was","were",
    "add","added","adds","update","updated","fix","fixed","refactor","remove","removed","rename","renamed"
])

BREAKING_PATTERNS = [
    r"\bbreaking\b",
    r"\bremove(d)?\b",
    r"\brename(d)?\b",
    r"\bdeprecat(e|ed|ion)\b",
    r"\bchange(d)?\b.*\bcontract\b",
    r"\bfield\b.*\brename\b",
]

def normalize_lines(text: str) -> List[str]:
    if not text:
        return []
    lines = [l.strip() for l in text.splitlines()]
    return [l for l in lines if l]

def extract_endpoints(openapi_text: str) -> List[Dict[str, str]]:
    endpoints = []
    lines = normalize_lines(openapi_text)
    # accept simple patterns like "GET /items" or "POST /v1/search"
    for ln in lines:
        m = re.match(r"^(GET|POST|PUT|PATCH|DELETE|OPTIONS|HEAD)\s+(/\S+)", ln.strip(), re.IGNORECASE)
        if m:
            endpoints.append({"method": m.group(1).upper(), "path": m.group(2)})
    return endpoints[:40]

def keywordish_summary(commits: str, limit: int = 8) -> List[str]:
    words = re.findall(r"[A-Za-z][A-Za-z0-9_\-]{2,}", commits.lower())
    freq = {}
    for w in words:
        if w in STOPWORDS:
            continue
        freq[w] = freq.get(w, 0) + 1
    ranked = sorted(freq.items(), key=lambda x: (-x[1], x[0]))
    return [w for w,_ in ranked[:limit]]

def detect_breaking(commits: str) -> List[str]:
    lines = normalize_lines(commits)
    out = []
    for ln in lines:
        low = ln.lower()
        if any(re.search(p, low) for p in BREAKING_PATTERNS):
            out.append(ln)
    # keep unique but stable ordering
    seen=set()
    uniq=[]
    for x in out:
        if x not in seen:
            uniq.append(x)
            seen.add(x)
    return uniq[:10]

def build_release_notes(req: DocPulseRequest, endpoints: List[Dict[str,str]], keys: List[str]) -> str:
    svc = req.service_name.strip() or "Service"
    vfrom = req.version_from.strip() or "previous"
    vto = req.version_to.strip() or "current"

    lines = []
    lines.append(f"{svc} Release Notes ({vfrom} → {vto})")
    lines.append("")
    lines.append("Highlights")
    if keys:
        lines.append("- Key areas touched: " + ", ".join(keys))
    else:
        lines.append("- Key areas touched: feature updates, fixes, and maintenance changes")

    if endpoints:
        lines.append("- API surface referenced in this update:")
        for e in endpoints[:6]:
            lines.append(f"  - {e['method']} {e['path']}")
        if len(endpoints) > 6:
            lines.append(f"  - (+{len(endpoints)-6} more endpoints)")
    else:
        lines.append("- API surface: no endpoints provided (OpenAPI snippet optional)")

    lines.append("")
    lines.append("Notes for reviewers")
    lines.append("- Validate backward compatibility for clients and update documentation if contracts changed.")
    lines.append("- Run unit + integration checks for the touched modules and monitor errors after deploy.")
    return "\n".join(lines)

def annotate_api(endpoints: List[Dict[str,str]], commits: str) -> List[Dict[str,str]]:
    commits_l = commits.lower()
    rows = []
    for e in endpoints[:20]:
        note = ""
        if "deprecat" in commits_l:
            note = "Potential deprecation mentioned in commits"
        if "rename" in commits_l or "remove" in commits_l:
            note = "Possible contract change (review carefully)"
        rows.append({"method": e["method"], "path": e["path"], "note": note})
    return rows

@app.get("/health")
def health():
    return {"status": "ok"}

@app.post("/infer/docpulse")
def infer(req: DocPulseRequest) -> Dict[str, Any]:
    start = time.time()

    endpoints = extract_endpoints(req.openapi_text)
    keys = keywordish_summary(req.commit_messages)
    breaking = detect_breaking(req.commit_messages)

    notes = build_release_notes(req, endpoints, keys)
    api_summary = annotate_api(endpoints, req.commit_messages)

    ms = int((time.time() - start) * 1000)
    return {
        "release_notes": notes,
        "breaking_changes": breaking,
        "api_summary": api_summary,
        "latency_ms": ms,
    }
