type GenerateRequest = {
  serviceName: string;
  versionFrom: string;
  versionTo: string;
  openApiText: string;
  commitMessages: string;
};

type GenerateResponse = {
  releaseNotes: string;
  breakingChanges: string[];
  apiSummary: { method: string; path: string; note: string }[];
  latencyMs: number;
};

const root = document.getElementById("app") as HTMLDivElement;

function h(tag: string, text: string) {
  const n = document.createElement(tag);
  n.textContent = text;
  return n;
}

async function generate(payload: GenerateRequest): Promise<GenerateResponse> {
  const r = await fetch("http://localhost:8082/api/generate", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  if (!r.ok) throw new Error("Generate failed");
  return r.json();
}

root.appendChild(h("h2", "DocPulse (TypeScript UI source)"));
root.appendChild(h("p", "Optional dev UI. The backend already serves a ready homepage at / ."));

const commits = document.createElement("textarea");
commits.rows = 6;
commits.style.width = "100%";
commits.placeholder = "Commit messages...";

const openapi = document.createElement("textarea");
openapi.rows = 6;
openapi.style.width = "100%";
openapi.placeholder = "Optional endpoints list (GET /items etc.)";

const btn = document.createElement("button");
btn.textContent = "Generate";

const out = document.createElement("pre");

btn.onclick = async () => {
  btn.disabled = true;
  out.textContent = "Working...";
  try {
    const res = await generate({
      serviceName: "Service",
      versionFrom: "1.0.0",
      versionTo: "1.1.0",
      openApiText: openapi.value,
      commitMessages: commits.value,
    });
    out.textContent = JSON.stringify(res, null, 2);
  } catch (e) {
    out.textContent = String(e);
  } finally {
    btn.disabled = false;
  }
};

root.appendChild(commits);
root.appendChild(openapi);
root.appendChild(btn);
root.appendChild(out);
