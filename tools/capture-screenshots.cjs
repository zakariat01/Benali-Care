const fs = require("node:fs/promises");
const path = require("node:path");
const { spawn } = require("node:child_process");

const browserCandidates = [
  "C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe",
  "C:/Program Files/Google/Chrome/Application/chrome.exe",
];

const browserPath = browserCandidates.find((candidate) =>
  require("node:fs").existsSync(candidate)
);

if (!browserPath) {
  throw new Error("No Chromium-based browser found for screenshot capture.");
}

const webBase = process.env.BENALI_WEB_URL || "http://localhost:8080";
const apiBase = process.env.BENALI_API_URL || "http://localhost:8080/api";
const adminUsername = process.env.BENALI_ADMIN_USERNAME || "Noureddine";
const adminPassword = process.env.BENALI_ADMIN_PASSWORD || "Noure.1424";
const outputDir = path.resolve("docs/screenshots");
const profileDir = path.resolve("target/edge-cdp-profile");
const debugPort = 9333;

const delay = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

async function waitForJson(url, timeoutMs = 15000) {
  const started = Date.now();
  while (Date.now() - started < timeoutMs) {
    try {
      const response = await fetch(url);
      if (response.ok) {
        return response.json();
      }
    } catch {
      // Browser not ready yet.
    }
    await delay(250);
  }
  throw new Error(`Timed out waiting for ${url}`);
}

async function loginAndGetSessionCookie() {
  const body = new URLSearchParams({
    username: adminUsername,
    password: adminPassword,
  });
  const response = await fetch(`${webBase}/login`, {
    method: "POST",
    redirect: "manual",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
    },
    body,
  });

  const rawCookie = response.headers.get("set-cookie")
    || response.headers.getSetCookie?.()[0];
  const match = rawCookie?.match(/JSESSIONID=([^;]+)/);
  if (!match) {
    throw new Error("Could not read JSESSIONID from login response.");
  }
  return match[1];
}

function connect(wsUrl) {
  const ws = new WebSocket(wsUrl);
  let nextId = 1;
  const pending = new Map();
  const waiters = new Map();

  ws.addEventListener("message", (event) => {
    const message = JSON.parse(event.data);
    if (message.id && pending.has(message.id)) {
      const { resolve, reject } = pending.get(message.id);
      pending.delete(message.id);
      if (message.error) {
        reject(new Error(message.error.message));
      } else {
        resolve(message.result || {});
      }
      return;
    }

    if (message.method && waiters.has(message.method)) {
      const queue = waiters.get(message.method);
      const waiter = queue.shift();
      if (!queue.length) {
        waiters.delete(message.method);
      }
      waiter?.resolve(message.params || {});
    }
  });

  const opened = new Promise((resolve, reject) => {
    ws.addEventListener("open", resolve, { once: true });
    ws.addEventListener("error", reject, { once: true });
  });

  function send(method, params = {}) {
    const id = nextId++;
    ws.send(JSON.stringify({ id, method, params }));
    return new Promise((resolve, reject) => {
      pending.set(id, { resolve, reject });
    });
  }

  function waitEvent(method, timeoutMs = 10000) {
    return new Promise((resolve, reject) => {
      const queue = waiters.get(method) || [];
      const waiter = { resolve, reject };
      queue.push(waiter);
      waiters.set(method, queue);
      setTimeout(() => {
        const current = waiters.get(method) || [];
        const index = current.indexOf(waiter);
        if (index >= 0) {
          current.splice(index, 1);
          reject(new Error(`Timed out waiting for event ${method}`));
        }
      }, timeoutMs);
    });
  }

  return { ws, opened, send, waitEvent };
}

async function main() {
  await fs.mkdir(outputDir, { recursive: true });
  await fs.rm(profileDir, { recursive: true, force: true });

  const browser = spawn(browserPath, [
    "--headless=new",
    "--disable-gpu",
    "--no-first-run",
    "--hide-scrollbars",
    "--window-size=960,510",
    `--remote-debugging-port=${debugPort}`,
    `--user-data-dir=${profileDir}`,
    "about:blank",
  ], { stdio: "ignore" });

  try {
    await waitForJson(`http://127.0.0.1:${debugPort}/json/version`);
    const target = await fetch(`http://127.0.0.1:${debugPort}/json/new`, { method: "PUT" }).then((r) => r.json());
    const cdp = connect(target.webSocketDebuggerUrl);
    await cdp.opened;
    await cdp.send("Network.enable");
    await cdp.send("Page.enable");
    await cdp.send("Runtime.enable");
    await cdp.send("Emulation.setDeviceMetricsOverride", {
      width: 960,
      height: 510,
      deviceScaleFactor: 1,
      mobile: false,
    });

    async function navigate(url) {
      const loaded = cdp.waitEvent("Page.loadEventFired").catch(() => null);
      await cdp.send("Page.navigate", { url });
      await loaded;
      await delay(600);
    }

    async function screenshot(name) {
      const result = await cdp.send("Page.captureScreenshot", {
        format: "png",
        captureBeyondViewport: true,
      });
      await fs.writeFile(path.join(outputDir, `${name}.png`), Buffer.from(result.data, "base64"));
    }

    await navigate(`${webBase}/login`);
    await screenshot("login");

    const sessionId = await loginAndGetSessionCookie();
    await cdp.send("Network.setCookie", {
      name: "JSESSIONID",
      value: sessionId,
      url: webBase,
      path: "/",
    });
    await navigate(`${webBase}/`);
    await screenshot("dashboard");

    await navigate(`${webBase}/doctors`);
    await screenshot("doctors");

    await navigate(`${webBase}/appointments`);
    await screenshot("appointments");

    await navigate(`${webBase}/secretaries`);
    await screenshot("secretaries");

    await navigate(`${webBase}/secretaries/add`);
    await screenshot("new-secretary");

    await navigate(`${webBase}/appointments/add`);
    await screenshot("new-appointment");

    const appointments = await fetch(`${apiBase}/appointments`).then((response) => response.json());
    const scheduled = appointments.find((appointment) => appointment.status === "SCHEDULED");
    if (scheduled) {
      await navigate(`${webBase}/appointments/edit/${scheduled.id}`);
      await screenshot("edit-status");
    }

    cdp.ws.close();
  } finally {
    browser.kill();
  }

  const files = await fs.readdir(outputDir);
  for (const file of files.filter((name) => name.endsWith(".png"))) {
    const stat = await fs.stat(path.join(outputDir, file));
    console.log(`${file}\t${stat.size}`);
  }
}

main().catch((error) => {
  console.error(error);
  process.exit(1);
});
