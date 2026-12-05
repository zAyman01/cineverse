/**
 * Phase 0 frontend bootstrap script.
 * Queries GET /api/health and renders live server telemetry and planned Design Patterns.
 */
async function loadHealth() {
  const pill = document.getElementById("health-pill");
  const statusText = document.getElementById("status-text");
  const phaseValue = document.getElementById("phase-value");
  const javaValue = document.getElementById("java-value");
  const patternCount = document.getElementById("pattern-count");
  const patternGrid = document.getElementById("pattern-grid");

  try {
    const response = await fetch("/api/health", { cache: "no-store" });
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`);
    }

    const data = await response.json();
    pill.classList.add("ok");
    statusText.textContent = "Backend Online (Java HttpServer)";
    phaseValue.textContent = data.phase ?? "Phase 0";
    javaValue.textContent = `JDK ${data.javaVersion ?? "17+"}`;

    const patterns = Array.isArray(data.patternsPlanned) ? data.patternsPlanned : [];
    patternCount.textContent = `${patterns.length} GoF Patterns`;

    patternGrid.replaceChildren(...patterns.map(renderPatternCard));
  } catch (err) {
    pill.classList.add("error");
    statusText.textContent = `Backend Offline (${err.message})`;
    patternGrid.innerHTML =
      `<div class="loading-card">Could not reach <code>/api/health</code>. Start <code>Main.java</code> and refresh.</div>`;
  }
}

function renderPatternCard(pattern) {
  const card = document.createElement("article");
  card.className = "pattern-card";

  const isMandatory = String(pattern.category || "").toLowerCase().includes("mandatory");

  const top = document.createElement("div");
  top.className = "pattern-top";

  const title = document.createElement("span");
  title.className = "pattern-name";
  title.textContent = pattern.name;

  const badge = document.createElement("span");
  badge.className = `category-badge${isMandatory ? " mandatory" : ""}`;
  badge.textContent = pattern.category;

  top.append(title, badge);

  const role = document.createElement("p");
  role.className = "pattern-role";
  role.textContent = pattern.role;

  const pkg = document.createElement("div");
  pkg.className = "pattern-pkg";
  pkg.textContent = pattern.package;

  card.append(top, role, pkg);
  return card;
}

document.addEventListener("DOMContentLoaded", loadHealth);
