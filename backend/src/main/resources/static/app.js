async function setApiStatus() {
  const el = document.getElementById("apiStatus");
  try {
    const r = await fetch("/api/health");
    if (!r.ok) throw new Error("bad status");
    el.textContent = "API OK";
  } catch (e) {
    el.textContent = "API not reachable";
  }
}

function clear(el) { el.innerHTML = ""; }

function mkRow(c1, c2, c3, header) {
  const row = document.createElement("div");
  row.className = "tr";
  const a = document.createElement("div");
  a.className = header ? "th" : "td";
  a.textContent = c1;
  const b = document.createElement("div");
  b.className = header ? "th" : "td";
  b.textContent = c2;
  const c = document.createElement("div");
  c.className = header ? "th" : "td";
  c.textContent = c3;
  row.appendChild(a); row.appendChild(b); row.appendChild(c);
  return row;
}

async function generate() {
  const btn = document.getElementById("genBtn");
  btn.disabled = true;

  const payload = {
    serviceName: document.getElementById("serviceName").value,
    versionFrom: document.getElementById("vFrom").value,
    versionTo: document.getElementById("vTo").value,
    commitMessages: document.getElementById("commits").value,
    openApiText: document.getElementById("openapi").value
  };

  try {
    const r = await fetch("/api/generate", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
    const data = await r.json();

    if (!r.ok) {
      alert((data && data.message) ? data.message : "Generate failed");
      return;
    }

    document.getElementById("emptyState").classList.add("hide");
    document.getElementById("result").classList.remove("hide");

    document.getElementById("latency").textContent = (data.latencyMs || 0) + " ms";
    document.getElementById("notes").textContent = data.releaseNotes || "";

    const breaking = document.getElementById("breaking");
    clear(breaking);
    (data.breakingChanges || []).forEach(x => {
      const li = document.createElement("li");
      li.textContent = x;
      breaking.appendChild(li);
    });

    const t = document.getElementById("apiSummary");
    clear(t);
    t.appendChild(mkRow("Method", "Path", "Notes", true));
    (data.apiSummary || []).forEach(row => {
      t.appendChild(mkRow(row.method || "", row.path || "", row.note || "", false));
    });
  } finally {
    btn.disabled = false;
  }
}

document.getElementById("genBtn").addEventListener("click", generate);
setApiStatus();
