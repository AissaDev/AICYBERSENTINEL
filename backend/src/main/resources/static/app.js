"use strict";

(() => {
  let adminKey = "";

  const connectPanel = document.getElementById("connect-panel");
  const dashboard = document.getElementById("dashboard");
  const connectForm = document.getElementById("connect-form");
  const keyInput = document.getElementById("admin-key");
  const connectButton = document.getElementById("connect-button");
  const connectMessage = document.getElementById("connect-message");
  const refreshButton = document.getElementById("refresh-button");
  const disconnectButton = document.getElementById("disconnect-button");
  const dashboardError = document.getElementById("dashboard-error");
  const agentsBody = document.getElementById("agents-body");
  const alertsList = document.getElementById("alerts-list");

  function setMessage(message, isError = false) {
    connectMessage.textContent = message;
    connectMessage.classList.toggle("error", isError);
  }

  function showDashboardError(message) {
    dashboardError.textContent = message;
    dashboardError.hidden = !message;
  }

  async function adminGet(path) {
    const response = await fetch(path, {
      method: "GET",
      headers: { "X-Admin-Key": adminKey, "Accept": "application/json" },
      cache: "no-store",
      credentials: "same-origin"
    });
    if (!response.ok) {
      if (response.status === 401) throw new Error("The administrator key was rejected.");
      if (response.status === 503) throw new Error("The administrative API is not configured on this server.");
      throw new Error("The API returned HTTP " + response.status + ".");
    }
    return response.json();
  }

  function makeCell(text, className) {
    const cell = document.createElement("td");
    if (className) cell.className = className;
    cell.textContent = text;
    return cell;
  }

  function renderAgents(agents) {
    agentsBody.replaceChildren();
    document.getElementById("agent-count").textContent = agents.length + " records";
    if (agents.length === 0) {
      const row = document.createElement("tr");
      const cell = document.createElement("td");
      cell.colSpan = 4;
      cell.className = "empty-cell";
      cell.textContent = "No agents registered yet.";
      row.append(cell);
      agentsBody.append(row);
      return;
    }

    for (const agent of agents) {
      const row = document.createElement("tr");
      const identityCell = document.createElement("td");
      const name = document.createElement("span");
      name.className = "agent-name";
      name.textContent = agent.displayName || "Unnamed agent";
      const id = document.createElement("span");
      id.className = "agent-id";
      id.textContent = agent.id || "";
      identityCell.append(name, id);

      const statusCell = document.createElement("td");
      const status = document.createElement("span");
      const statusValue = String(agent.status || "UNKNOWN").toLowerCase();
      const allowedStatuses = ["active", "pending", "suspended", "revoked"];
      status.className = "status status-" + (allowedStatuses.includes(statusValue) ? statusValue : "unknown");
      status.textContent = String(agent.status || "UNKNOWN");
      statusCell.append(status);

      const capabilities = Array.isArray(agent.capabilities) ? agent.capabilities.join(", ") : "";
      const registered = agent.createdAt ? new Date(agent.createdAt).toLocaleString() : "—";
      row.append(identityCell, statusCell, makeCell(capabilities || "None declared", "capability-list"), makeCell(registered));
      agentsBody.append(row);
    }
  }

  function renderAlerts(alerts) {
    alertsList.replaceChildren();
    document.getElementById("alert-count").textContent = alerts.length + " alerts";
    if (alerts.length === 0) {
      const empty = document.createElement("p");
      empty.className = "empty-cell";
      empty.textContent = "No alerts recorded for this instance.";
      alertsList.append(empty);
      return;
    }

    for (const alert of alerts) {
      const item = document.createElement("article");
      item.className = "alert-item";
      const rail = document.createElement("span");
      rail.className = "alert-rail " + String(alert.severity || "").toLowerCase();
      const content = document.createElement("div");
      const title = document.createElement("p");
      title.className = "alert-title";
      title.textContent = alert.title || alert.ruleId || "Security signal";
      const meta = document.createElement("p");
      meta.className = "alert-meta";
      meta.textContent = (alert.severity || "UNKNOWN") + " · " + (alert.ruleId || "No rule ID")
        + " · Agent " + String(alert.agentId || "").slice(0, 8);
      const time = document.createElement("p");
      time.className = "alert-time";
      time.textContent = alert.createdAt ? new Date(alert.createdAt).toLocaleString() : "Time unavailable";
      content.append(title, meta, time);
      item.append(rail, content);
      alertsList.append(item);
    }
  }

  function renderMetrics(agents, alerts) {
    document.getElementById("metric-total").textContent = String(agents.length);
    document.getElementById("metric-active").textContent = String(agents.filter(a => a.status === "ACTIVE").length);
    document.getElementById("metric-pending").textContent = String(agents.filter(a => a.status === "PENDING").length);
    document.getElementById("metric-alerts").textContent = String(alerts.length);
  }

  async function refresh() {
    refreshButton.disabled = true;
    refreshButton.textContent = "Loading…";
    showDashboardError("");
    try {
      const [agents, alerts] = await Promise.all([
        adminGet("/api/v1/admin/agents"),
        adminGet("/api/v1/admin/agents/alerts")
      ]);
      renderAgents(agents);
      renderAlerts(alerts);
      renderMetrics(agents, alerts);
      document.getElementById("last-updated").textContent = "Updated " + new Date().toLocaleTimeString();
    } catch (error) {
      showDashboardError(error instanceof Error ? error.message : "Unable to load dashboard data.");
      if (error instanceof Error && error.message.includes("key was rejected")) disconnect();
    } finally {
      refreshButton.disabled = false;
      refreshButton.textContent = "↻ Refresh";
    }
  }

  async function connect(event) {
    event.preventDefault();
    adminKey = keyInput.value.trim();
    if (!adminKey) {
      setMessage("Enter the administrator key to connect.", true);
      return;
    }
    connectButton.disabled = true;
    connectButton.textContent = "Connecting…";
    try {
      await Promise.all([
        adminGet("/api/v1/admin/agents"),
        adminGet("/api/v1/admin/agents/alerts")
      ]);
      keyInput.value = "";
      setMessage("Connected. The key is held in memory only.");
      connectPanel.hidden = true;
      dashboard.hidden = false;
      await refresh();
    } catch (error) {
      adminKey = "";
      setMessage(error instanceof Error ? error.message : "Connection failed.", true);
    } finally {
      connectButton.disabled = false;
      connectButton.innerHTML = 'Connect <span aria-hidden="true">→</span>';
    }
  }

  function disconnect() {
    adminKey = "";
    keyInput.value = "";
    dashboard.hidden = true;
    connectPanel.hidden = false;
    showDashboardError("");
    setMessage("Disconnected. The administrator key has been cleared from memory.");
  }

  connectForm.addEventListener("submit", connect);
  refreshButton.addEventListener("click", refresh);
  disconnectButton.addEventListener("click", disconnect);
})();
